package com.example.ui.components

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CompressorCatalog
import com.example.ui.theme.AlertRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TechBlue
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class VisualMode(val titleVi: String, val titleEn: String) {
    MODEL_3D("Ảnh 3D Thiết bị", "3D Unit View"),
    CUTAWAY_3D("Mặt cắt 3D", "3D Cutaway"),
    LIVE_SIMULATION("Mô phỏng 3D", "3D Simulation")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompressorVisualAndSimulationSection(
    isEnglishNarration: Boolean,
    onToggleNarrationLanguage: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val content = remember(isEnglishNarration) {
        CompressorCatalog.localizedContent(isEnglishNarration)
    }

    var visualMode by remember { mutableStateOf(VisualMode.LIVE_SIMULATION) }
    var isRunning by remember { mutableStateOf(true) }
    var is60Hz by remember { mutableStateOf(false) }
    var waterCoolingOpen by remember { mutableStateOf(true) }
    var activeHotspotIndex by remember { mutableIntStateOf(0) }
    var isFullscreenOpen by remember { mutableStateOf(false) }

    val controller3D = rememberCompressor3DController()
    var crankAngleRad by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isRunning, is60Hz) {
        if (!isRunning) return@LaunchedEffect
        var lastNanos = 0L
        val angularVelocity = if (is60Hz) 4.4f else 3.6f
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    crankAngleRad = (crankAngleRad + angularVelocity * dt) % (2f * PI.toFloat())
                }
                lastNanos = frameNanos
            }
        }
    }

    val lpStrokeNorm = (1f - cos(crankAngleRad)) / 2f
    val hpStrokeNorm = (1f - cos(crankAngleRad + PI.toFloat())) / 2f
    val lpCompressing = sin(crankAngleRad) < 0f
    val hpCompressing = sin(crankAngleRad + PI.toFloat()) < 0f
    val stage1Bar = if (!isRunning) 0.0f else if (lpCompressing) 3.2f + (1f - lpStrokeNorm) * 0.8f else 1.1f
    val stage2Bar = if (!isRunning) 0.0f else if (hpCompressing) 25.5f + (1f - hpStrokeNorm) * 4.2f else 4.0f
    val gasTempLabel = when {
        !isRunning -> if (isEnglishNarration) "32°C (Standby)" else "32°C (Nghỉ)"
        !waterCoolingOpen -> if (isEnglishNarration) "⚠ >195°C!" else "⚠ >195°C!"
        else -> if (isEnglishNarration) "58°C (OK)" else "58°C (Tốt)"
    }

    // Text-to-Speech narration state
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
    }

    DisposableEffect(Unit) {
        val mainHandler = Handler(Looper.getMainLooper())
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    // Stop active speech if user switches language from top bar or local switch
    LaunchedEffect(isEnglishNarration) {
        if (isSpeaking) {
            tts.stop()
            isSpeaking = false
        }
    }

    fun toggleSpeech() {
        if (isSpeaking) {
            tts.stop()
            isSpeaking = false
        } else if (ttsReady) {
            val locale = if (isEnglishNarration) Locale.US else Locale("vi", "VN")
            tts.language = locale
            val script = if (isEnglishNarration) {
                CompressorCatalog.voiceScriptEn
            } else {
                CompressorCatalog.voiceScriptVi
            }
            tts.speak(script, TextToSpeech.QUEUE_FLUSH, null, "compressor_narration")
            isSpeaking = true
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header & Voice Narration Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnglishNarration) "3D Visuals & Operating Simulation" else "Hình ảnh 3D & Mô phỏng Nguyên lý",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (visualMode == VisualMode.LIVE_SIMULATION) {
                            if (isEnglishNarration) "Two-Stage Reciprocating · Interactive 3D" else "Nén khí piston 2 cấp · Tương tác 3D"
                        } else {
                            if (isEnglishNarration) "Two-Stage Reciprocating · Image View" else "Nén khí piston 2 cấp · Xem ảnh thiết bị"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.clickable {
                            if (isSpeaking) {
                                tts.stop()
                                isSpeaking = false
                            }
                            onToggleNarrationLanguage(!isEnglishNarration)
                        }
                    ) {
                        Text(
                            text = if (isEnglishNarration) "EN" else "VI",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = { toggleSpeech() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSpeaking) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                            .testTag("voice_narration_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                            contentDescription = if (isSpeaking) {
                                if (isEnglishNarration) "Stop narration" else "Dừng thuyết minh"
                            } else {
                                if (isEnglishNarration) "Listen to narration" else "Nghe thuyết minh thiết bị"
                            },
                            tint = if (isSpeaking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Mode Switcher Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VisualMode.entries.forEach { mode ->
                    FilterChip(
                        selected = visualMode == mode,
                        onClick = { visualMode = mode },
                        label = { Text(if (isEnglishNarration) mode.titleEn else mode.titleVi) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("visual_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // Visual Viewport
            when (visualMode) {
                VisualMode.MODEL_3D -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Zoomable3DPhotoViewport(
                            imageRes = R.drawable.img_compressor_3d,
                            contentDescription = if (isEnglishNarration) {
                                "3D model of Yanmar Mitsubishi 11 kW Main Air Compressor"
                            } else {
                                "Mô hình 3D cụm máy nén khí chính Yanmar Mitsubishi 11 kW"
                            },
                            showHotspots = true,
                            activeHotspotIndex = activeHotspotIndex,
                            onSelectHotspot = { activeHotspotIndex = it },
                            isEnglish = isEnglishNarration,
                            isFullscreen = false,
                            onOpenFullscreen = { isFullscreenOpen = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = content.hotspotTitles[activeHotspotIndex],
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = content.hotspotDescriptions[activeHotspotIndex],
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                VisualMode.CUTAWAY_3D -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Zoomable3DPhotoViewport(
                            imageRes = R.drawable.img_compressor_cutaway_3d,
                            contentDescription = if (isEnglishNarration) {
                                "3D cutaway diagram of Yanmar two-stage air compression"
                            } else {
                                "Mặt cắt 3D nguyên lý nén khí 2 cấp Yanmar"
                            },
                            showHotspots = false,
                            activeHotspotIndex = activeHotspotIndex,
                            onSelectHotspot = { activeHotspotIndex = it },
                            isEnglish = isEnglishNarration,
                            isFullscreen = false,
                            onOpenFullscreen = { isFullscreenOpen = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                        Text(
                            text = if (isEnglishNarration) {
                                "3D cutaway diagram illustrating airflow from Stage 1 LP cylinder (left, larger bore, cool blue) → water-cooled Intercooler → Stage 2 HP cylinder (right, smaller bore, high-pressure amber) → Oil-Water Separator → Top Discharge Stop Valve."
                            } else {
                                "Sơ đồ mặt cắt 3D minh họa luồng khí đi từ xi lanh Cấp 1 (trái, đường kính lớn, màu xanh mát) -> qua Sinh hàn trung gian làm mát -> vào xi lanh Cấp 2 (phải, đường kính nhỏ, màu cam áp cao) -> Bầu phân ly dầu-nước -> Van đẩy đỉnh."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                VisualMode.LIVE_SIMULATION -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Interactive3DSimulationViewport(
                            controller = controller3D,
                            crankAngleRad = crankAngleRad,
                            isRunning = isRunning,
                            waterCoolingOpen = waterCoolingOpen,
                            stage1Bar = stage1Bar,
                            stage2Bar = stage2Bar,
                            gasTempLabel = gasTempLabel,
                            isEnglish = isEnglishNarration,
                            isFullscreen = false,
                            onOpenFullscreen = { isFullscreenOpen = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(295.dp)
                        )

                        // Camera Angle Presets + Auto-Orbit + Fullscreen Chip Row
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
                                label = {
                                    Text(if (isEnglishNarration) "Auto-Orbit" else "Tự xoay 3D")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("inline_auto_orbit")
                            )

                            CameraPreset.entries.forEach { preset ->
                                AssistChip(
                                    onClick = { controller3D.animateToPreset(preset) },
                                    label = {
                                        Text(
                                            text = if (isEnglishNarration) preset.titleEn else preset.titleVi,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }

                        if (!waterCoolingOpen && isRunning) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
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
                                        text = if (isEnglishNarration) {
                                            "SOP Warning [QA-073]: Both red cooling water valves are CLOSED! Cylinder and lube oil will overheat rapidly, risking piston seizure."
                                        } else {
                                            "Cảnh báo SOP [QA-073]: Chưa mở 2 van nước làm mát màu đỏ! Xi lanh và dầu bôi trơn sẽ quá nhiệt, nguy cơ bó kẹt piston."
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
                                            if (isEnglishNarration) "Pause" else "Tạm dừng"
                                        } else {
                                            if (isEnglishNarration) "Start Unit" else "Khởi động máy"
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
                                modifier = Modifier.testTag("sim_run_toggle")
                            )

                            AssistChip(
                                onClick = { is60Hz = !is60Hz },
                                label = {
                                    Text(
                                        if (is60Hz) {
                                            if (isEnglishNarration) "60 Hz Grid (1100 RPM)" else "Lưới 60 Hz (1100 RPM)"
                                        } else {
                                            if (isEnglishNarration) "50 Hz Grid (900 RPM)" else "Lưới 50 Hz (900 RPM)"
                                        }
                                    )
                                },
                                modifier = Modifier.testTag("sim_freq_toggle")
                            )

                            AssistChip(
                                onClick = { waterCoolingOpen = !waterCoolingOpen },
                                label = {
                                    Text(
                                        if (waterCoolingOpen) {
                                            if (isEnglishNarration) "Red Water Valves: OPEN" else "Van nước đỏ: ĐANG MỞ"
                                        } else {
                                            if (isEnglishNarration) "Red Water Valves: CLOSED" else "Van nước đỏ: ĐANG ĐÓNG"
                                        }
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = if (waterCoolingOpen) TechBlue else AlertRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (waterCoolingOpen) MaterialTheme.colorScheme.surfaceVariant
                                    else MaterialTheme.colorScheme.errorContainer
                                ),
                                modifier = Modifier.testTag("sim_water_toggle")
                            )

                            AssistChip(
                                onClick = { isFullscreenOpen = true },
                                label = {
                                    Text(if (isEnglishNarration) "Fullscreen 3D" else "Toàn màn hình")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Fullscreen,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.testTag("sim_fullscreen_chip")
                            )
                        }
                    }
                }
            }

            // 4-Step Cycle Breakdown Cards
            Text(
                text = if (isEnglishNarration) {
                    "Two-Stage Compression Cycle (4 Stages)"
                } else {
                    "Chu trình nén khí 2 cấp (4 giai đoạn)"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content.principleStages.forEach { stage ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${stage.stepNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stage.titleVi,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = stage.pressureRange,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = TechBlue,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    text = stage.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TechBlue
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stage.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (isFullscreenOpen) {
        CompressorSimulationFullscreenDialog(
            visualMode = visualMode,
            onSelectMode = { visualMode = it },
            controller = controller3D,
            crankAngleRad = crankAngleRad,
            isRunning = isRunning,
            is60Hz = is60Hz,
            waterCoolingOpen = waterCoolingOpen,
            stage1Bar = stage1Bar,
            stage2Bar = stage2Bar,
            gasTempLabel = gasTempLabel,
            activeHotspotIndex = activeHotspotIndex,
            onSelectHotspot = { activeHotspotIndex = it },
            content = content,
            isEnglish = isEnglishNarration,
            onToggleRun = { isRunning = !isRunning },
            onToggleFrequency = { is60Hz = !is60Hz },
            onToggleWaterCooling = { waterCoolingOpen = !waterCoolingOpen },
            onDismiss = { isFullscreenOpen = false }
        )
    }
}
