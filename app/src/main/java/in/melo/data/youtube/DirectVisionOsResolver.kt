/*
 * Copyright (C) 2026 Melo Project
 *
 * Licensed under the GNU General Public License, version 3 or later.
 * You may obtain a copy of the License at
 *
 *      https://www.gnu.org/licenses/gpl-3.0.html
 */
package `in`.melo.data.youtube

import `in`.melo.data.NetworkMonitor
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.net.URLDecoder
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

internal data class DirectAudioFormat(
    val itag: Int,
    val url: String,
    val mimeType: String,
    val bitrate: Long,
    val contentLength: Long?,
)

internal class DirectStream(
    val videoId: String,
    val url: String,
    val kbps: Int,
    val mimeType: String,
    val contentLength: Long,
    val loudnessDb: Double?,
    val userAgent: String,
    val headers: Map<String, String>,
    val expiresAtMs: Long,
    val clientName: String = DirectVisionOsResolver.CLIENT_NAME,
)

/**
 * Fast cipher-free direct audio resolver using YouTube's `VISIONOS 0.1` player client.
 *
 * Each player metadata call uses an isolated connection pool with `Connection: close` and its own
 * rotatable anonymous `visitorData` so YouTube never refuses requests due to reused connections or
 * stale visitor IDs.
 */
internal object DirectVisionOsResolver {
    const val CLIENT_NAME = "VISIONOS_0_1"
    const val VISIONOS_UA =
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Safari/605.1.15"

    private const val WEB_CLIENT_VERSION = "2.20260114.08.00"
    private const val MAX_CACHE_ENTRIES = 64
    private const val EXPIRY_MARGIN_MS = 5 * 60_000L
    private const val DEFAULT_EXPIRY_MS = 3_600_000L
    private const val MAX_ATTEMPTS = 3

    private val JSON_MEDIA = "application/json".toMediaType()
    private val EXPIRE_REGEX = Regex("[?&]expire=(\\d+)")
    private val CLEN_REGEX = Regex("[?&]clen=(\\d+)")
    private val BOT_OR_AUTH_REGEX =
        Regex("not a bot|confirm|sign in|inicia sesi[oó]n|LOGIN_REQUIRED", RegexOption.IGNORE_CASE)
    private val PERMANENT_REASON_REGEX = Regex(
        "private|privado|copyright|derechos de autor|unavailable in your country|no est[aá] disponible en tu pa[ií]s|terminated|removed|eliminado|paid|premium|members-only",
        RegexOption.IGNORE_CASE,
    )

    private val playerHttp: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            if (!NetworkMonitor.online.value) throw IOException("No connection")
            chain.proceed(chain.request())
        }
        // Forces a fresh TLS connection per player request so YouTube never rejects VISIONOS on reuse.
        .connectionPool(ConnectionPool(0, 1, TimeUnit.MILLISECONDS))
        .dispatcher(Dispatcher().apply {
            maxRequests = 32
            maxRequestsPerHost = 12
        })
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    @Volatile private var visitorData: String? = null
    private val visitorLock = Any()
    private val recent = ConcurrentHashMap<String, DirectStream>()

    internal fun selectAudioFormat(
        formats: List<DirectAudioFormat>,
        maxKbps: Int,
    ): DirectAudioFormat? {
        val playable = formats.filter {
            it.url.isNotBlank() && it.mimeType.startsWith("audio/", ignoreCase = true)
        }
        if (playable.isEmpty()) return null

        val maxBps = if (maxKbps == Int.MAX_VALUE) Long.MAX_VALUE else maxKbps.toLong() * 1000L
        val withinBudget = playable.filter { it.bitrate in 1..maxBps }.ifEmpty {
            val cheapest = playable.minByOrNull { it.bitrate.takeIf { b -> b > 0 } ?: Long.MAX_VALUE }
            return cheapest
        }

        val maxBitrate = withinBudget.maxOfOrNull { it.bitrate } ?: 0L
        val opusPreferred = withinBudget
            .filter {
                (it.mimeType.contains("audio/webm", ignoreCase = true) ||
                    it.mimeType.contains("opus", ignoreCase = true)) &&
                    it.bitrate * 100L >= maxBitrate * 80L
            }
            .maxByOrNull { it.bitrate }

        return opusPreferred ?: withinBudget.maxByOrNull { it.bitrate }
    }

    internal fun parseExpiryMs(
        url: String,
        serverDateHeader: String? = null,
        nowMs: Long = System.currentTimeMillis(),
    ): Long {
        val rawSec = EXPIRE_REGEX.find(url)?.groupValues?.get(1)?.toLongOrNull()
            ?: return nowMs + DEFAULT_EXPIRY_MS
        val expireMs = rawSec * 1000L
        if (serverDateHeader.isNullOrBlank()) return expireMs
        val serverEpochMs = runCatching {
            ZonedDateTime.parse(serverDateHeader.trim(), DateTimeFormatter.RFC_1123_DATE_TIME)
                .toInstant()
                .toEpochMilli()
        }.getOrNull() ?: return expireMs
        val clockSkewMs = nowMs - serverEpochMs
        return expireMs + clockSkewMs
    }

    internal fun isPermanentPlayabilityError(status: String?, reason: String?): Boolean {
        if (status == "OK") return false
        val text = "${status.orEmpty()} ${reason.orEmpty()}"
        if (BOT_OR_AUTH_REGEX.containsMatchIn(text)) return false
        return !reason.isNullOrBlank() && PERMANENT_REASON_REGEX.containsMatchIn(reason)
    }

    private fun ensureVisitorData(forceRefresh: Boolean = false): String? {
        if (!forceRefresh) {
            visitorData?.let { return it }
        }
        synchronized(visitorLock) {
            if (!forceRefresh) {
                visitorData?.let { return it }
            }
            return runCatching {
                val body = JSONObject().put(
                    "context",
                    JSONObject().put(
                        "client",
                        JSONObject()
                            .put("clientName", "WEB")
                            .put("clientVersion", WEB_CLIENT_VERSION)
                            .put("hl", "en")
                            .put("gl", "US"),
                    ),
                )
                val req = Request.Builder()
                    .url("https://www.youtube.com/youtubei/v1/visitor_id?prettyPrint=false")
                    .header("Content-Type", "application/json")
                    .header("User-Agent", VISIONOS_UA)
                    .header("Connection", "close")
                    .post(body.toString().toRequestBody(JSON_MEDIA))
                    .build()
                playerHttp.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@use null
                    val raw = JSONObject(res.body?.string().orEmpty())
                        .optJSONObject("responseContext")
                        ?.optString("visitorData")
                        .orEmpty()
                    if (raw.isBlank()) return@use null
                    val decoded = runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
                    decoded.takeIf(String::isNotBlank)?.also { visitorData = it }
                }
            }.getOrNull()
        }
    }

    fun resolve(videoId: String, maxKbps: Int): DirectStream? {
        val cacheKey = "$videoId|$maxKbps"
        recent[cacheKey]?.let { cached ->
            if (System.currentTimeMillis() < cached.expiresAtMs - EXPIRY_MARGIN_MS) {
                return cached
            }
            recent.remove(cacheKey)
        }

        for (attempt in 0 until MAX_ATTEMPTS) {
            val visitor = ensureVisitorData(forceRefresh = attempt > 0) ?: continue
            val result = runCatching {
                val payload = JSONObject()
                    .put("videoId", videoId)
                    .put("contentCheckOk", true)
                    .put("racyCheckOk", true)
                    .put(
                        "context",
                        JSONObject().put(
                            "client",
                            JSONObject()
                                .put("clientName", "VISIONOS")
                                .put("clientVersion", "0.1")
                                .put("hl", YouTubeMusic.catalogueLanguage())
                                .put("gl", YouTubeMusic.contentRegion())
                                .put("visitorData", visitor),
                        ),
                    )
                val req = Request.Builder()
                    .url("https://www.youtube.com/youtubei/v1/player?prettyPrint=false")
                    .header("Content-Type", "application/json")
                    .header("User-Agent", VISIONOS_UA)
                    .header("X-Goog-Visitor-Id", visitor)
                    .header("Connection", "close")
                    .post(payload.toString().toRequestBody(JSON_MEDIA))
                    .build()

                playerHttp.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) return@use FetchOutcome.Retry
                    val dateHeader = res.header("Date")
                    val json = JSONObject(res.body?.string().orEmpty())
                    val playability = json.optJSONObject("playabilityStatus")
                    val status = playability?.optString("status")
                    val reason = playability?.optString("reason")
                    if (status != "OK") {
                        return@use if (isPermanentPlayabilityError(status, reason)) {
                            FetchOutcome.PermanentFailure
                        } else {
                            FetchOutcome.Retry
                        }
                    }

                    val adaptive = json.optJSONObject("streamingData")?.optJSONArray("adaptiveFormats")
                        ?: return@use FetchOutcome.Retry
                    val formats = ArrayList<DirectAudioFormat>(adaptive.length())
                    for (i in 0 until adaptive.length()) {
                        val obj = adaptive.optJSONObject(i) ?: continue
                        val url = obj.optString("url")
                        val mimeType = obj.optString("mimeType")
                        if (url.isBlank() || mimeType.isBlank()) continue
                        val clen = obj.optString("contentLength").toLongOrNull()
                            ?: CLEN_REGEX.find(url)?.groupValues?.get(1)?.toLongOrNull()
                        formats.add(
                            DirectAudioFormat(
                                itag = obj.optInt("itag"),
                                url = url,
                                mimeType = mimeType,
                                bitrate = obj.optLong("bitrate"),
                                contentLength = clen,
                            ),
                        )
                    }

                    val chosen = selectAudioFormat(formats, maxKbps) ?: return@use FetchOutcome.Retry
                    val contentLength = chosen.contentLength ?: 0L
                    val loudnessDb = json.optJSONObject("playerConfig")
                        ?.optJSONObject("audioConfig")
                        ?.takeIf { it.has("perceptualLoudnessDb") && !it.isNull("perceptualLoudnessDb") }
                        ?.optDouble("perceptualLoudnessDb")
                    val expiresAtMs = parseExpiryMs(chosen.url, dateHeader)
                    val stream = DirectStream(
                        videoId = videoId,
                        url = chosen.url,
                        kbps = (chosen.bitrate / 1000L).toInt(),
                        mimeType = chosen.mimeType.substringBefore(';').trim(),
                        contentLength = contentLength,
                        loudnessDb = loudnessDb,
                        userAgent = VISIONOS_UA,
                        headers = mapOf("User-Agent" to VISIONOS_UA),
                        expiresAtMs = expiresAtMs,
                        clientName = CLIENT_NAME,
                    )
                    FetchOutcome.Success(stream)
                }
            }.getOrDefault(FetchOutcome.Retry)

            when (result) {
                is FetchOutcome.Success -> {
                    if (recent.size >= MAX_CACHE_ENTRIES) {
                        recent.keys.firstOrNull()?.let { recent.remove(it) }
                    }
                    recent[cacheKey] = result.stream
                    return result.stream
                }
                FetchOutcome.PermanentFailure -> return null
                FetchOutcome.Retry -> Unit
            }
        }

        return null
    }

    fun onRefused(videoId: String, @Suppress("UNUSED_PARAMETER") url: String? = null) {
        recent.keys.removeAll { it.startsWith("$videoId|") }
        synchronized(visitorLock) { visitorData = null }
    }

    fun onSessionChanged() {
        recent.clear()
    }

    private sealed interface FetchOutcome {
        data class Success(val stream: DirectStream) : FetchOutcome
        data object Retry : FetchOutcome
        data object PermanentFailure : FetchOutcome
    }
}
