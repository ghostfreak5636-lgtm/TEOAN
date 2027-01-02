package com.fanout.app

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ShareIntentTest {

    private val uri: Uri = Uri.parse("content://media/picker/0/video/42")

    @Test
    fun buildsSendIntentForExplicitPackage() {
        val i = shareIntent("com.google.android.youtube", uri, "video/mp4", "")
        assertEquals(Intent.ACTION_SEND, i.action)
        assertEquals("video/mp4", i.type)
        assertEquals("com.google.android.youtube", i.`package`)
        assertTrue(i.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
    }

    @Test
    fun attachesTheVideoStream() {
        val i = shareIntent("com.instagram.android", uri, "video/mp4", "")
        val stream: Uri? = i.getParcelableExtra(Intent.EXTRA_STREAM)
        assertEquals(uri.toString(), stream?.toString())
    }

    @Test
    fun captionIsOnlyIncludedWhenPresent() {
        assertNull(shareIntent("p", uri, "video/mp4", "   ").getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("hello", shareIntent("p", uri, "video/mp4", "hello").getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun nullPackageLeavesTheIntentOpenToAnyApp() {
        assertNull(shareIntent(null, uri, "video/*", "").`package`)
    }

    @Test
    fun resolvePackagePrefersFirstInstalledCandidate() {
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
    fun targetsCoverTheThreePlatforms() {
        assertEquals(3, Targets.all.size)
        assertEquals(listOf("com.google.android.youtube"), Targets.YOUTUBE.packages)
        assertEquals(listOf("com.instagram.android"), Targets.INSTAGRAM.packages)
        assertTrue(Targets.TIKTOK.packages.contains("com.zhiliaoapp.musically"))
    }
}
