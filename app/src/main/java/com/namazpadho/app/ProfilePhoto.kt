package com.namazpadho.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.io.File

object ProfilePhoto {
    var image by mutableStateOf<ImageBitmap?>(null)

    private fun file(ctx: Context) = File(ctx.filesDir, "profile.jpg")

    fun load(ctx: Context) {
        val f = file(ctx)
        image = if (f.exists()) BitmapFactory.decodeFile(f.path)?.asImageBitmap() else null
    }

    fun save(ctx: Context, uri: Uri) {
        runCatching {
            val tmp = File(ctx.cacheDir, "pick.tmp")
            ctx.contentResolver.openInputStream(uri)!!.use { input ->
                tmp.outputStream().use { input.copyTo(it) }
            }
            val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tmp.path, size)
            var sample = 1
            while (maxOf(size.outWidth, size.outHeight) / sample > 1024) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = BitmapFactory.decodeFile(tmp.path, opts)!!
            val turn = when (ExifInterface(tmp.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val out = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(turn) }, true)
            file(ctx).outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            tmp.delete()
            load(ctx)
        }
    }

    fun remove(ctx: Context) {
        file(ctx).delete()
        image = null
    }
}

@Composable
fun ProfileIcon(ring: Color, fill: Color) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { ProfilePhoto.load(ctx) }
    val img = ProfilePhoto.image
    if (img == null) {
        PersonIcon(ring, fill)
    } else {
        Image(
            bitmap = img,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(40.dp).clip(CircleShape).border(2.dp, ring, CircleShape)
        )
    }
}

@Composable
fun ProfilePhotoButtons(lang: Int) {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) ProfilePhoto.save(ctx, uri)
    }
    val has = ProfilePhoto.image != null
    DlgRow("📷  " + tr(if (has) "pp_change" else "pp_add", lang), th.text) { picker.launch("image/*") }
    if (has) DlgRow("🗑  " + tr("pp_remove", lang), th.accent) { ProfilePhoto.remove(ctx) }
}

private fun findActivity(c: Context): Activity? = when (c) {
    is Activity -> c
    is ContextWrapper -> findActivity(c.baseContext)
    else -> null
}

@Composable
fun ExitHandler(enabled: Boolean, lang: Int) {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    var show by remember { mutableStateOf(false) }
    BackHandler(enabled = enabled) { show = true }
    if (!show) return
    Dialog(
        onDismissRequest = { show = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier.padding(horizontal = 32.dp, vertical = 24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(th.card)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(tr("ex_title", lang), color = th.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(th.line))
            Spacer(Modifier.height(18.dp))
            Text(tr("ex_q", lang), color = th.text, fontSize = 17.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ExitButton(tr("oc_no", lang), th.line, th.text, Modifier.weight(1f)) { show = false }
                ExitButton(tr("oc_yes", lang), th.accent, th.onAccent, Modifier.weight(1f)) { findActivity(ctx)?.finish() }
            }
        }
    }
}

@Composable
private fun ExitButton(label: String, bg: Color, fg: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(16.dp)).background(bg).clickable { onClick() }.padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}
