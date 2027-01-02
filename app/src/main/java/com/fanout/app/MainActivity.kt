package com.fanout.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Palette {
    val bg = Color(0xFF0B0C0E)
    val card = Color(0xFF15181C)
    val line = Color(0xFF262B31)
    val text = Color(0xFFEDEFF2)
    val muted = Color(0xFF8590A0)
    val accent = Color(0xFF6BA8FF)
    val amber = Color(0xFFD9A048)
}

private fun humanSize(bytes: Long): String = when {
    bytes <= 0 -> ""
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format("%.1f MB", bytes / 1024.0 / 1024.0)
}

class MainActivity : ComponentActivity() {

    private var incoming by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incoming = intent.sharedVideo()
        setContent {
            MaterialTheme { FanoutApp(incoming) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incoming = intent.sharedVideo()
    }
}

@Suppress("DEPRECATION")
private fun Intent.sharedVideo(): Uri? =
    if (action == Intent.ACTION_SEND && type?.startsWith("video") == true) {
        getParcelableExtra(Intent.EXTRA_STREAM)
    } else null

@Composable
fun FanoutApp(initial: Uri?) {
    val ctx = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var size by remember { mutableStateOf(0L) }
    var mime by remember { mutableStateOf("video/*") }
    var caption by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initial) {
        if (initial != null) uri = initial
    }

    LaunchedEffect(uri) {
        val u = uri ?: return@LaunchedEffect
        runCatching {
            mime = ctx.contentResolver.getType(u) ?: "video/*"
            ctx.contentResolver.query(
                u,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null, null, null
            )?.use { c ->
                if (c.moveToFirst()) {
                    name = c.getString(0) ?: "video"
                    size = c.getLong(1)
                }
            }
        }.onFailure { message = "Couldn't read that file" }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { picked ->
        if (picked != null) {
            uri = picked
            message = null
        }
    }

    fun send(target: Target?) {
        val u = uri ?: return
        val pkg = target?.let { t ->
            resolvePackage(t.packages) { p -> isPackageInstalled(ctx, p) }
        }
        if (target != null && pkg == null) {
            message = "${target.name} isn't installed on this phone"
            return
        }
        val intent = shareIntent(pkg, u, mime, caption)
        runCatching { ctx.startActivity(intent) }
            .onFailure { message = "No app can open that" }
    }

    fun copyCaption() {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("caption", caption))
        message = "Caption copied"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(28.dp))
        Text(
            "FANOUT",
            color = Palette.muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 3.sp
        )
        Spacer(Modifier.height(4.dp))
        Text("one video, three apps", color = Palette.muted, fontSize = 12.sp)

        Spacer(Modifier.height(24.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .background(Palette.card, RoundedCornerShape(14.dp))
                .border(1.dp, Palette.line, RoundedCornerShape(14.dp))
                .clickable {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                }
                .padding(20.dp)
        ) {
            Column {
                if (uri == null) {
                    Text("Pick a video", color = Palette.text, fontSize = 18.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("tap to choose from your gallery", color = Palette.muted, fontSize = 12.sp)
                } else {
                    Text(
                        name.ifBlank { "video" },
                        color = Palette.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        listOf(humanSize(size), mime).filter { it.isNotBlank() }.joinToString("  ·  "),
                        color = Palette.muted,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("tap to change", color = Palette.accent, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("CAPTION", color = Palette.muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("type once, paste in each app", fontSize = 13.sp) },
            minLines = 3
        )
        if (caption.isNotBlank()) {
            TextButton(onClick = { copyCaption() }) {
                Text("Copy caption", color = Palette.accent, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("SEND TO", color = Palette.muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))

        val enabled = uri != null
        Targets.all.forEach { target ->
            val installed = resolvePackage(target.packages) { p -> isPackageInstalled(ctx, p) } != null
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .background(Palette.card, RoundedCornerShape(12.dp))
                    .border(1.dp, Palette.line, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(target.name, color = Palette.text, fontSize = 15.sp)
                    Text(
                        if (installed) "installed" else "not installed",
                        color = if (installed) Palette.muted else Palette.amber,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = { send(target) },
                    enabled = enabled && installed,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Palette.accent,
                        contentColor = Palette.bg
                    )
                ) {
                    Text("Open", fontSize = 13.sp)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .background(Palette.card, RoundedCornerShape(12.dp))
                .border(1.dp, Palette.line, RoundedCornerShape(12.dp))
                .clickable(enabled = enabled) { send(null) }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Any other app…", color = Palette.text, fontSize = 14.sp)
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Each app opens its own upload screen and you confirm there.\n" +
                "No accounts, no API keys, nothing leaves the phone except the video you send.",
            color = Palette.muted,
            fontSize = 11.sp,
            lineHeight = 17.sp,
            textAlign = TextAlign.Start
        )

        message?.let { msg ->
            Spacer(Modifier.height(14.dp))
            Text(msg, color = Palette.accent, fontSize = 12.sp)
        }

        Spacer(Modifier.height(36.dp))
    }
}
