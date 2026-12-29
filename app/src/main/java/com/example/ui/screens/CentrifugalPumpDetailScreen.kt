package com.example.ui.screens

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CentrifugalPumpCatalog
import com.example.data.LearningProgress
import com.example.data.ReliabilitySpecRow
import com.example.ui.components.CentrifugalPump3DSection
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.AlertRedOnContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SafetyAmber
import com.example.ui.theme.SafetyAmberContainer
import com.example.ui.theme.SafetyAmberOnContainer
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenContainer
import com.example.ui.theme.StatusGreenOnContainer
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechBlueContainer
import com.example.ui.theme.TechBlueOnContainer
import com.example.ui.theme.VmuNavy
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CentrifugalPumpDetailScreen(
    progress: LearningProgress,
    initialCutaway: Boolean = false,
    onUnitVariantChanged: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onShowQrBadge: () -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleNarrationLanguage: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val isEnglish = progress.narrationEnglish
    val content = remember(isEnglish) {
        CentrifugalPumpCatalog.localizedContent(isEnglish)
    }
    val completedPumpTasks = remember(progress.completedTaskIds) {
        progress.completedTasksFor(CentrifugalPumpCatalog.EQUIPMENT_ID)
    }

    var isCutaway by remember(initialCutaway) { mutableStateOf(initialCutaway) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    // Collapsible Accordion States
    var generalInfoOpen by remember { mutableStateOf(true) }
    var structureOpen by remember { mutableStateOf(false) }
    var principleOpen by remember { mutableStateOf(false) }
    var cavitationOpen by remember { mutableStateOf(false) }
    var operationOpen by remember { mutableStateOf(false) }
    var alignmentOpen by remember { mutableStateOf(false) }
    var maintenanceOpen by remember { mutableStateOf(false) }
    var diagnosticsOpen by remember { mutableStateOf(false) }
    var glossaryOpen by remember { mutableStateOf(false) }
    var tasksOpen by remember { mutableStateOf(true) }

    // Internal Sub-tabs for crisp scannability
    var structureTab by remember { mutableIntStateOf(0) } // 0=10 cụm, 1=Hút-Đẩy, 2=Cánh, 3=Tết-Phớt
    var principleTab by remember { mutableIntStateOf(0) } // 0=Công thức, 1=Điều chỉnh Q, 2=Đặc tính
    var cavitationTab by remember { mutableIntStateOf(0) } // 0=Dấu hiệu, 1=Nguyên nhân, 2=Mồi bơm
    var alignmentTab by remember { mutableIntStateOf(0) } // 0=Phương pháp, 1=12 bước, 2=Khe hở
    var maintenanceTab by remember { mutableIntStateOf(0) } // 0=Định kỳ, 1=Thay tết, 2=Tháo bơm
    var diagnosticsTab by remember { mutableIntStateOf(0) } // 0=10 Sự cố, 1=An toàn, 2=Quy định
    var glossaryTab by remember { mutableIntStateOf(0) } // 0=VN-EN, 1=Cần xác nhận

    // Voice Narration (TTS) with main-thread callback safety
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsError by remember { mutableStateOf<String?>(null) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    instance?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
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
                } else {
                    ttsReady = false
                }
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun selectUnit(cutaway: Boolean) {
        if (isCutaway != cutaway) {
            isCutaway = cutaway
            onUnitVariantChanged(cutaway)
            if (isSpeaking) {
                tts.stop()
                isSpeaking = false
            }
        }
    }

    fun toggleNarration() {
        if (isSpeaking) {
            tts.stop()
            isSpeaking = false
            return
        }
        if (!ttsReady) {
            ttsError = if (isEnglish) "Speech engine unavailable on this device." else "Thiết bị chưa sẵn sàng giọng đọc."
            return
        }
        val locale = if (isEnglish) Locale.US else Locale.forLanguageTag("vi-VN")
        val langResult = tts.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            ttsError = if (isEnglish) "English voice pack not installed." else "Chưa cài gói giọng đọc Tiếng Việt."
            return
        }
        ttsError = null
        val script = if (isCutaway) content.voiceScriptCutaway else content.voiceScript5040
        tts.speak(script, TextToSpeech.QUEUE_FLUSH, null, "ebara_pump_narration")
    }

    fun jumpTo(index: Int, onBefore: (() -> Unit)? = null) {
        onBefore?.invoke()
        coroutineScope.launch { listState.animateScrollToItem(index) }
    }

    val quickChips = listOf(
        Triple(0, if (isEnglish) "Overview" else "Tổng quan", null),
        Triple(1, "3D", null),
        Triple(2, if (isEnglish) "Specs" else "Thông tin chung") { generalInfoOpen = true },
        Triple(3, if (isEnglish) "Structure" else "Cấu tạo") { structureOpen = true },
        Triple(4, if (isEnglish) "Principle" else "Nguyên lý & CT") { principleOpen = true },
        Triple(5, if (isEnglish) "Cavitation" else "Xâm thực & Mồi") { cavitationOpen = true },
        Triple(6, if (isEnglish) "Operation" else "Vận hành") { operationOpen = true },
        Triple(7, if (isEnglish) "Alignment" else "Căn chỉnh & Khe hở") { alignmentOpen = true },
        Triple(8, if (isEnglish) "Maint." else "Bảo dưỡng & Tết") { maintenanceOpen = true },
        Triple(9, if (isEnglish) "Faults" else "Sự cố & An toàn") { diagnosticsOpen = true },
        Triple(10, if (isEnglish) "Glossary" else "Thuật ngữ & XN") { glossaryOpen = true },
        Triple(11, if (isEnglish) "Tasks" else "Thực hành") { tasksOpen = true }
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Sticky Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("pump_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isEnglish) "Back" else "Quay lại"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isCutaway) {
                                if (isEnglish) "EBARA Cutaway F102" else "Mô hình cắt bổ EBARA F102"
                            } else {
                                content.titleMain
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isCutaway) CentrifugalPumpCatalog.EQUIPMENT_QR_CUTAWAY
                            else CentrifugalPumpCatalog.EQUIPMENT_QR_CODE,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = TechBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    PumpLanguagePill(
                        isEnglish = isEnglish,
                        onToggle = {
                            if (isSpeaking) {
                                tts.stop()
                                isSpeaking = false
                            }
                            onToggleNarrationLanguage(!isEnglish)
                        }
                    )
                    IconButton(
                        onClick = onShowQrBadge,
                        modifier = Modifier.testTag("pump_qr_badge_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = if (isEnglish) "Show QR badge" else "Hiện mã QR",
                            tint = VmuNavy
                        )
                    }
                }

                // Always-Visible Quick Jump Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickChips.forEach { (idx, label, action) ->
                        AssistChip(
                            onClick = { jumpTo(idx, action) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (idx == 1) TechBlueContainer else MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = if (idx == 1) TechBlueOnContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = null,
                            modifier = Modifier.testTag("pump_jump_$idx")
                        )
                    }
                }
            }
        }

        // Single Continuous Scrollable Body
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Item 0: Hero Card + 2-Unit Switcher + TTS + Reliability Legend
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isCutaway) AlertRedContainer else StatusGreenContainer
                            ) {
                                Text(
                                    text = if (isCutaway) {
                                        if (isEnglish) "CUTAWAY · F102" else "CẮT BỔ · F102"
                                    } else {
                                        if (isEnglish) "FULL · 5040FSJ" else "NGUYÊN CHIẾC · 5040FSJ"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCutaway) AlertRedOnContainer else StatusGreenOnContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "EBARA Japan",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = VmuNavy
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "$completedPumpTasks/${content.observationTasks.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = StatusGreen
                            )
                        }

                        // Explicit 2-Unit Switcher
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !isCutaway,
                                onClick = { selectUnit(false) },
                                label = {
                                    Text(
                                        text = if (isEnglish) "5040FSJ Full" else "5040FSJ nguyên chiếc",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VmuNavy,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pump_unit_5040_chip")
                            )
                            FilterChip(
                                selected = isCutaway,
                                onClick = { selectUnit(true) },
                                label = {
                                    Text(
                                        text = if (isEnglish) "Cutaway F102" else "Cắt bổ F102",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AlertRed,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pump_unit_cutaway_chip")
                            )
                        }

                        Text(
                            text = content.summaryOverview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Separation Warning Box
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SafetyAmberContainer,
                            border = BorderStroke(1.dp, SafetyAmber.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = SafetyAmberOnContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = content.separationNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SafetyAmberOnContainer
                                )
                            }
                        }

                        // Confidence Legend
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ConfidencePill("Thấy trên ảnh")
                            ConfidencePill("Suy ra")
                            ConfidencePill("Lý thuyết")
                            ConfidencePill("Chưa có")
                        }

                        // TTS + QR Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { toggleNarration() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pump_tts_button")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isSpeaking -> if (isEnglish) "Stop" else "Dừng đọc"
                                        isCutaway -> if (isEnglish) "Voice F102" else "Nghe thuyết minh F102"
                                        else -> if (isEnglish) "Voice 5040FSJ" else "Nghe thuyết minh 5040"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onShowQrBadge,
                                modifier = Modifier.testTag("pump_hero_qr_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = if (isEnglish) "QR Code" else "Mã QR",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("QR", maxLines = 1)
                            }
                        }

                        ttsError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelSmall,
                                color = AlertRed
                            )
                        }

                        Text(
                            text = content.disclaimerNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Item 1: Interactive 3D Section (synced with 5040FSJ / Cutaway F102)
            item {
                CentrifugalPump3DSection(
                    isEnglish = isEnglish,
                    isCutaway = isCutaway,
                    onToggleCutaway = { selectUnit(it) }
                )
            }

            // Item 2: General Info (Two separate tables + ID tips + Marine systems)
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "1. General Info & Marine Systems" else "1. Thông tin chung & Ứng dụng trên tàu",
                    subtitle = if (isCutaway) "Cắt bổ F102 · NO 25337 · 16 m · 1450 rpm" else "5040FSJ · 1 cấp hút đầu trục · Nhãn mờ",
                    icon = Icons.Default.Info,
                    expanded = generalInfoOpen,
                    onToggle = { generalInfoOpen = !generalInfoOpen },
                    testTag = "pump_section_general"
                ) {
                    val activeSpecs = if (isCutaway) content.unitCutawaySpecs else content.unit5040Specs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !isCutaway,
                            onClick = { selectUnit(false) },
                            label = { Text("5040FSJ (${content.unit5040Specs.size})", maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = isCutaway,
                            onClick = { selectUnit(true) },
                            label = { Text("F102 (${content.unitCutawaySpecs.size})", maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    activeSpecs.forEach { row ->
                        ReliabilitySpecItem(row)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = if (isEnglish) "Quick Identification Tips" else "Cách nhận dạng nhanh khi đứng trước máy",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = VmuNavy
                    )
                    content.identificationTips.forEach { tip ->
                        BulletLine(tip)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = if (isEnglish) "Shipboard Applications" else "Hệ thống trên tàu thủy",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = VmuNavy
                    )
                    content.marineSystems.forEach { sys ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = sys.system,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = VmuNavy
                                )
                                Text(text = sys.examples, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = sys.note,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TechBlueContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = content.nonSelfPrimingNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = TechBlueOnContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Item 3: Structure (4 tabs: 10 cụm / Hút-Đẩy / Kiểu cánh / Tết-Phớt)
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "2. Structure & Components" else "2. Cấu tạo & Cụm chi tiết",
                    subtitle = "10 cụm · Hút 50 / Đẩy 40 · Cánh kín · Tết chèn",
                    icon = Icons.Default.Category,
                    expanded = structureOpen,
                    onToggle = { structureOpen = !structureOpen },
                    testTag = "pump_section_structure"
                ) {
                    SubTabStrip(
                        labels = if (isEnglish) listOf("10 Parts", "Suction/Disch.", "Impellers", "Seals")
                        else listOf("10 Cụm", "Hút – Đẩy", "Cánh", "Tết – Phớt"),
                        selectedIndex = structureTab,
                        onSelect = { structureTab = it }
                    )
                    when (structureTab) {
                        0 -> {
                            content.componentParts.forEach { part ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = part.nameVi,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = VmuNavy
                                        )
                                        Text(
                                            text = part.nameEn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = TechBlue
                                        )
                                        Text(text = part.functionDesc, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Kiểm tra: ${part.inspectionNote}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            content.nozzleComparison.forEach { row ->
                                ComparisonCard(
                                    title = row.criterion,
                                    leftLabel = "Cửa hút (Suction)",
                                    leftValue = row.suction,
                                    rightLabel = "Cửa đẩy (Discharge)",
                                    rightValue = row.discharge
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = TechBlueContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = content.rotationNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TechBlueOnContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        2 -> {
                            content.impellerTypes.forEach { imp ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = imp.typeName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = VmuNavy
                                        )
                                        Text(text = imp.feature, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Ứng dụng: ${imp.application}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TechBlue
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            content.sealComparisonRows.forEach { row ->
                                ComparisonCard(
                                    title = row.criterion,
                                    leftLabel = "Tết chèn (Packing)",
                                    leftValue = row.glandPacking,
                                    rightLabel = "Phớt cơ khí (Mech.)",
                                    rightValue = row.mechanicalSeal
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SafetyAmberContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = content.lanternRingNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SafetyAmberOnContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Item 4: Principle & Formulas
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "3. Working Principle & Formulas" else "3. Nguyên lý, Công thức & Điều chỉnh",
                    subtitle = "Euler · P = ρgQH/(1000η) · Affinity · NPSHa",
                    icon = Icons.Default.Calculate,
                    expanded = principleOpen,
                    onToggle = { principleOpen = !principleOpen },
                    testTag = "pump_section_principle"
                ) {
                    content.principleStages.forEach { stage ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${stage.stepNumber}. ${stage.titleVi}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = VmuNavy,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = stage.pressureRange,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TechBlue
                                    )
                                }
                                Text(text = stage.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    SubTabStrip(
                        labels = if (isEnglish) listOf("Formulas", "Flow Control", "Curves")
                        else listOf("Công thức (1)–(8)", "Điều chỉnh Q", "Đặc tính & Ghép"),
                        selectedIndex = principleTab,
                        onSelect = { principleTab = it }
                    )

                    when (principleTab) {
                        0 -> {
                            content.formulaRows.forEach { f ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = TechBlueContainer.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, TechBlue.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "CT ${f.code} · ${f.title}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = VmuNavy
                                        )
                                        Text(
                                            text = f.expression,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = TechBlueOnContainer
                                        )
                                        Text(
                                            text = f.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            content.flowControlRows.forEach { fc ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = fc.method,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = VmuNavy
                                        )
                                        Text(text = fc.principle, style = MaterialTheme.typography.bodySmall, color = TechBlue)
                                        Text(text = fc.note, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StatusGreenContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = content.affinityExample,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusGreenOnContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        else -> {
                            content.characteristicBullets.forEach { BulletLine(it) }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = if (isEnglish) "Parallel & Series Coupling" else "Ghép bơm song song & nối tiếp",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = VmuNavy
                            )
                            Text(text = content.couplingModesNote, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Item 5: Cavitation & Priming
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "4. Cavitation & Priming" else "4. Xâm thực (Cavitation) & Mồi bơm",
                    subtitle = "NPSHa > NPSHr · Van xả khí đồng đỉnh vỏ",
                    icon = Icons.Default.WaterDrop,
                    expanded = cavitationOpen,
                    onToggle = { cavitationOpen = !cavitationOpen },
                    testTag = "pump_section_cavitation"
                ) {
                    SubTabStrip(
                        labels = if (isEnglish) listOf("Signs", "Causes", "Priming")
                        else listOf("Dấu hiệu", "Nguyên nhân", "Mồi bơm"),
                        selectedIndex = cavitationTab,
                        onSelect = { cavitationTab = it }
                    )
                    when (cavitationTab) {
                        0 -> {
                            content.cavitationSigns.forEach { BulletLine(it, AlertRed) }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SafetyAmberContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = content.cavitationDistinction,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SafetyAmberOnContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        1 -> {
                            content.cavitationCauses.forEach { c ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = c.cause,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = AlertRed
                                        )
                                        Text(text = "Phòng tránh: ${c.prevention}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        else -> {
                            content.primingMethods.forEach { BulletLine(it, TechBlue) }
                        }
                    }
                }
            }

            // Item 6: Operation SOP
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "5. Operation SOP" else "5. Quy trình vận hành (SOP)",
                    subtitle = "Chuẩn bị (8) · Khởi động (4) · Dừng bơm (4)",
                    icon = Icons.Default.PlayArrow,
                    expanded = operationOpen,
                    onToggle = { operationOpen = !operationOpen },
                    testTag = "pump_section_operation"
                ) {
                    Text(
                        text = if (isEnglish) "Pre-start Checks" else "Trước khi khởi động",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = VmuNavy
                    )
                    content.preStartSteps.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = if (isEnglish) "Start & Running Monitoring" else "Khởi động & theo dõi trong ca",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusGreen
                    )
                    content.startRunSteps.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = if (isEnglish) "Stopping Procedure" else "Dừng bơm",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AlertRed
                    )
                    content.stopSteps.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }

            // Item 7: Alignment & Clearances
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "6. Shaft Alignment & Clearances" else "6. Căn chỉnh đồng tâm & Kiểm tra khe hở",
                    subtitle = "2×RPM · Soft foot · Đồng hồ so (12+6 ≈ 3+9)",
                    icon = Icons.Default.Straighten,
                    expanded = alignmentOpen,
                    onToggle = { alignmentOpen = !alignmentOpen },
                    testTag = "pump_section_alignment"
                ) {
                    SubTabStrip(
                        labels = if (isEnglish) listOf("Methods", "12 Steps", "Clearances")
                        else listOf("Phương pháp", "12 bước so", "Khe hở (7)"),
                        selectedIndex = alignmentTab,
                        onSelect = { alignmentTab = it }
                    )
                    when (alignmentTab) {
                        0 -> {
                            content.alignmentReasons.forEach { BulletLine(it, SafetyAmber) }
                            Spacer(modifier = Modifier.size(4.dp))
                            content.alignmentMethods.forEach { m ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = m.method,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = VmuNavy,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = m.accuracy,
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = TechBlue
                                            )
                                        }
                                        Text(text = m.tool, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Dùng khi: ${m.whenUsed}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            content.dialIndicatorSteps.forEach { step ->
                                Text(text = step, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        else -> {
                            content.clearanceChecks.forEach { ch ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = ch.item,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = VmuNavy,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = ch.tool,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TechBlue
                                            )
                                        }
                                        Text(text = ch.howToMeasure, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Đối chiếu: ${ch.reference}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item 8: Maintenance, Repacking & Disassembly
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "7. Maintenance & Repacking" else "7. Bảo dưỡng, Thay tết & Tháo bơm",
                    subtitle = "Định kỳ (8) · Thay tết (8) · Tháo bơm (8)",
                    icon = Icons.Default.Build,
                    expanded = maintenanceOpen,
                    onToggle = { maintenanceOpen = !maintenanceOpen },
                    testTag = "pump_section_maintenance"
                ) {
                    SubTabStrip(
                        labels = if (isEnglish) listOf("Schedule", "Repacking", "Disassembly")
                        else listOf("Định kỳ", "Thay tết", "Tháo bơm"),
                        selectedIndex = maintenanceTab,
                        onSelect = { maintenanceTab = it }
                    )
                    when (maintenanceTab) {
                        0 -> {
                            content.maintenanceRows.forEach { m ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = m.task,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1.2f)
                                        )
                                        Text(
                                            text = m.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TechBlue,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        1 -> content.repackingSteps.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                        else -> content.disassemblySteps.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }

            // Item 9: Diagnostics, Safety & Regulations
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "8. Faults, Safety & Regulations" else "8. Hư hỏng (10), An toàn & Quy định",
                    subtitle = "LOTO · SOLAS II-1/II-2 · ISM Code",
                    icon = Icons.Default.ReportProblem,
                    expanded = diagnosticsOpen,
                    onToggle = { diagnosticsOpen = !diagnosticsOpen },
                    testTag = "pump_section_diagnostics"
                ) {
                    SubTabStrip(
                        labels = if (isEnglish) listOf("10 Faults", "Safety", "Rules")
                        else listOf("10 Sự cố", "An toàn", "Quy định"),
                        selectedIndex = diagnosticsTab,
                        onSelect = { diagnosticsTab = it }
                    )
                    when (diagnosticsTab) {
                        0 -> {
                            content.diagnosticCases.forEach { d ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AlertRedContainer.copy(alpha = 0.4f),
                                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = d.symptom,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = AlertRedOnContainer
                                        )
                                        Text(text = "Nguyên nhân: ${d.cause}", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Xử lý: ${d.action}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StatusGreenOnContainer,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        1 -> content.safetyRules.forEach { BulletLine(it, AlertRed) }
                        else -> {
                            content.regulations.forEach { r ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = r.topic,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = VmuNavy,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = r.document,
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = TechBlue
                                            )
                                        }
                                        Text(text = r.requirement, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item 10: Glossary & Verify on Machine
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "9. Glossary & Field Verification" else "9. Thuật ngữ VN–EN & Cần xác nhận",
                    subtitle = "${content.glossaryRows.size} thuật ngữ · ${content.verifyOnMachine.size} mục xác nhận",
                    icon = Icons.Default.MenuBook,
                    expanded = glossaryOpen,
                    onToggle = { glossaryOpen = !glossaryOpen },
                    testTag = "pump_section_glossary"
                ) {
                    SubTabStrip(
                        labels = if (isEnglish) listOf("VN–EN (${content.glossaryRows.size})", "Verify (${content.verifyOnMachine.size})")
                        else listOf("VN–EN (${content.glossaryRows.size})", "Cần xác nhận (${content.verifyOnMachine.size})"),
                        selectedIndex = glossaryTab,
                        onSelect = { glossaryTab = it }
                    )
                    if (glossaryTab == 0) {
                        content.glossaryRows.forEachIndexed { idx, g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = g.termVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = g.termEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TechBlue,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (idx < content.glossaryRows.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    } else {
                        content.verifyOnMachine.forEach { v ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SafetyAmberContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = v.item,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SafetyAmberOnContainer
                                    )
                                    Text(text = v.howToVerify, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            // Item 11: 12 Practical Observation Tasks (9 on 5040FSJ + 3 on Cutaway)
            item {
                PumpAccordionCard(
                    title = if (isEnglish) "10. Lab Practice Tasks ($completedPumpTasks/${content.observationTasks.size})"
                    else "10. Nhiệm vụ thực hành tại mô hình ($completedPumpTasks/${content.observationTasks.size})",
                    subtitle = "9 nhiệm vụ 5040FSJ · 3 nhiệm vụ Cắt bổ F102",
                    icon = Icons.Default.FactCheck,
                    expanded = tasksOpen,
                    onToggle = { tasksOpen = !tasksOpen },
                    testTag = "pump_section_tasks"
                ) {
                    content.observationTasks.forEach { task ->
                        val checked = task.id in progress.completedTaskIds
                        val isCutTask = task.title.contains("[Cắt bổ]")
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                checked -> StatusGreenContainer.copy(alpha = 0.55f)
                                isCutTask -> AlertRedContainer.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    checked -> StatusGreen.copy(alpha = 0.45f)
                                    isCutTask -> AlertRed.copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleTask(task.id) }
                                .testTag("pump_task_${task.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (checked) "Đã hoàn thành" else "Chưa hoàn thành",
                                    tint = if (checked) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (checked) StatusGreenOnContainer else VmuNavy
                                    )
                                    Text(
                                        text = task.instruction,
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
    }
}

@Composable
private fun PumpAccordionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag(testTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = VmuNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Thu gọn" else "Mở rộng",
                    tint = VmuNavy
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
private fun ReliabilitySpecItem(row: ReliabilitySpecRow) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = row.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = VmuNavy,
                    modifier = Modifier.weight(1f)
                )
                ConfidencePill(row.confidence)
                if (row.photoRef.isNotBlank()) {
                    Text(
                        text = "Ảnh ${row.photoRef}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(text = row.value, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ConfidencePill(level: String) {
    val (bg, fg) = when (level) {
        "Thấy trên ảnh" -> StatusGreenContainer to StatusGreenOnContainer
        "Suy ra" -> SafetyAmberContainer to SafetyAmberOnContainer
        "Chưa có" -> AlertRedContainer to AlertRedOnContainer
        else -> TechBlueContainer to TechBlueOnContainer
    }
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = level,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SubTabStrip(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { idx, label ->
            FilterChip(
                selected = selectedIndex == idx,
                onClick = { onSelect(idx) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VmuNavy,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun ComparisonCard(
    title: String,
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = VmuNavy
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = leftLabel, style = MaterialTheme.typography.labelSmall, color = TechBlue, fontWeight = FontWeight.SemiBold)
                    Text(text = leftValue, style = MaterialTheme.typography.bodySmall)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = rightLabel, style = MaterialTheme.typography.labelSmall, color = StatusGreen, fontWeight = FontWeight.SemiBold)
                    Text(text = rightValue, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun BulletLine(text: String, bulletColor: Color = VmuNavy) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = bulletColor
        )
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PumpLanguagePill(
    isEnglish: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isEnglish) TechBlueContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isEnglish) TechBlue else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .testTag("pump_language_toggle")
    ) {
        Text(
            text = if (isEnglish) "EN" else "VI",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (isEnglish) TechBlueOnContainer else VmuNavy,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
