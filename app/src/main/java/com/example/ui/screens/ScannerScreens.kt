package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.SettingsInputAntenna
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.ScannedRemote
import com.example.ui.components.LiquidGlassAmbientBackground
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.NeonGlassPillButton
import com.example.ui.components.rememberNeonPhase
import com.example.ui.theme.GlassCard
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.LocalNeonPalette
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun PhysicalRemoteScannerScreen(
    scannedRemotes: List<ScannedRemote>,
    isAnalyzing: Boolean,
    scannerError: String?,
    hasIrBlaster: Boolean,
    irEngineEnabled: Boolean,
    onToggleIrEngine: (Boolean) -> Unit,
    onImageCaptured: (Bitmap) -> Unit,
    onOpenSavedRemote: (ScannedRemote) -> Unit,
    onDeleteRemote: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val neonPhase = rememberNeonPhase(4400)
    val palette = LocalNeonPalette.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream)
                    if (decoded != null) {
                        val maxSide = 1024
                        val scale = (maxSide.toFloat() / maxOf(decoded.width, decoded.height)).coerceAtMost(1f)
                        val resized = if (scale < 1f) {
                            Bitmap.createScaledBitmap(
                                decoded,
                                (decoded.width * scale).toInt(),
                                (decoded.height * scale).toInt(),
                                true
                            )
                        } else decoded
                        onImageCaptured(resized)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LiquidGlassAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("scanner_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Physical Remote Scanner",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "Scan any TV, AC, or Set-Top Box remote",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
            }

            // Hardware IR Signal Engine Toggle
            NeonGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                borderWidth = 1.3.dp,
                glowWidth = 4.dp,
                phase = neonPhase
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SettingsInputAntenna,
                        contentDescription = null,
                        tint = if (hasIrBlaster) StatusConnectedGreen else palette.c2,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hardware IR Signal Engine", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                        Text(
                            text = if (hasIrBlaster) "IR Blaster ready" else "No built-in IR blaster detected",
                            fontSize = 11.sp,
                            color = if (hasIrBlaster) StatusConnectedGreen else TextTertiary
                        )
                    }
                    Switch(
                        checked = irEngineEnabled,
                        onCheckedChange = onToggleIrEngine,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.c1
                        ),
                        modifier = Modifier.testTag("scanner_ir_toggle")
                    )
                }
            }

            // Camera Preview or Permission Prompt inside glowing frame
            NeonGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
                cornerRadius = 26.dp,
                borderWidth = 1.8.dp,
                glowWidth = 7.dp,
                phase = neonPhase
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (hasCameraPermission) {
                        AndroidView(
                            factory = { ctx ->
                                PreviewView(ctx).also { previewView ->
                                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                    cameraProviderFuture.addListener({
                                        try {
                                            val provider = cameraProviderFuture.get()
                                            val preview = Preview.Builder().build().also {
                                                it.surfaceProvider = previewView.surfaceProvider
                                            }
                                            provider.unbindAll()
                                            provider.bindToLifecycle(
                                                lifecycleOwner,
                                                CameraSelector.DEFAULT_BACK_CAMERA,
                                                preview,
                                                imageCapture
                                            )
                                        } catch (_: Exception) {
                                        }
                                    }, ContextCompat.getMainExecutor(ctx))
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        // Viewfinder corners overlay
                        Box(
                            modifier = Modifier
                                .size(width = 160.dp, height = 210.dp)
                                .border(1.5.dp, palette.c1.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, null, tint = palette.c1, modifier = Modifier.size(38.dp))
                            Text(
                                text = "Grant Camera access to scan physical remotes live, or upload a photo from your gallery.",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            NeonGlassPillButton(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Allow Camera", modifier = Modifier.padding(horizontal = 18.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (isAnalyzing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CircularProgressIndicator(color = palette.c1, modifier = Modifier.size(34.dp))
                                Text("ColorOS AI is mapping buttons...", fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            if (!scannerError.isNullOrBlank()) {
                Text(
                    text = scannerError,
                    fontSize = 12.sp,
                    color = StatusDisconnectedRed,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Capture & Gallery Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeonGlassPillButton(
                    onClick = {
                        if (hasCameraPermission && !isAnalyzing) {
                            imageCapture.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = imageProxyToBitmap(image)
                                        image.close()
                                        if (bmp != null) onImageCaptured(bmp)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                    }
                                }
                            )
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("scanner_capture_button"),
                    cornerRadius = 26.dp,
                    borderWidth = 1.6.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CameraAlt, null, tint = palette.c1, modifier = Modifier.size(19.dp))
                        Text("Capture Remote", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                    }
                }

                NeonGlassPillButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("scanner_gallery_button"),
                    cornerRadius = 26.dp,
                    borderWidth = 1.6.dp,
                    phase = (neonPhase + 180f) % 360f
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.PhotoLibrary, null, tint = palette.c4, modifier = Modifier.size(19.dp))
                        Text("Pick Photo", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                    }
                }
            }

            // Saved Scanned Remotes
            Text(
                text = "Saved Scanned Remotes (${scannedRemotes.size})",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = TextSecondary
            )

            if (scannedRemotes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .padding(vertical = 22.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Capture or pick a photo of any remote to generate a live digital layout here.",
                        fontSize = 12.5.sp,
                        color = TextTertiary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(scannedRemotes, key = { it.id }) { rem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(GlassElevated)
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
                                .clickable { onOpenSavedRemote(rem) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SettingsRemote, null, tint = palette.c1, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rem.name, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = TextPrimary)
                                Text("${rem.brand} • ${rem.categoryEnum.displayName} • ${rem.buttons.size} keys", fontSize = 11.sp, color = TextTertiary)
                            }
                            IconButton(onClick = { onDeleteRemote(rem.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete remote", tint = StatusDisconnectedRed, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScannedRemoteInteractiveScreen(
    remote: ScannedRemote,
    allRemotes: List<ScannedRemote>,
    hapticsEnabled: Boolean,
    onPressKey: (label: String, code: String) -> Unit,
    onSelectRemote: (ScannedRemote) -> Unit,
    onDeleteRemote: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val view = LocalView.current
    val neonPhase = rememberNeonPhase(4600)
    val palette = LocalNeonPalette.current
    val keys = remember(remote) { remote.parsedButtons() }

    LiquidGlassAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("scanned_remote_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = remote.name,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${remote.brand} • ${remote.categoryEnum.displayName} • ${keys.size} buttons",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = { onDeleteRemote(remote.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, "Delete", tint = StatusDisconnectedRed)
                }
            }

            // Switch between multiple saved scanned remotes
            if (allRemotes.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allRemotes.forEach { item ->
                        val active = item.id == remote.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) palette.c1.copy(alpha = 0.25f) else GlassCard)
                                .border(1.dp, if (active) palette.c1 else Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                                .clickable { onSelectRemote(item) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(item.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (active) TextPrimary else TextSecondary)
                        }
                    }
                }
            }

            // Generated Live Interactive Button Grid
            NeonGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cornerRadius = 28.dp,
                borderWidth = 1.6.dp,
                glowWidth = 6.dp,
                phase = neonPhase
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(keys) { spec ->
                        val isPower = spec.category == "POWER"
                        val accent = when (spec.category) {
                            "POWER" -> StatusDisconnectedRed
                            "VOLUME" -> palette.c1
                            "CHANNEL" -> palette.c4
                            "MODE" -> palette.c3
                            else -> Color.White
                        }
                        Box(
                            modifier = Modifier
                                .height(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isPower) StatusDisconnectedRed.copy(alpha = 0.2f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(1.2.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                .clickable {
                                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    onPressKey(spec.label, spec.code)
                                }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (isPower) {
                                    Icon(Icons.Rounded.PowerSettingsNew, null, tint = StatusDisconnectedRed, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = spec.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isPower) StatusDisconnectedRed else TextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    return try {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val matrix = Matrix().apply { postRotate(image.imageInfo.rotationDegrees.toFloat()) }
        val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        val maxSide = 1024
        val scale = (maxSide.toFloat() / maxOf(rotated.width, rotated.height)).coerceAtMost(1f)
        if (scale < 1f) {
            Bitmap.createScaledBitmap(
                rotated,
                (rotated.width * scale).toInt(),
                (rotated.height * scale).toInt(),
                true
            )
        } else rotated
    } catch (_: Exception) {
        null
    }
}
