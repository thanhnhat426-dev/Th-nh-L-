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
import androidx.compose.foundation.layout.requiredSize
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
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.theme.AlertRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TechBlue
import java.util.Locale
import kotlin.math.PI

enum class PumpVisualMode(val titleVi: String, val titleEn: String) {
    LIVE_SIMULATION("Mô phỏng 3D", "3D Simulation"),
    MODEL_3D("Ảnh 3D Thiết bị", "3D Unit Image")
}

private data class PumpHotspotInfo(
    val xFrac: Float,
    val yFrac: Float,
    val code: String,
    val titleVi: String,
    val titleEn: String,
    val descVi: String,
    val descEn: String
)

private val pumpHotspots = listOf(
    PumpHotspotInfo(
        0.21f, 0.44f, "5040FSJ / hút 50mm",
        "1. Cửa hút (Suction Nozzle)", "1. Suction Nozzle",
        "Mặt bích trên đường tâm trục ở mặt trước vỏ bơm (50 mm theo ký hiệu [suy ra]). Trên tàu lắp đồng hồ áp suất–chân không (compound gauge).",
        "Front flange on shaft centreline (50 mm inferred from 5040FSJ). Fits a compound gauge in shipboard piping."
    ),
    PumpHotspotInfo(
        0.26f, 0.22f, "5040FSJ / đẩy 40mm",
        "2. Cửa đẩy (Discharge Nozzle)", "2. Discharge Nozzle",
        "Mặt bích 4 lỗ bu lông hướng thẳng lên đỉnh vỏ (40 mm [suy ra]). Thứ tự van từ bơm ra: van một chiều → van chặn.",
        "4-bolt vertical flange on casing top (40 mm inferred). Valve order from pump: non-return valve then stop valve."
    ),
    PumpHotspotInfo(
        0.31f, 0.41f, "F102 · Cánh kín",
        "3. Vỏ xoắn ốc & Bánh công tác", "3. Volute Casing & Impeller",
        "Vỏ gang đúc xanh công nghiệp có gân tăng cứng; mô hình cắt bổ F102 lộ bánh công tác kín sơn đỏ với đĩa trước/sau & đai ốc dạng chụp.",
        "Green cast-iron volute with stiffening ribs; F102 cutaway exposes red closed impeller with shrouds & domed cap nut."
    ),
    PumpHotspotInfo(
        0.46f, 0.43f, "EBARA · Tết chèn",
        "4. Giá đỡ ổ bi & Làm kín trục", "4. Bearing Bracket & Sealing",
        "Giá đỡ chữ EBARA có cửa sổ hở nhìn thấy trục và nắp ép tết 2 bu lông [suy ra]. Mô hình cắt bổ lộ 2 ổ trục & cốc tra dầu bằng đồng.",
        "EBARA bracket window reveals shaft & 2-bolt gland follower [inferred]. Cutaway shows 2 bearing seats & brass oil cup."
    ),
    PumpHotspotInfo(
        0.68f, 0.34f, "TEFC · Khớp đỏ",
        "5. Khớp nối đàn hồi & Động cơ TEFC", "5. Coupling & TEFC Motor",
        "Khớp nối mặt bích chốt bọc cao su đỏ (mô hình chưa có tấm che — bơm thật bắt buộc che!). Mô hình cắt bổ lộ rôto lồng sóc đỏ & cuộn đồng.",
        "Flexible flange coupling with red rubber bushes (guard missing on lab unit!). Cutaway exposes red squirrel-cage rotor & copper windings."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CentrifugalPump3DSection(
    isEnglish: Boolean,
    isCutaway: Boolean = false,
    onToggleCutaway: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var visualMode by remember { mutableStateOf(PumpVisualMode.LIVE_SIMULATION) }
    var isRunning by remember { mutableStateOf(true) }
    var useMechanicalSeal by remember { mutableStateOf(false) }
    var vfdReducedSpeed by remember { mutableStateOf(false) } // false = 1450 RPM, true = 1160 RPM (80%)
    var strainerBlocked by remember { mutableStateOf(false) }
    var activeHotspotIndex by remember { mutableIntStateOf(0) }
    var isFullscreenOpen by remember { mutableStateOf(false) }

    val controller3D = rememberCompressor3DController()
    var impellerAngleRad by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(controller3D) {
        controller3D.yawDeg = PumpCameraPreset.ISOMETRIC.yaw
        controller3D.pitchDeg = PumpCameraPreset.ISOMETRIC.pitch
        controller3D.zoom = PumpCameraPreset.ISOMETRIC.zoom
    }

    LaunchedEffect(isRunning, vfdReducedSpeed) {
        if (!isRunning) return@LaunchedEffect
        var lastNanos = 0L
        val omega = if (vfdReducedSpeed) 3.4f else 4.8f
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    impellerAngleRad = (impellerAngleRad + omega * dt) % (2f * PI.toFloat())
                }
                lastNanos = frameNanos
            }
        }
    }

    // Telemetry synchronized with PDF worked example (CentrifugalPumpCatalog)
    val rpm = if (!isRunning) 0 else if (vfdReducedSpeed) 1160 else 1450
    val flowM3h = when {
        !isRunning -> 0f
        strainerBlocked && vfdReducedSpeed -> 64f
        strainerBlocked -> 78f
        vfdReducedSpeed -> 96f
        else -> 120f
    }
    val headM = when {
        !isRunning -> 0f
        strainerBlocked && vfdReducedSpeed -> 13.8f
        strainerBlocked -> 20.5f
        vfdReducedSpeed -> 19.2f
        else -> 30.0f
    }
    val shaftPowerKw = when {
        !isRunning -> 0f
        vfdReducedSpeed -> 6.77f
        else -> 13.23f
    }
    val npshAM = if (strainerBlocked) 2.15f else 9.85f

    fun applyPreset(preset: PumpCameraPreset) {
        controller3D.animateTo(preset.yaw, preset.pitch, preset.zoom)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isEnglish) "Interactive 3D Pump Model" else "Mô hình 3D Bơm ly tâm",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isRunning) {
                        "$rpm RPM · Ps ≈ ${String.format(Locale.US, "%.2f", shaftPowerKw)} kW"
                    } else {
                        if (isEnglish) "Standby · 0 RPM" else "Đang dừng · 0 RPM"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = TechBlue
                )
            }

            // Visual Mode & Unit Variant Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PumpVisualMode.entries.forEach { mode ->
                    FilterChip(
                        selected = visualMode == mode,
                        onClick = { visualMode = mode },
                        label = { Text(if (isEnglish) mode.titleEn else mode.titleVi) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("pump_visual_mode_${mode.name.lowercase()}")
                    )
                }
                if (visualMode == PumpVisualMode.LIVE_SIMULATION) {
                    FilterChip(
                        selected = isCutaway,
                        onClick = { onToggleCutaway(!isCutaway) },
                        label = {
                            Text(
                                if (isCutaway) {
                                    if (isEnglish) "Model: Cutaway F102" else "Cắt bổ F102"
                                } else {
                                    if (isEnglish) "Model: Full 5040FSJ" else "5040FSJ nguyên chiếc"
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.testTag("pump_sim_cutaway_toggle")
                    )
                }
            }

            when (visualMode) {
                PumpVisualMode.LIVE_SIMULATION -> {
                    InteractivePump3DViewport(
                        controller = controller3D,
                        impellerAngleRad = impellerAngleRad,
                        isRunning = isRunning,
                        isCutaway = isCutaway,
                        useMechanicalSeal = useMechanicalSeal,
                        strainerBlocked = strainerBlocked,
                        flowM3h = flowM3h,
                        headM = headM,
                        npshAM = npshAM,
                        isEnglish = isEnglish,
                        isFullscreen = false,
                        onResetView = { applyPreset(PumpCameraPreset.ISOMETRIC) },
                        onOpenFullscreen = { isFullscreenOpen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(295.dp)
                    )

                    // Camera Preset Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = controller3D.autoOrbit,
                            onClick = { controller3D.autoOrbit = !controller3D.autoOrbit },
                            label = { Text(if (isEnglish) "Auto-Orbit" else "Tự xoay 3D") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("pump_inline_auto_orbit")
                        )

                        PumpCameraPreset.entries.forEach { preset ->
                            AssistChip(
                                onClick = { applyPreset(preset) },
                                label = {
                                    Text(
                                        text = if (isEnglish) preset.titleEn else preset.titleVi,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }

                    AnimatedVisibility(visible = strainerBlocked && isRunning) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = if (isEnglish) {
                                        "Cavitation Alert: Fouled strainer increased hf(suction) → NPSHa (2.15 m) < NPSHr (4.59 m)! Vapor bubbles pitting impeller."
                                    } else {
                                        "Cảnh báo xâm thực: Phin lọc tắc làm tăng hf(hút) → NPSHa (2,15 m) < NPSHr (4,59 m)! Bọt hơi sụp vỡ gây rỗ cánh."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Operational Controls
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = { isRunning = !isRunning },
                            label = {
                                Text(
                                    if (isRunning) {
                                        if (isEnglish) "Pause" else "Tạm dừng"
                                    } else {
                                        if (isEnglish) "Start Pump" else "Khởi động bơm"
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
                            ),
                            modifier = Modifier.testTag("pump_sim_run_toggle")
                        )

                        AssistChip(
                            onClick = { useMechanicalSeal = !useMechanicalSeal },
                            label = {
                                Text(
                                    if (useMechanicalSeal) {
                                        if (isEnglish) "Seal: Mechanical" else "Phớt cơ khí"
                                    } else {
                                        if (isEnglish) "Seal: Gland Packing" else "Hộp tết (rỉ giọt)"
                                    }
                                )
                            },
                            modifier = Modifier.testTag("pump_sim_seal_toggle")
                        )

                        AssistChip(
                            onClick = { vfdReducedSpeed = !vfdReducedSpeed },
                            label = {
                                Text(
                                    if (vfdReducedSpeed) {
                                        if (isEnglish) "VFD 80% (1160 RPM)" else "VFD 80% (−48,8% Ps)"
                                    } else {
                                        if (isEnglish) "Rated 1450 RPM" else "Định mức 1450 RPM"
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            },
                            modifier = Modifier.testTag("pump_sim_vfd_toggle")
                        )

                        AssistChip(
                            onClick = { strainerBlocked = !strainerBlocked },
                            label = {
                                Text(
                                    if (strainerBlocked) {
                                        if (isEnglish) "Strainer: FOULED" else "Phin lọc: TẮC"
                                    } else {
                                        if (isEnglish) "Strainer: CLEAN" else "Phin lọc: SẠCH"
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = if (strainerBlocked) AlertRed else TechBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (strainerBlocked) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.testTag("pump_sim_strainer_toggle")
                        )

                        AssistChip(
                            onClick = { isFullscreenOpen = true },
                            label = { Text(if (isEnglish) "Fullscreen 3D" else "Toàn màn hình") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("pump_sim_fullscreen_chip")
                        )
                    }
                }

                PumpVisualMode.MODEL_3D -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PumpStaticPhotoViewport(
                            activeHotspotIndex = activeHotspotIndex,
                            onSelectHotspot = { activeHotspotIndex = it },
                            isEnglish = isEnglish,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        )

                        val hs = pumpHotspots[activeHotspotIndex]
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) hs.titleEn else hs.titleVi,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = hs.code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TechBlue
                                    )
                                }
                                Text(
                                    text = if (isEnglish) hs.descEn else hs.descVi,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (isFullscreenOpen) {
        PumpSimulationFullscreenDialog(
            controller = controller3D,
            impellerAngleRad = impellerAngleRad,
            isRunning = isRunning,
            isCutaway = isCutaway,
            useMechanicalSeal = useMechanicalSeal,
            vfdReducedSpeed = vfdReducedSpeed,
            strainerBlocked = strainerBlocked,
            flowM3h = flowM3h,
            headM = headM,
            npshAM = npshAM,
            rpm = rpm,
            shaftPowerKw = shaftPowerKw,
            isEnglish = isEnglish,
            onApplyPreset = { applyPreset(it) },
            onToggleRun = { isRunning = !isRunning },
            onToggleCutaway = { onToggleCutaway(!isCutaway) },
            onToggleSeal = { useMechanicalSeal = !useMechanicalSeal },
            onToggleVfd = { vfdReducedSpeed = !vfdReducedSpeed },
            onToggleStrainer = { strainerBlocked = !strainerBlocked },
            onDismiss = { isFullscreenOpen = false }
        )
    }
}

@Composable
private fun InteractivePump3DViewport(
    controller: Compressor3DController,
    impellerAngleRad: Float,
    isRunning: Boolean,
    isCutaway: Boolean,
    useMechanicalSeal: Boolean,
    strainerBlocked: Boolean,
    flowM3h: Float,
    headM: Float,
    npshAM: Float,
    isEnglish: Boolean,
    isFullscreen: Boolean,
    onResetView: () -> Unit,
    onOpenFullscreen: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (isFullscreen) 16.dp else 12.dp))
            .background(Color(0xFF1E2734))
            .border(1.dp, Color(0xFF3E4C61), RoundedCornerShape(if (isFullscreen) 16.dp else 12.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .interactive3DGestures(controller = controller)
        ) {
            drawCentrifugalPump3DScene(
                yawDeg = controller.yawDeg,
                pitchDeg = controller.pitchDeg,
                zoom = controller.zoom,
                panOffset = controller.panOffset,
                impellerAngleRad = impellerAngleRad,
                isRunning = isRunning,
                isCutaway = isCutaway,
                useMechanicalSeal = useMechanicalSeal,
                strainerBlocked = strainerBlocked,
                flowM3h = flowM3h,
                headM = headM,
                isEnglish = isEnglish,
                textMeasurer = textMeasurer
            )
        }

        // Top Telemetry Pills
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
                    label = if (isEnglish) "Flow Q" else "Lưu lượng Q",
                    value = String.format(Locale.US, "%.0f m³/h", flowM3h),
                    accent = Color(0xFF68A4E0),
                    modifier = Modifier.weight(1f)
                )
                SimulationTelemetryPill(
                    label = if (isEnglish) "Head H" else "Cột áp H",
                    value = String.format(Locale.US, "%.1f m", headM),
                    accent = Color(0xFF2DD4BF),
                    modifier = Modifier.weight(1f)
                )
                SimulationTelemetryPill(
                    label = "NPSHa",
                    value = String.format(Locale.US, "%.1f m", npshAM),
                    accent = if (strainerBlocked) Color(0xFFE27272) else Color(0xFF52B77A),
                    modifier = Modifier.weight(1f)
                )
            }

            if (onOpenFullscreen != null) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xE8283445),
                    border = BorderStroke(1.dp, Color(0xFF50627B)),
                    modifier = Modifier
                        .requiredSize(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenFullscreen)
                        .testTag("pump_sim_fullscreen_button")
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

        // Bottom Gesture Hint + Uniform Zoom/Reset Controls (48.dp touch target, 38.dp visual circle)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xD8232D3B),
                border = BorderStroke(1.dp, Color(0xFF3E4C61)),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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
                            "Drag 3D · Pinch (${String.format(Locale.US, "%.1fx", controller.zoom)})"
                        } else {
                            "Kéo xoay · Chụm (${String.format(Locale.US, "%.1fx", controller.zoom)})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactViewportIconButton(
                    icon = Icons.Default.Remove,
                    contentDescription = if (isEnglish) "Zoom out" else "Thu nhỏ",
                    onClick = { controller.adjustZoom(-0.22f) },
                    testTag = if (isFullscreen) "pump_fs_zoom_out" else "pump_inline_zoom_out"
                )
                CompactViewportIconButton(
                    icon = Icons.Default.Add,
                    contentDescription = if (isEnglish) "Zoom in" else "Phóng to",
                    onClick = { controller.adjustZoom(0.22f) },
                    testTag = if (isFullscreen) "pump_fs_zoom_in" else "pump_inline_zoom_in"
                )
                CompactViewportIconButton(
                    icon = Icons.Default.Refresh,
                    contentDescription = if (isEnglish) "Reset 3D view" else "Đặt lại góc nhìn 3D",
                    onClick = onResetView,
                    testTag = if (isFullscreen) "pump_fs_reset_view" else "pump_inline_reset_view"
                )
            }
        }
    }
}

@Composable
private fun PumpStaticPhotoViewport(
    activeHotspotIndex: Int,
    onSelectHotspot: (Int) -> Unit,
    isEnglish: Boolean,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF1F5F9))
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.count { it.pressed }
                        if (pressed == 0) break
                        if (pressed >= 2) {
                            val z = event.calculateZoom()
                            val p = event.calculatePan()
                            if (z != 1f) zoom = (zoom * z).coerceIn(1f, 3.0f)
                            if (zoom > 1.01f && p != Offset.Zero) {
                                val maxX = size.width * (zoom - 1f) * 0.5f
                                val maxY = size.height * (zoom - 1f) * 0.5f
                                panOffset = Offset(
                                    (panOffset.x + p.x).coerceIn(-maxX, maxX),
                                    (panOffset.y + p.y).coerceIn(-maxY, maxY)
                                )
                            } else if (zoom <= 1.01f) panOffset = Offset.Zero
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else if (zoom > 1.01f) {
                            val p = event.calculatePan()
                            if (p != Offset.Zero) {
                                val maxX = size.width * (zoom - 1f) * 0.5f
                                val maxY = size.height * (zoom - 1f) * 0.5f
                                panOffset = Offset(
                                    (panOffset.x + p.x).coerceIn(-maxX, maxX),
                                    (panOffset.y + p.y).coerceIn(-maxY, maxY)
                                )
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = panOffset.x
                    translationY = panOffset.y
                }
        ) {
            val boxW = maxWidth
            val boxH = maxHeight
            Image(
                painter = painterResource(id = R.drawable.img_centrifugal_pump_3d),
                contentDescription = if (isEnglish) "Marine Centrifugal Pump 3D unit" else "Ảnh 3D máy bơm ly tâm tàu thủy",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            pumpHotspots.forEachIndexed { idx, hs ->
                Surface(
                    modifier = Modifier
                        .offset(x = boxW * hs.xFrac - 15.dp, y = boxH * hs.yFrac - 15.dp)
                        .size(30.dp)
                        .clickable { onSelectHotspot(idx) },
                    shape = CircleShape,
                    color = if (activeHotspotIndex == idx) Color(0xFFB45309) else Color(0xFF003B73),
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactViewportIconButton(
                icon = Icons.Default.Remove,
                contentDescription = if (isEnglish) "Zoom out" else "Thu nhỏ",
                onClick = {
                    zoom = (zoom - 0.25f).coerceIn(1f, 3.0f)
                    if (zoom <= 1.01f) panOffset = Offset.Zero
                },
                testTag = "pump_photo_zoom_out"
            )
            CompactViewportIconButton(
                icon = Icons.Default.Add,
                contentDescription = if (isEnglish) "Zoom in" else "Phóng to",
                onClick = { zoom = (zoom + 0.25f).coerceIn(1f, 3.0f) },
                testTag = "pump_photo_zoom_in"
            )
            CompactViewportIconButton(
                icon = Icons.Default.Refresh,
                contentDescription = if (isEnglish) "Reset zoom" else "Đặt lại thu phóng",
                onClick = { zoom = 1f; panOffset = Offset.Zero },
                testTag = "pump_photo_reset_view"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PumpSimulationFullscreenDialog(
    controller: Compressor3DController,
    impellerAngleRad: Float,
    isRunning: Boolean,
    isCutaway: Boolean,
    useMechanicalSeal: Boolean,
    vfdReducedSpeed: Boolean,
    strainerBlocked: Boolean,
    flowM3h: Float,
    headM: Float,
    npshAM: Float,
    rpm: Int,
    shaftPowerKw: Float,
    isEnglish: Boolean,
    onApplyPreset: (PumpCameraPreset) -> Unit,
    onToggleRun: () -> Unit,
    onToggleCutaway: () -> Unit,
    onToggleSeal: () -> Unit,
    onToggleVfd: () -> Unit,
    onToggleStrainer: () -> Unit,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "3D Centrifugal Pump Simulator" else "Mô phỏng 3D · Máy bơm ly tâm",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF1F5F9),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isRunning) {
                                "$rpm RPM · Ps ≈ ${String.format(Locale.US, "%.2f", shaftPowerKw)} kW · NPSHa ${String.format(Locale.US, "%.1f", npshAM)} m"
                            } else {
                                if (isEnglish) "STOPPED (0 RPM)" else "ĐANG DỪNG (0 RPM)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7DD3FC)
                        )
                    }

                    FilterChip(
                        selected = controller.autoOrbit,
                        onClick = { controller.autoOrbit = !controller.autoOrbit },
                        label = { Text(if (isEnglish) "Auto-Orbit" else "Tự xoay") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color(0xFF232F3F),
                            labelColor = Color(0xFFE2E8F0),
                            iconColor = Color(0xFF7DD3FC),
                            selectedContainerColor = Color(0xFF003B73),
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = controller.autoOrbit,
                            borderColor = Color(0xFF475970),
                            selectedBorderColor = Color(0xFF38BDF8)
                        )
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF283445),
                        border = BorderStroke(1.dp, Color(0xFF50627B)),
                        modifier = Modifier
                            .requiredSize(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("pump_fs_close_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.FullscreenExit,
                                contentDescription = if (isEnglish) "Exit fullscreen" else "Thoát toàn màn hình",
                                tint = Color(0xFFF1F5F9)
                            )
                        }
                    }
                }

                // Preset Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PumpCameraPreset.entries.forEach { preset ->
                        AssistChip(
                            onClick = { onApplyPreset(preset) },
                            label = {
                                Text(
                                    text = if (isEnglish) preset.titleEn else preset.titleVi,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = Color(0xFF232F3F),
                                labelColor = Color(0xFFE2E8F0)
                            ),
                            border = AssistChipDefaults.assistChipBorder(
                                enabled = true,
                                borderColor = Color(0xFF475970)
                            )
                        )
                    }
                }

                InteractivePump3DViewport(
                    controller = controller,
                    impellerAngleRad = impellerAngleRad,
                    isRunning = isRunning,
                    isCutaway = isCutaway,
                    useMechanicalSeal = useMechanicalSeal,
                    strainerBlocked = strainerBlocked,
                    flowM3h = flowM3h,
                    headM = headM,
                    npshAM = npshAM,
                    isEnglish = isEnglish,
                    isFullscreen = true,
                    onResetView = { onApplyPreset(PumpCameraPreset.ISOMETRIC) },
                    onOpenFullscreen = null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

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
                                    if (isEnglish) "Start" else "Khởi động"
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
                            containerColor = Color(0xFF003B73),
                            labelColor = Color.White,
                            leadingIconContentColor = Color.White
                        )
                    )
                    AssistChip(
                        onClick = onToggleCutaway,
                        label = {
                            Text(
                                if (isCutaway) {
                                    if (isEnglish) "Cutaway F102" else "Cắt bổ F102"
                                } else {
                                    if (isEnglish) "Full 5040FSJ" else "5040FSJ"
                                }
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isCutaway) Color(0xFF991B1B) else Color(0xFF232F3F),
                            labelColor = Color.White
                        )
                    )
                    AssistChip(
                        onClick = onToggleSeal,
                        label = {
                            Text(
                                if (useMechanicalSeal) {
                                    if (isEnglish) "Mech. Seal" else "Phớt cơ khí"
                                } else {
                                    if (isEnglish) "Gland Packing" else "Hộp tết"
                                }
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0xFF232F3F),
                            labelColor = Color(0xFFE2E8F0)
                        )
                    )
                    AssistChip(
                        onClick = onToggleVfd,
                        label = {
                            Text(if (vfdReducedSpeed) "VFD 80%" else "1450 RPM")
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0xFF232F3F),
                            labelColor = Color(0xFFE2E8F0)
                        )
                    )
                    AssistChip(
                        onClick = onToggleStrainer,
                        label = {
                            Text(
                                if (strainerBlocked) {
                                    if (isEnglish) "Strainer: FOULED" else "Phin lọc: TẮC"
                                } else {
                                    if (isEnglish) "Strainer: CLEAN" else "Phin lọc: SẠCH"
                                }
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (strainerBlocked) Color(0xFF7F1D1D) else Color(0xFF232F3F),
                            labelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}
