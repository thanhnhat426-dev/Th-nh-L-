package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CentrifugalPumpCatalog
import com.example.data.CompressorCatalog
import com.example.data.EquipmentLibraryEntry
import com.example.data.LearningProgress
import com.example.data.QuizAttemptRecord
import com.example.data.QuizCategory
import com.example.data.QuizSetGenerator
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PracticeSubTab {
    QUIZ_BANKS,
    PROGRESS
}

@Composable
fun PracticeQuizScreen(
    progress: LearningProgress,
    onQuizCompleted: (
        equipmentId: String,
        equipmentName: String,
        categoryLabel: String,
        score: Int,
        total: Int,
        questionIds: Set<String>
    ) -> Unit,
    onClearQuizHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedEquipmentId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeSubTab by rememberSaveable { mutableStateOf(PracticeSubTab.QUIZ_BANKS) }
    var launchSessionNonce by rememberSaveable { mutableIntStateOf(0) }

    val selectedEntry = remember(selectedEquipmentId) {
        CompressorCatalog.equipmentLibrary.firstOrNull { it.id == selectedEquipmentId }
    }

    if (selectedEquipmentId == null || selectedEntry == null) {
        Column(modifier = modifier.fillMaxSize()) {
            // Segmented Switch inside Practice Tab: Quiz Banks vs Practice Progress
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PracticeSubTabPill(
                    title = "Bộ đề thiết bị",
                    icon = Icons.Default.Quiz,
                    selected = activeSubTab == PracticeSubTab.QUIZ_BANKS,
                    onClick = { activeSubTab = PracticeSubTab.QUIZ_BANKS },
                    testTag = "practice_tab_quizzes",
                    modifier = Modifier.weight(1f)
                )
                PracticeSubTabPill(
                    title = "Tiến trình (${progress.quizHistory.size})",
                    icon = Icons.Default.Assessment,
                    selected = activeSubTab == PracticeSubTab.PROGRESS,
                    onClick = { activeSubTab = PracticeSubTab.PROGRESS },
                    testTag = "practice_tab_progress",
                    modifier = Modifier.weight(1f)
                )
            }

            when (activeSubTab) {
                PracticeSubTab.QUIZ_BANKS -> {
                    EquipmentQuizSelectorScreen(
                        progress = progress,
                        onSelectEquipment = { equipmentId ->
                            launchSessionNonce += 1
                            selectedEquipmentId = equipmentId
                        },
                        onOpenProgressTab = { activeSubTab = PracticeSubTab.PROGRESS },
                        modifier = Modifier.weight(1f)
                    )
                }
                PracticeSubTab.PROGRESS -> {
                    PracticeProgressSection(
                        progress = progress,
                        onStartNewQuiz = { activeSubTab = PracticeSubTab.QUIZ_BANKS },
                        onClearHistory = onClearQuizHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    } else {
        EquipmentQuizSessionScreen(
            equipment = selectedEntry,
            sessionNonce = launchSessionNonce,
            progress = progress,
            onBackToSelector = { selectedEquipmentId = null },
            onOpenProgress = {
                selectedEquipmentId = null
                activeSubTab = PracticeSubTab.PROGRESS
            },
            onQuizCompleted = onQuizCompleted,
            modifier = modifier
        )
    }
}

@Composable
private fun PracticeSubTabPill(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) VmuNavy else MaterialTheme.colorScheme.surface,
        shadowElevation = if (selected) 3.dp else 1.dp,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EquipmentQuizSelectorScreen(
    progress: LearningProgress,
    onSelectEquipment: (String) -> Unit,
    onOpenProgressTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Shuffle,
                                        contentDescription = null,
                                        tint = VmuNavy
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Chọn bộ câu hỏi theo thiết bị",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Mỗi lần mở sẽ xáo trộn câu hỏi mới & giữ vài câu ôn tập từ lượt trước",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (progress.quizHistory.isNotEmpty()) {
                        val latest = progress.quizHistory.first()
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusGreenContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenProgressTab)
                                .testTag("selector_progress_summary_pill")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = StatusGreen,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = "Đã làm ${progress.quizHistory.size} lần · Gần nhất ${latest.score}/${latest.total}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StatusGreenOnContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Xem tiến trình →",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = VmuNavy,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        items(CompressorCatalog.equipmentLibrary, key = { it.id }) { entry ->
            val bankSize = remember(entry.id) {
                CompressorCatalog.questionsForEquipment(entry.id).size
            }
            val hasQuizBank = entry.isAvailable && bankSize > 0

            val cardModifier = if (hasQuizBank) {
                Modifier
                    .fillMaxWidth()
                    .clickable { onSelectEquipment(entry.id) }
                    .testTag("quiz_bank_${entry.id}")
            } else {
                Modifier
                    .fillMaxWidth()
                    .testTag("quiz_bank_${entry.id}")
            }

            Card(
                modifier = cardModifier,
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (hasQuizBank) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        Color(0xFFFAFBFD)
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (hasQuizBank) 2.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry.id == CentrifugalPumpCatalog.EQUIPMENT_ID) {
                        Image(
                            painter = painterResource(id = R.drawable.img_centrifugal_pump_3d),
                            contentDescription = entry.nameVi,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else if (hasQuizBank) {
                        Image(
                            painter = painterResource(id = R.drawable.img_compressor_cover),
                            contentDescription = entry.nameVi,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                modifier = Modifier.align(Alignment.CenterVertically),
                                shape = RoundedCornerShape(8.dp),
                                color = if (hasQuizBank) {
                                    StatusGreenContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hasQuizBank) Icons.Default.CheckCircle else Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = if (hasQuizBank) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (hasQuizBank) "$bankSize câu · Đề 10" else "Chưa có đề",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hasQuizBank) StatusGreenOnContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Text(
                                text = entry.systemGroup,
                                modifier = Modifier.align(Alignment.CenterVertically),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TechBlue,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = entry.nameVi,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = entry.nameEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (hasQuizBank) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Bắt đầu bộ đề mới ${entry.nameVi}",
                                    tint = VmuNavy,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeProgressSection(
    progress: LearningProgress,
    onStartNewQuiz: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val history = progress.quizHistory
    val timeFormatter = remember { SimpleDateFormat("HH:mm · dd/MM", Locale.getDefault()) }
    val avgPercent = remember(history) {
        if (history.isEmpty()) 0 else history.map { it.percentage }.average().toInt()
    }
    val bestPercent = remember(history) {
        history.maxOfOrNull { it.percentage } ?: 0
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("practice_progress_section"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tiến trình luyện tập",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tổng hợp điểm số qua từng lượt làm bài",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (history.isNotEmpty()) {
                            TextButton(
                                onClick = onClearHistory,
                                modifier = Modifier.testTag("clear_quiz_history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Xóa lịch sử",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgressStatTile(
                            label = "Số lần làm",
                            value = "${history.size}",
                            accentColor = VmuNavy,
                            modifier = Modifier.weight(1f)
                        )
                        ProgressStatTile(
                            label = "Cao nhất",
                            value = if (history.isEmpty()) "--" else "$bestPercent%",
                            accentColor = StatusGreen,
                            modifier = Modifier.weight(1f)
                        )
                        ProgressStatTile(
                            label = "Trung bình",
                            value = if (history.isEmpty()) "--" else "$avgPercent%",
                            accentColor = TechBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (avgPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = StatusGreen,
                        trackColor = Color(0xFFE2E8F0),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        if (history.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = TechBlue,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Chưa có lượt làm bài nào được lưu",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hãy chọn một thiết bị ở mục Bộ đề thiết bị và hoàn thành bài luyện tập để lưu điểm số tại đây.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onStartNewQuiz) {
                            Text("Làm bộ đề đầu tiên")
                        }
                    }
                }
            }
        } else {
            items(history, key = { "${it.attemptNumber}_${it.timestampMs}" }) { record ->
                QuizAttemptCard(
                    record = record,
                    formattedTime = timeFormatter.format(Date(record.timestampMs))
                )
            }
        }
    }
}

@Composable
private fun ProgressStatTile(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuizAttemptCard(
    record: QuizAttemptRecord,
    formattedTime: String
) {
    val pct = record.percentage
    val badgeBg = when {
        pct >= 80 -> StatusGreenContainer
        pct >= 50 -> TechBlueContainer
        else -> SafetyAmberContainer
    }
    val badgeFg = when {
        pct >= 80 -> StatusGreenOnContainer
        pct >= 50 -> TechBlueOnContainer
        else -> SafetyAmberOnContainer
    }
    val barColor = when {
        pct >= 80 -> StatusGreen
        pct >= 50 -> TechBlue
        else -> SafetyAmber
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_attempt_${record.attemptNumber}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Lần #${record.attemptNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = VmuNavy,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = "${record.score}/${record.total} ($pct%)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = record.equipmentName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Chủ đề: ${record.categoryLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = TechBlue,
                fontWeight = FontWeight.Medium
            )

            LinearProgressIndicator(
                progress = { (pct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = barColor,
                trackColor = Color(0xFFE2E8F0),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun EquipmentQuizSessionScreen(
    equipment: EquipmentLibraryEntry,
    sessionNonce: Int,
    progress: LearningProgress,
    onBackToSelector: () -> Unit,
    onOpenProgress: () -> Unit,
    onQuizCompleted: (
        equipmentId: String,
        equipmentName: String,
        categoryLabel: String,
        score: Int,
        total: Int,
        questionIds: Set<String>
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToSelector() }

    val allEquipmentQuestions = remember(equipment.id) {
        CompressorCatalog.questionsForEquipment(equipment.id)
    }
    var selectedCategory by remember(equipment.id) { mutableStateOf(QuizCategory.ALL) }
    var retryNonce by remember(equipment.id, sessionNonce) { mutableIntStateOf(0) }

    // Capture previous question IDs only at generation boundary so mid-quiz completion never reshuffles active cards
    var previousSetIds by remember(equipment.id, sessionNonce) {
        mutableStateOf(progress.lastQuizIdsFor(equipment.id))
    }

    val questions = remember(allEquipmentQuestions, selectedCategory, sessionNonce, retryNonce) {
        val pool = if (selectedCategory == QuizCategory.ALL) {
            allEquipmentQuestions
        } else {
            allEquipmentQuestions.filter { it.category == selectedCategory }
        }
        val targetSize = if (selectedCategory == QuizCategory.ALL) 12 else minOf(8, pool.size)
        QuizSetGenerator.generateFreshQuizSet(
            pool = pool,
            previousQuestionIds = previousSetIds,
            targetCount = targetSize
        )
    }

    var currentIndex by remember(equipment.id, selectedCategory, sessionNonce, retryNonce) {
        mutableIntStateOf(0)
    }
    val selectedAnswers = remember(equipment.id, selectedCategory, sessionNonce, retryNonce) {
        mutableStateMapOf<String, Int>()
    }
    var showSummary by remember(equipment.id, selectedCategory, sessionNonce, retryNonce) {
        mutableStateOf(false)
    }

    val safeIndex = currentIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    val currentQuestion = questions.getOrNull(safeIndex)

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToSelector,
                    modifier = Modifier.testTag("quiz_back_to_equipment_list")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Chọn thiết bị khác"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Luyện tập: ${equipment.nameVi}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bộ đề mới (${questions.size} câu xáo trộn · Ngân hàng ${allEquipmentQuestions.size} câu)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TechBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Chủ đề câu hỏi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Đã lưu: ${progress.quizHistory.size} lần",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusGreen,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuizCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = {
                                        previousSetIds = questions.map { it.id }.toSet()
                                        selectedCategory = category
                                    },
                                    label = { Text(category.labelFor(equipment.id)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("quiz_cat_${category.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            if (showSummary && questions.isNotEmpty()) {
                val score = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = StatusGreen,
                                modifier = Modifier.size(52.dp)
                            )
                            Text(
                                text = "Hoàn thành bài luyện tập!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$score / ${questions.size} câu đúng",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = VmuNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StatusGreenContainer
                            ) {
                                Text(
                                    text = "✓ Đã lưu điểm vào mục Tiến trình luyện tập",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StatusGreenOnContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Text(
                                text = if (score >= (questions.size * 0.8f)) {
                                    "Xuất sắc! Bạn đã nắm vững cấu tạo, thông số và quy trình vận hành an toàn của thiết bị này."
                                } else {
                                    "Hãy thử làm bộ đề mới hoặc xem lại Tiến trình để củng cố thêm kiến thức nhé."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenProgress,
                                    modifier = Modifier.testTag("quiz_view_progress_button")
                                ) {
                                    Text(
                                        text = "Xem tiến trình",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Button(
                                    onClick = {
                                        previousSetIds = questions.map { it.id }.toSet()
                                        retryNonce += 1
                                    },
                                    modifier = Modifier.testTag("quiz_retry_button")
                                ) {
                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Làm bộ đề mới",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (currentQuestion != null) {
                val chosenIndex = selectedAnswers[currentQuestion.id]
                val hasAnswered = chosenIndex != null
                val isCorrect = chosenIndex == currentQuestion.correctIndex

                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Câu ${safeIndex + 1} / ${questions.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VmuNavy,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = TechBlueContainer
                                ) {
                                    Text(
                                        text = "${currentQuestion.category.labelFor(equipment.id)} · ${currentQuestion.qaRef}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TechBlueOnContainer,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { (safeIndex + 1).toFloat() / questions.size.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = VmuNavy,
                                trackColor = Color(0xFFE2E8F0)
                            )

                            Text(
                                text = currentQuestion.question,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            currentQuestion.options.forEachIndexed { idx, optionText ->
                                val isSelected = chosenIndex == idx
                                val isRightOption = idx == currentQuestion.correctIndex

                                val containerColor = when {
                                    !hasAnswered -> Color(0xFFF8FAFC)
                                    isRightOption -> StatusGreenContainer
                                    isSelected && !isRightOption -> MaterialTheme.colorScheme.errorContainer
                                    else -> Color(0xFFF8FAFC)
                                }
                                val borderColor = when {
                                    !hasAnswered -> Color(0xFFE2E8F0)
                                    isRightOption -> StatusGreen
                                    isSelected && !isRightOption -> MaterialTheme.colorScheme.error
                                    else -> Color(0xFFE2E8F0)
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = containerColor,
                                    border = BorderStroke(1.2.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !hasAnswered) {
                                            selectedAnswers[currentQuestion.id] = idx
                                        }
                                        .testTag("quiz_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "${'A' + idx}.",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = VmuNavy
                                        )
                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (hasAnswered && isRightOption) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Đáp án đúng",
                                                tint = StatusGreen
                                            )
                                        } else if (hasAnswered && isSelected && !isRightOption) {
                                            Icon(
                                                imageVector = Icons.Default.Cancel,
                                                contentDescription = "Đáp án sai",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }

                            if (hasAnswered) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCorrect) {
                                        StatusGreenContainer.copy(alpha = 0.7f)
                                    } else {
                                        TechBlueContainer.copy(alpha = 0.7f)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isCorrect) "Chính xác!" else "Giải thích chuyên môn:",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = currentQuestion.explanation,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { if (safeIndex > 0) currentIndex = safeIndex - 1 },
                                    enabled = safeIndex > 0,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Câu trước",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (safeIndex < questions.lastIndex) {
                                            currentIndex = safeIndex + 1
                                        } else {
                                            val finalScore = questions.count { q ->
                                                selectedAnswers[q.id] == q.correctIndex
                                            }
                                            onQuizCompleted(
                                                equipment.id,
                                                equipment.nameVi,
                                                selectedCategory.labelFor(equipment.id),
                                                finalScore,
                                                questions.size,
                                                questions.map { it.id }.toSet()
                                            )
                                            showSummary = true
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quiz_next_button")
                                ) {
                                    Text(
                                        text = if (safeIndex < questions.lastIndex) "Câu tiếp theo"
                                        else "Hoàn thành",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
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
