/*
 * Copyright (C) 2026 Melo Project
 *
 * Licensed under the GNU General Public License, version 3 or later.
 * You may obtain a copy of the License at
 *
 *      https://www.gnu.org/licenses/gpl-3.0.html
 */
package `in`.melo.data.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectVisionOsResolverTest {

    @Test
    fun selectAudioFormatPrefersBestOpusUnderCeiling() {
        val formats = listOf(
            DirectAudioFormat(itag = 18, url = "https://example.com/v", mimeType = "video/mp4", bitrate = 500_000, contentLength = 1000),
            DirectAudioFormat(itag = 140, url = "", mimeType = "audio/mp4", bitrate = 128_000, contentLength = 1000),
            DirectAudioFormat(itag = 249, url = "https://example.com/249", mimeType = "audio/webm; codecs=\"opus\"", bitrate = 50_000, contentLength = 1000),
            DirectAudioFormat(itag = 140, url = "https://example.com/140", mimeType = "audio/mp4; codecs=\"mp4a.40.2\"", bitrate = 140_000, contentLength = 1000),
            DirectAudioFormat(itag = 251, url = "https://example.com/251", mimeType = "audio/webm; codecs=\"opus\"", bitrate = 135_000, contentLength = 1000),
            DirectAudioFormat(itag = 774, url = "https://example.com/774", mimeType = "audio/webm; codecs=\"opus\"", bitrate = 256_000, contentLength = 1000),
        )
        // 135k Opus >= 80% of 140k AAC => Opus wins
        assertEquals(251, DirectVisionOsResolver.selectAudioFormat(formats, maxKbps = 160)?.itag)
        // Uncapped => 256k Opus wins
        assertEquals(774, DirectVisionOsResolver.selectAudioFormat(formats, maxKbps = Int.MAX_VALUE)?.itag)
    }

    @Test
    fun selectAudioFormatFallsBackToCheapestWhenAllExceedCeiling() {
        val formats = listOf(
            DirectAudioFormat(itag = 140, url = "https://example.com/140", mimeType = "audio/mp4", bitrate = 140_000, contentLength = 1000),
            DirectAudioFormat(itag = 251, url = "https://example.com/251", mimeType = "audio/webm; codecs=\"opus\"", bitrate = 160_000, contentLength = 1000),
        )
        assertEquals(140, DirectVisionOsResolver.selectAudioFormat(formats, maxKbps = 64)?.itag)
        assertNull(DirectVisionOsResolver.selectAudioFormat(emptyList(), maxKbps = 128))
    }

    @Test
    fun selectAudioFormatPicksHigherBitrateNonOpusWhenOpusIsFarLower() {
        val formats = listOf(
            DirectAudioFormat(itag = 249, url = "https://example.com/249", mimeType = "audio/webm; codecs=\"opus\"", bitrate = 50_000, contentLength = 1000),
            DirectAudioFormat(itag = 140, url = "https://example.com/140", mimeType = "audio/mp4; codecs=\"mp4a.40.2\"", bitrate = 135_000, contentLength = 1000),
        )
        // 50k < 80% of 135k => pick 140
        assertEquals(140, DirectVisionOsResolver.selectAudioFormat(formats, maxKbps = Int.MAX_VALUE)?.itag)
    }

    @Test
    fun parseExpiryMsReadsExpireAndCompensatesClockSkew() {
        val nowMs = 1_700_000_000_000L
        val url = "https://rr1.googlevideo.com/videoplayback?expire=1700010000&clen=1234"
        assertEquals(1_700_010_000_000L, DirectVisionOsResolver.parseExpiryMs(url, serverDateHeader = null, nowMs = nowMs))

        // Device clock is 1 hour ahead of server Date ("Tue, 14 Nov 2023 22:13:20 GMT" = 1_700_000_000s)
        val deviceAheadMs = 1_700_003_600_000L
        val adjusted = DirectVisionOsResolver.parseExpiryMs(
            url = url,
            serverDateHeader = "Tue, 14 Nov 2023 22:13:20 GMT",
            nowMs = deviceAheadMs,
        )
        assertEquals(1_700_013_600_000L, adjusted)

        // Missing expire param falls back to nowMs + 1h
        assertEquals(
            nowMs + 3_600_000L,
            DirectVisionOsResolver.parseExpiryMs("https://example.com/no-expire", nowMs = nowMs),
        )
    }

    @Test
    fun isPermanentPlayabilityErrorDistinguishesBotCheckFromPermanentRefusals() {
        assertFalse(DirectVisionOsResolver.isPermanentPlayabilityError("OK", null))
        assertFalse(DirectVisionOsResolver.isPermanentPlayabilityError("LOGIN_REQUIRED", "Sign in to confirm you're not a bot"))
        assertFalse(DirectVisionOsResolver.isPermanentPlayabilityError("UNPLAYABLE", "Inicia sesión para confirmar que no eres un bot"))
        assertFalse(DirectVisionOsResolver.isPermanentPlayabilityError("UNPLAYABLE", null))

        assertTrue(DirectVisionOsResolver.isPermanentPlayabilityError("UNPLAYABLE", "This video is private"))
        assertTrue(DirectVisionOsResolver.isPermanentPlayabilityError("UNPLAYABLE", "Blocked on copyright grounds"))
        assertTrue(DirectVisionOsResolver.isPermanentPlayabilityError("UNPLAYABLE", "Video unavailable in your country"))
        assertTrue(DirectVisionOsResolver.isPermanentPlayabilityError("UNPLAYABLE", "Este video no está disponible en tu país"))
    }
}
