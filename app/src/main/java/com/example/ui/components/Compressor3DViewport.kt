package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.LocalizedCompressorContent
import java.util.Locale
import kotlin.math.abs
import kotlin.math.exp

enum class CameraPreset(
    val titleVi: String,
    val titleEn: String,
    val yaw: Float,
    val pitch: Float,
    val zoom: Float
) {
    ISOMETRIC("3D Chuẩn", "Iso 3D", -26f, 20f, 1.0f),
    FRONT_CUTAWAY("Mặt cắt trước", "Front", 0f, 8f, 1.08f),
    MOTOR_SIDE("Phía động cơ", "Motor Side", 46f, 18f, 1.05f),
    TOP_VIEW("Nhìn từ trên", "Top View", -14f, 52f, 1.02f)
}

@Stable
class Compressor3DController(
    initialYaw: Float = CameraPreset.ISOMETRIC.yaw,
    initialPitch: Float = CameraPreset.ISOMETRIC.pitch,
    initialZoom: Float = CameraPreset.ISOMETRIC.zoom
) {
    var yawDeg by mutableFloatStateOf(initialYaw)
    var pitchDeg by mutableFloatStateOf(initialPitch)
    var zoom by mutableFloatStateOf(initialZoom)
    var panOffset by mutableStateOf(Offset.Zero)
    var autoOrbit by mutableStateOf(false)

    internal var yawVelocity by mutableFloatStateOf(0f)
    internal var pitchVelocity by mutableFloatStateOf(0f)
    internal var isDragging by mutableStateOf(false)

    private var targetYaw: Float? by mutableStateOf(null)
    private var targetPitch: Float? by mutableStateOf(null)
    private var targetZoom: Float? by mutableStateOf(null)
    private var targetPan: Offset? by mutableStateOf(null)

    fun animateToPreset(preset: CameraPreset) {
        autoOrbit = false
        yawVelocity = 0f
        pitchVelocity = 0f
        targetYaw = preset.yaw
        targetPitch = preset.pitch
        targetZoom = preset.zoom
        targetPan = Offset.Zero
    }

    fun adjustZoom(delta: Float) {
        targetZoom = (zoom + delta).coerceIn(0.65f, 3.0f)
    }

    fun cancelProgrammaticTransition() {
        targetYaw = null
        targetPitch = null
        targetZoom = null
        targetPan = null
    }

    fun stepFrame(dtSec: Float) {
        if (dtSec <= 0f || dtSec > 0.1f) return

        // Smooth interpolation toward preset / zoom target
        val tYaw = targetYaw
        val tPitch = targetPitch
        val tZoom = targetZoom
        val tPan = targetPan
        val lerpAlpha = 1f - exp(-10f * dtSec)

        if (tYaw != null) {
            val diff = tYaw - yawDeg
            if (abs(diff) < 0.08f) {
                yawDeg = tYaw
                targetYaw = null
            } else {
                yawDeg += diff * lerpAlpha
            }
        }
        if (tPitch != null) {
            val diff = tPitch - pitchDeg
            if (abs(diff) < 0.08f) {
                pitchDeg = tPitch
                targetPitch = null
            } else {
                pitchDeg += diff * lerpAlpha
            }
        }
        if (tZoom != null) {
            val diff = tZoom - zoom
            if (abs(diff) < 0.005f) {
                zoom = tZoom
                targetZoom = null
            } else {
                zoom += diff * lerpAlpha
            }
        }
        if (tPan != null) {
            val dx = tPan.x - panOffset.x
            val dy = tPan.y - panOffset.y
            if (abs(dx) < 0.5f && abs(dy) < 0.5f) {
                panOffset = tPan
                targetPan = null
            } else {
                panOffset = Offset(panOffset.x + dx * lerpAlpha, panOffset.y + dy * lerpAlpha)
            }
        }

        if (!isDragging && tYaw == null && tPitch == null) {
            if (autoOrbit) {
                yawDeg += 18f * dtSec
            } else if (abs(yawVelocity) > 0.15f || abs(pitchVelocity) > 0.15f) {
                yawDeg += yawVelocity * dtSec
                pitchDeg = (pitchDeg + pitchVelocity * dtSec).coerceIn(-55f, 60f)
                val damping = exp(-5.2f * dtSec)
                yawVelocity *= damping
                pitchVelocity *= damping
            } else {
                yawVelocity = 0f
                pitchVelocity = 0f
            }
        }
    }
}

@Composable
fun rememberCompressor3DController(): Compressor3DController {
    val controller = remember { Compressor3DController() }
    LaunchedEffect(controller) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    controller.stepFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }
    return controller
}

fun Modifier.interactive3DGestures(
    controller: Compressor3DController,
    allowPanOnMultiTouch: Boolean = true
): Modifier = this.pointerInput(controller) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        controller.isDragging = true
        controller.cancelProgrammaticTransition()
        controller.autoOrbit = false
        controller.yawVelocity = 0f
        controller.pitchVelocity = 0f

        var prevCentroid = Offset.Zero
        var hasCentroid = false
        var lastEventTimeNanos = System.nanoTime()

        do {
            val event = awaitPointerEvent()
            val pressedPointers = event.changes.count { it.pressed }
            if (pressedPointers == 0) break

            val nowNanos = System.nanoTime()
            val dt = ((nowNanos - lastEventTimeNanos) / 1_000_000_000f).coerceIn(0.004f, 0.05f)
            lastEventTimeNanos = nowNanos

            if (pressedPointers >= 2) {
                val zoomChange = event.calculateZoom()
                val panChange = event.calculatePan()
                if (zoomChange != 1f) {
                    controller.zoom = (controller.zoom * zoomChange).coerceIn(0.65f, 3.0f)
                }
                if (allowPanOnMultiTouch && panChange != Offset.Zero) {
                    controller.panOffset = Offset(
                        x = (controller.panOffset.x + panChange.x).coerceIn(-450f, 450f),
                        y = (controller.panOffset.y + panChange.y).coerceIn(-350f, 350f)
                    )
                }
                hasCentroid = false
                event.changes.forEach { if (it.positionChanged()) it.consume() }
            } else {
                val centroid = event.calculateCentroid(useCurrent = true)
                if (!hasCentroid) {
                    prevCentroid = centroid
                    hasCentroid = true
                } else {
                    val delta = centroid - prevCentroid
                    prevCentroid = centroid
                    if (abs(delta.x) > 0.2f || abs(delta.y) > 0.2f) {
                        val dYaw = delta.x * 0.36f
                        val dPitch = delta.y * 0.28f
                        controller.yawDeg += dYaw
                        controller.pitchDeg = (controller.pitchDeg + dPitch).coerceIn(-55f, 60f)

                        // Exponential moving average for smooth flick inertia
                        val instantYawVel = dYaw / dt
                        val instantPitchVel = dPitch / dt
                        controller.yawVelocity = controller.yawVelocity * 0.65f + instantYawVel * 0.35f
                        controller.pitchVelocity = controller.pitchVelocity * 0.65f + instantPitchVel * 0.35f
                    }
                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                }
            }
        } while (event.changes.any { it.pressed })

        controller.isDragging = false
    }
}

@Composable
internal fun Interactive3DSimulationViewport(
    controller: Compressor3DController,
    crankAngleRad: Float,
    isRunning: Boolean,
    waterCoolingOpen: Boolean,
    stage1Bar: Float,
    stage2Bar: Float,
    gasTempLabel: String,
    isEnglish: Boolean,
    isFullscreen: Boolean,
    onOpenFullscreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (isFullscreen) 16.dp else 12.dp))
            .background(Color(0xFF1E2734))
            .border(1.dp, Color(0xFF3E4C61), RoundedCornerShape(if (isFullscreen) 16.dp else 12.dp))
            .interactive3DGestures(controller = controller)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCompressor3DScene(
                yawDeg = controller.yawDeg,
                pitchDeg = controller.pitchDeg,
                zoom = controller.zoom,
                panOffset = controller.panOffset,
                crankAngleRad = crankAngleRad,
                isRunning = isRunning,
                waterCoolingOpen = waterCoolingOpen,
                isEnglish = isEnglish,
                textMeasurer = textMeasurer
            )
        }

        // Top Telemetry Overlay
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SimulationTelemetryPill(
                    label = if (isEnglish) "Stage 1 (LP)" else "Cấp 1 (LP)",
                    value = String.format(Locale.US, "%.1f bar", stage1Bar),
                    accent = Color(0xFF68A4E0)
                )
                SimulationTelemetryPill(
                    label = if (waterCoolingOpen) {
                        if (isEnglish) "Water: OPEN" else "Nước: MỞ"
                    } else {
                        if (isEnglish) "Water: CLOSED" else "Nước: ĐÓNG"
                    },
                    value = gasTempLabel,
                    accent = if (waterCoolingOpen) Color(0xFF52B77A) else Color(0xFFE27272)
                )
                SimulationTelemetryPill(
                    label = if (isEnglish) "Stage 2 (HP)" else "Cấp 2 (HP)",
                    value = String.format(Locale.US, "%.1f bar", stage2Bar),
                    accent = Color(0xFFE0A346)
                )
            }

            if (onOpenFullscreen != null) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xE8283445),
                    border = BorderStroke(1.dp, Color(0xFF50627B)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenFullscreen)
                        .testTag("sim_fullscreen_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = if (isEnglish) "Expand fullscreen" else "Phóng to toàn màn hình",
                            tint = Color(0xFFE6ECF3),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Bottom Gesture Hint + Mini Zoom Controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xD8232D3B),
                border = BorderStroke(1.dp, Color(0xFF3E4C61))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        tint = Color(0xFF68A4E0),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isEnglish) {
                            "Drag 3D rotate · Pinch zoom (${String.format(Locale.US, "%.1fx", controller.zoom)})"
                        } else {
                            "Kéo xoay 3D · Chụm phóng to (${String.format(Locale.US, "%.1fx", controller.zoom)})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CompactViewportIconButton(
                    icon = Icons.Default.Remove,
                    contentDescription = if (isEnglish) "Zoom out" else "Thu nhỏ",
                    onClick = { controller.adjustZoom(-0.22f) },
                    testTag = if (isFullscreen) "fs_zoom_out" else "inline_zoom_out"
                )
                CompactViewportIconButton(
                    icon = Icons.Default.Add,
                    contentDescription = if (isEnglish) "Zoom in" else "Phóng to",
                    onClick = { controller.adjustZoom(0.22f) },
                    testTag = if (isFullscreen) "fs_zoom_in" else "inline_zoom_in"
                )
                CompactViewportIconButton(
                    icon = Icons.Default.Refresh,
                    contentDescription = if (isEnglish) "Reset 3D view" else "Đặt lại góc nhìn 3D",
                    onClick = { controller.animateToPreset(CameraPreset.ISOMETRIC) },
                    testTag = if (isFullscreen) "fs_reset_view" else "inline_reset_view"
                )
            }
        }
    }
}

@Composable
private fun CompactViewportIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xE0283445),
            border = BorderStroke(1.dp, Color(0xFF475970)),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color(0xFFE6ECF3),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun SimulationTelemetryPill(label: String, value: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xE8283445),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA8B5C6),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun Zoomable3DPhotoViewport(
    imageRes: Int,
    contentDescription: String,
    showHotspots: Boolean,
    activeHotspotIndex: Int,
    onSelectHotspot: (Int) -> Unit,
    isEnglish: Boolean,
    isFullscreen: Boolean,
    onOpenFullscreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val controller = rememberCompressor3DController()
    // Keep gentle tilt bounds suitable for 2.5D card inspection
    val tiltYaw = (controller.yawDeg - CameraPreset.ISOMETRIC.yaw).coerceIn(-24f, 24f)
    val tiltPitch = (controller.pitchDeg - CameraPreset.ISOMETRIC.pitch).coerceIn(-18f, 18f)

    val targetAspect = if (showHotspots) 4f / 3f else 16f / 9f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(if (isFullscreen) 16.dp else 12.dp))
            .background(Color(0xFF1F2936))
            .border(1.dp, Color(0xFF3E4C61), RoundedCornerShape(if (isFullscreen) 16.dp else 12.dp))
            .interactive3DGestures(controller = controller)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(targetAspect)
                .graphicsLayer {
                    cameraDistance = 16f * density
                    rotationY = tiltYaw
                    rotationX = -tiltPitch
                    scaleX = controller.zoom
                    scaleY = controller.zoom
                    translationX = controller.panOffset.x
                    translationY = controller.panOffset.y
                }
        ) {
            val boxWidth = maxWidth
            val boxHeight = maxHeight

            Image(
                painter = painterResource(id = imageRes),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            if (showHotspots) {
                val hotspotCoords = listOf(
                    0.30f to 0.65f,
                    0.47f to 0.56f,
                    0.60f to 0.34f,
                    0.28f to 0.28f,
                    0.16f to 0.72f
                )
                hotspotCoords.forEachIndexed { index, (xFrac, yFrac) ->
                    Surface(
                        modifier = Modifier
                            .offset(
                                x = boxWidth * xFrac,
                                y = boxHeight * yFrac
                            )
                            .size(30.dp)
                            .clickable { onSelectHotspot(index) },
                        shape = CircleShape,
                        color = if (activeHotspotIndex == index) {
                            Color(0xFFB45309)
                        } else {
                            Color(0xFF164B7A)
                        },
                        border = BorderStroke(2.dp, Color.White),
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        if (onOpenFullscreen != null) {
            Surface(
                shape = CircleShape,
                color = Color(0xE8283445),
                border = BorderStroke(1.dp, Color(0xFF50627B)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenFullscreen)
                    .testTag("photo_fullscreen_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = if (isEnglish) "Expand fullscreen" else "Phóng to toàn màn hình",
                        tint = Color(0xFFE6ECF3),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CompactViewportIconButton(
                icon = Icons.Default.Remove,
                contentDescription = if (isEnglish) "Zoom out" else "Thu nhỏ",
                onClick = { controller.adjustZoom(-0.25f) },
                testTag = "photo_zoom_out"
            )
            CompactViewportIconButton(
                icon = Icons.Default.Add,
                contentDescription = if (isEnglish) "Zoom in" else "Phóng to",
                onClick = { controller.adjustZoom(0.25f) },
                testTag = "photo_zoom_in"
            )
            CompactViewportIconButton(
                icon = Icons.Default.Refresh,
                contentDescription = if (isEnglish) "Reset view" else "Đặt lại góc nhìn",
                onClick = { controller.animateToPreset(CameraPreset.ISOMETRIC) },
                testTag = "photo_reset_view"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CompressorSimulationFullscreenDialog(
    visualMode: VisualMode,
    onSelectMode: (VisualMode) -> Unit,
    controller: Compressor3DController,
    crankAngleRad: Float,
    isRunning: Boolean,
    is60Hz: Boolean,
    waterCoolingOpen: Boolean,
    stage1Bar: Float,
    stage2Bar: Float,
    gasTempLabel: String,
    activeHotspotIndex: Int,
    onSelectHotspot: (Int) -> Unit,
    content: LocalizedCompressorContent,
    isEnglish: Boolean,
    onToggleRun: () -> Unit,
    onToggleFrequency: () -> Unit,
    onToggleWaterCooling: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF171F2A)),
            color = Color(0xFF171F2A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Fullscreen Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) {
                                "3D Principle Simulator · Yanmar 2T"
                            } else {
                                "Mô phỏng 3D Nguyên lý · Yanmar 2T"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                !isRunning -> if (isEnglish) "Motor STOPPED (0 RPM)" else "Động cơ ĐANG DỪNG (0 RPM)"
                                is60Hz -> "60 Hz · 440 V · 19 A · 1100 RPM"
                                else -> "50 Hz · 380 V · 22 A · 900 RPM"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (visualMode == VisualMode.LIVE_SIMULATION) {
                            FilterChip(
                                selected = controller.autoOrbit,
                                onClick = { controller.autoOrbit = !controller.autoOrbit },
                                label = {
                                    Text(if (isEnglish) "Auto-Orbit" else "Tự xoay")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("fs_auto_orbit")
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismiss)
                                .testTag("fs_close_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.FullscreenExit,
                                    contentDescription = if (isEnglish) "Exit fullscreen" else "Thoát toàn màn hình",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Mode Switcher + Camera Presets Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VisualMode.entries.forEach { mode ->
                        FilterChip(
                            selected = visualMode == mode,
                            onClick = { onSelectMode(mode) },
                            label = { Text(if (isEnglish) mode.titleEn else mode.titleVi) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    if (visualMode == VisualMode.LIVE_SIMULATION) {
                        Spacer(modifier = Modifier.width(4.dp))
                        CameraPreset.entries.forEach { preset ->
                            AssistChip(
                                onClick = { controller.animateToPreset(preset) },
                                label = {
                                    Text(
                                        text = if (isEnglish) preset.titleEn else preset.titleVi,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }

                // Main Expanded Viewport
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (visualMode) {
                        VisualMode.LIVE_SIMULATION -> {
                            Interactive3DSimulationViewport(
                                controller = controller,
                                crankAngleRad = crankAngleRad,
                                isRunning = isRunning,
                                waterCoolingOpen = waterCoolingOpen,
                                stage1Bar = stage1Bar,
                                stage2Bar = stage2Bar,
                                gasTempLabel = gasTempLabel,
                                isEnglish = isEnglish,
                                isFullscreen = true,
                                onOpenFullscreen = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        VisualMode.MODEL_3D -> {
                            Zoomable3DPhotoViewport(
                                imageRes = R.drawable.img_compressor_3d,
                                contentDescription = if (isEnglish) {
                                    "Fullscreen 3D model of Yanmar Mitsubishi 11 kW Main Air Compressor"
                                } else {
                                    "Mô hình 3D toàn màn hình máy nén khí Yanmar Mitsubishi 11 kW"
                                },
                                showHotspots = true,
                                activeHotspotIndex = activeHotspotIndex,
                                onSelectHotspot = onSelectHotspot,
                                isEnglish = isEnglish,
                                isFullscreen = true,
                                onOpenFullscreen = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        VisualMode.CUTAWAY_3D -> {
                            Zoomable3DPhotoViewport(
                                imageRes = R.drawable.img_compressor_cutaway_3d,
                                contentDescription = if (isEnglish) {
                                    "Fullscreen 3D cutaway diagram of Yanmar two-stage air compression"
                                } else {
                                    "Mặt cắt 3D toàn màn hình nguyên lý nén khí 2 cấp Yanmar"
                                },
                                showHotspots = false,
                                activeHotspotIndex = activeHotspotIndex,
                                onSelectHotspot = onSelectHotspot,
                                isEnglish = isEnglish,
                                isFullscreen = true,
                                onOpenFullscreen = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Active Hotspot Callout in MODEL_3D Fullscreen
                AnimatedVisibility(visible = visualMode == VisualMode.MODEL_3D) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = content.hotspotTitles[activeHotspotIndex],
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = content.hotspotDescriptions[activeHotspotIndex],
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // SOP Warning when Cooling Closed
                AnimatedVisibility(visible = !waterCoolingOpen && isRunning && visualMode == VisualMode.LIVE_SIMULATION) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isEnglish) {
                                    "SOP Alert: Cooling water valves CLOSED — overheating risk!"
                                } else {
                                    "Cảnh báo SOP: Van nước làm mát ĐANG ĐÓNG — nguy cơ quá nhiệt!"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Bottom Operational Control Dock
                if (visualMode == VisualMode.LIVE_SIMULATION) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = onToggleRun,
                            label = {
                                Text(
                                    if (isRunning) {
                                        if (isEnglish) "Pause" else "Tạm dừng"
                                    } else {
                                        if (isEnglish) "Start Unit" else "Khởi động"
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isRunning) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                        AssistChip(
                            onClick = onToggleFrequency,
                            label = {
                                Text(
                                    if (is60Hz) {
                                        if (isEnglish) "60 Hz (1100 RPM)" else "Lưới 60 Hz (1100 RPM)"
                                    } else {
                                        if (isEnglish) "50 Hz (900 RPM)" else "Lưới 50 Hz (900 RPM)"
                                    }
                                )
                            }
                        )
                        AssistChip(
                            onClick = onToggleWaterCooling,
                            label = {
                                Text(
                                    if (waterCoolingOpen) {
                                        if (isEnglish) "Water Valves: OPEN" else "Van nước đỏ: MỞ"
                                    } else {
                                        if (isEnglish) "Water Valves: CLOSED" else "Van nước đỏ: ĐÓNG"
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = if (waterCoolingOpen) Color(0xFF68A4E0) else Color(0xFFE27272),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (waterCoolingOpen) MaterialTheme.colorScheme.surfaceVariant
                                else MaterialTheme.colorScheme.errorContainer
                            )
                        )
                    }
                }
            }
        }
    }
}
