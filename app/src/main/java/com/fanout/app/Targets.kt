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

fun resolvePackage(candidates: List<String>, isInstalled: (String) -> Boolean): String? =
    candidates.firstOrNull { isInstalled(it) }

fun isPackageInstalled(context: Context, pkg: String): Boolean =
    runCatching { context.packageManager.getPackageInfo(pkg, 0) }.isSuccess

fun shareIntent(pkg: String?, uri: Uri, mime: String, caption: String): Intent =
    Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (caption.isNotBlank()) putExtra(Intent.EXTRA_TEXT, caption)
        if (pkg != null) setPackage(pkg)
    }
