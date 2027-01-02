package com.fanout.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShareIntentTest {

    @Test
    fun resolvePackagePicksTheFirstInstalledCandidate() {
        val installed = setOf("com.ss.android.ugc.trill")
        assertEquals(
            "com.ss.android.ugc.trill",
            resolvePackage(Targets.TIKTOK.packages) { it in installed }
        )
    }

    @Test
    fun resolvePackageReturnsNullWhenNothingIsInstalled() {
        assertNull(resolvePackage(Targets.YOUTUBE.packages) { false })
    }

    @Test
    fun resolvePackagePrefersTheGlobalTikTokPackageWhenBothExist() {
        val installed = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
        assertEquals(
            "com.zhiliaoapp.musically",
            resolvePackage(Targets.TIKTOK.packages) { it in installed }
        )
    }

    @Test
    fun blankCaptionIsOmitted() {
        assertNull(captionOrNull(""))
        assertNull(captionOrNull("   "))
    }

    @Test
    fun captionIsTrimmedButKept() {
        assertEquals("hello world", captionOrNull("  hello world  "))
    }

    @Test
    fun mimeFallsBackToWildcardForNonVideoTypes() {
        assertEquals("video/mp4", mimeOrFallback("video/mp4"))
        assertEquals("video/quicktime", mimeOrFallback("video/quicktime"))
        assertEquals("video/*", mimeOrFallback(null))
        assertEquals("video/*", mimeOrFallback(""))
        assertEquals("video/*", mimeOrFallback("image/png"))
    }

    @Test
    fun targetsCoverTheThreePlatforms() {
        assertEquals(3, Targets.all.size)
        assertEquals(listOf("com.google.android.youtube"), Targets.YOUTUBE.packages)
        assertEquals(listOf("com.instagram.android"), Targets.INSTAGRAM.packages)
        assertEquals(
            listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
            Targets.TIKTOK.packages
        )
    }
}
