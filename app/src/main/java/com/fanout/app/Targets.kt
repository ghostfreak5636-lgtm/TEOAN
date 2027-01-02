package com.fanout.app

import android.content.Context
import android.content.Intent
import android.net.Uri

data class Target(val name: String, val packages: List<String>)

object Targets {
    val YOUTUBE = Target("YouTube", listOf("com.google.android.youtube"))
    val TIKTOK = Target("TikTok", listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"))
    val INSTAGRAM = Target("Instagram", listOf("com.instagram.android"))
    val all = listOf(YOUTUBE, TIKTOK, INSTAGRAM)
}

/** First candidate actually present on the device. TikTok ships under two package names. */
fun resolvePackage(candidates: List<String>, isInstalled: (String) -> Boolean): String? =
    candidates.firstOrNull { isInstalled(it) }

/** Blank captions are omitted rather than sent as an empty extra. */
fun captionOrNull(caption: String): String? = caption.trim().ifEmpty { null }

/** Fall back to a wildcard rather than passing a non-video type through to the target app. */
fun mimeOrFallback(type: String?): String =
    if (type != null && type.startsWith("video/")) type else "video/*"

fun isPackageInstalled(context: Context, pkg: String): Boolean =
    runCatching { context.packageManager.getPackageInfo(pkg, 0) }.isSuccess

fun shareIntent(pkg: String?, uri: Uri, mime: String, caption: String): Intent =
    Intent(Intent.ACTION_SEND).apply {
        type = mimeOrFallback(mime)
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        captionOrNull(caption)?.let { putExtra(Intent.EXTRA_TEXT, it) }
        if (pkg != null) setPackage(pkg)
    }
