package com.namazpadho.app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.Popup
import java.io.File
import kotlin.math.roundToInt

object ProfilePhoto {
    var image by mutableStateOf<ImageBitmap?>(null)

    private fun file(ctx: Context) = File(ctx.filesDir, "profile.jpg")

    fun load(ctx: Context) {
        val f = file(ctx)
        image = if (f.exists()) BitmapFactory.decodeFile(f.path)?.asImageBitmap() else null
    }

    fun decode(ctx: Context, uri: Uri): Bitmap? = runCatching {
        val tmp = File(ctx.cacheDir, "pick.tmp")
        ctx.contentResolver.openInputStream(uri)!!.use { input ->
            tmp.outputStream().use { input.copyTo(it) }
        }
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(tmp.path, size)
        var sample = 1
        while (maxOf(size.outWidth, size.outHeight) / sample > 2048) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeFile(tmp.path, opts)!!
        val turn = when (ExifInterface(tmp.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        tmp.delete()
        Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(turn) }, true)
    }.getOrNull()

    fun save(ctx: Context, bmp: Bitmap) {
        runCatching {
            file(ctx).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            load(ctx)
        }
    }

    fun remove(ctx: Context) {
        file(ctx).delete()
        image = null
    }
}

// Permission popup -> gallery -> crop
@Composable
private fun rememberPhotoPicker(): () -> Unit {
    val ctx = LocalContext.current
    var crop by remember { mutableStateOf<Bitmap?>(null) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) crop = ProfilePhoto.decode(ctx, uri)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) {
            gallery.launch("image/*")
        } else {
            val activity = findActivity(ctx)
            val asked = result.keys.any { activity?.shouldShowRequestPermissionRationale(it) == true }
            // Popup blocked by the phone: open app settings
            if (!asked) ctx.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName))
            )
        }
    }
    crop?.let { bmp ->
        CropDialog(bmp, { crop = null }) {
            ProfilePhoto.save(ctx, it)
            crop = null
        }
    }
    return {
        val list = when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permission.launch(list)
    }
}

// Drag and pinch to set the photo inside the circle
@Composable
private fun CropDialog(bmp: Bitmap, onCancel: () -> Unit, onDone: (Bitmap) -> Unit) {
    val th = LocalTheme.current
    val img = remember(bmp) { bmp.asImageBitmap() }
    var zoom by remember(bmp) { mutableStateOf(1f) }
    var move by remember(bmp) { mutableStateOf(Offset.Zero) }
    var view by remember { mutableStateOf(1f) }
    val small = minOf(bmp.width, bmp.height)

    CenterDialog(onCancel) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(th.card).padding(16.dp)
        ) {
            Canvas(
                Modifier.fillMaxWidth().aspectRatio(1f).clipToBounds()
                    .pointerInput(bmp) {
                        detectTransformGestures { _, pan, z, _ ->
                            val v = size.width.toFloat()
                            val newZoom = (zoom * z).coerceIn(1f, 5f)
                            val s = v / small * newZoom
                            val mx = ((bmp.width * s - v) / 2f).coerceAtLeast(0f)
                            val my = ((bmp.height * s - v) / 2f).coerceAtLeast(0f)
                            val next = move * (newZoom / zoom) + pan
                            move = Offset(next.x.coerceIn(-mx, mx), next.y.coerceIn(-my, my))
                            zoom = newZoom
                        }
                    }
            ) {
                view = size.width
                val s = size.width / small * zoom
                val w = bmp.width * s
                val h = bmp.height * s
                drawImage(
                    img,
                    dstOffset = IntOffset(
                        ((size.width - w) / 2f + move.x).roundToInt(),
                        ((size.height - h) / 2f + move.y).roundToInt()
                    ),
                    dstSize = IntSize(w.roundToInt(), h.roundToInt())
                )
                val shade = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    addOval(Rect(0f, 0f, size.width, size.height))
                }
                drawPath(shade, Color.Black.copy(alpha = 0.6f))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ExitButton("✕", th.line, th.text, Modifier.weight(1f)) { onCancel() }
                ExitButton("✓", th.accent, th.onAccent, Modifier.weight(1f)) {
                    val s = view / small * zoom
                    val side = (view / s).roundToInt().coerceIn(1, small)
                    val x = (((bmp.width * s - view) / 2f - move.x) / s).roundToInt().coerceIn(0, bmp.width - side)
                    val y = (((bmp.height * s - view) / 2f - move.y) / s).roundToInt().coerceIn(0, bmp.height - side)
                    val cut = Bitmap.createBitmap(bmp, x, y, side, side)
                    onDone(Bitmap.createScaledBitmap(cut, 720, 720, true))
                }
            }
        }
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
    var menu by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf(false) }
    val pick = rememberPhotoPicker()
    val img = ProfilePhoto.image

    // Popup is drawn above the dialog, so the circle beside the name is not cut
    val up = with(LocalDensity.current) { -100.dp.roundToPx() }
    Box(Modifier.fillMaxWidth().height(0.dp)) {
        Popup(alignment = Alignment.TopEnd, offset = IntOffset(0, up)) {
            PhotoCircle { menu = true }
        }
    }

    // Dialog always opens in the centre of the screen on every phone
    if (menu) CenterDialog({ menu = false }) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(th.card).padding(vertical = 8.dp)
        ) {
            if (img != null) MenuItem(tr("pp_view", lang), th.text) { menu = false; view = true }
            MenuItem(tr(if (img != null) "pp_change" else "pp_add", lang), th.text) {
                menu = false
                pick()
            }
            if (img != null) MenuItem(tr("pp_remove", lang), th.accent) {
                menu = false
                ProfilePhoto.remove(ctx)
            }
        }
    }

    if (view && img != null) CenterDialog({ view = false }) {
        Image(
            bitmap = img,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape).clickable { view = false }
        )
    }
}

// First screen: photo is optional
@Composable
fun ProfilePhotoPicker() {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { ProfilePhoto.load(ctx) }
    val pick = rememberPhotoPicker()
    PhotoCircle { pick() }
}

@Composable
private fun PhotoCircle(onClick: () -> Unit) {
    val th = LocalTheme.current
    val img = ProfilePhoto.image
    Box(
        Modifier.size(88.dp).clip(CircleShape).border(2.dp, th.accent, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (img == null) {
            Box(Modifier.graphicsLayer(scaleX = 2.2f, scaleY = 2.2f)) { PersonIcon(Color.Transparent, th.text) }
        } else {
            Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
private fun MenuItem(label: String, color: Color, onClick: () -> Unit) {
    Text(
        label, color = color, fontSize = 17.sp,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 24.dp, vertical = 16.dp)
    )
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
    CenterDialog({ show = false }) {
        Column(
            Modifier.widthIn(max = 360.dp)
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

// Full-screen window with the content in the middle, so every phone shows it at the same place
@Composable
private fun CenterDialog(onClose: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // Some phones place the dialog window low, so force full screen and centre
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            window?.setGravity(Gravity.CENTER)
        }
        Box(
            Modifier.fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { onClose() } }
                .padding(horizontal = 32.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.widthIn(max = 360.dp).pointerInput(Unit) { detectTapGestures { } }) {
                content()
            }
        }
    }
}
