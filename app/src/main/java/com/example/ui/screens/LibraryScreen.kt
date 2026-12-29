package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CentrifugalPumpCatalog
import com.example.data.CompressorCatalog
import com.example.data.EquipmentLibraryEntry
import com.example.data.LearningProgress
import com.example.data.LookupHistoryItem
import com.example.ui.theme.JetBrainsMonoFontFamily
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

private val SYSTEM_CATEGORY_TABS = listOf(
    "Tất cả",
    "Hệ thống khí nén",
    "Bơm & Đường ống",
    "Máy chính",
    "Hệ thống nhiên liệu"
)

private fun systemCategoryForEquipment(equipmentId: String): String = when (equipmentId) {
    CompressorCatalog.EQUIPMENT_ID -> "Hệ thống khí nén"
    CentrifugalPumpCatalog.EQUIPMENT_ID -> "Bơm & Đường ống"
    "main_diesel_engine" -> "Máy chính"
    "fuel_oil_purifier" -> "Hệ thống nhiên liệu"
    else -> "Hệ thống khác"
}

private fun equipmentMatchesCategory(entry: EquipmentLibraryEntry, categoryTab: String): Boolean {
    return when (categoryTab) {
        "Tất cả" -> true
        "Hệ thống khí nén" -> entry.systemGroup.contains("khí nén", ignoreCase = true)
        "Bơm & Đường ống" -> entry.systemGroup.contains("Bơm", ignoreCase = true)
        "Máy chính" -> entry.systemGroup.contains("Động lực chính", ignoreCase = true)
        "Hệ thống nhiên liệu" -> entry.systemGroup.contains("nhiên liệu", ignoreCase = true)
        else -> true
    }
}

@Composable
fun LookupHistoryScreen(
    progress: LearningProgress,
    searchQuery: String = "",
    onOpenEquipment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm · dd/MM", Locale.getDefault()) }
    var selectedCategory by rememberSaveable { mutableStateOf("Tất cả") }

    val filteredHistory = remember(progress.lookupHistory, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        progress.lookupHistory.filter { item ->
            val categoryOk = selectedCategory == "Tất cả" ||
                systemCategoryForEquipment(item.equipmentId) == selectedCategory
            val queryOk = q.isEmpty() ||
                item.titleVi.lowercase().contains(q) ||
                item.subtitleEn.lowercase().contains(q) ||
                item.specsSummary.lowercase().contains(q) ||
                item.equipmentId.lowercase().contains(q)
            categoryOk && queryOk
        }
    }

    val totalTasks = remember {
        (CompressorCatalog.observationTasks.size +
            CentrifugalPumpCatalog.localizedContent(false).observationTasks.size).coerceAtLeast(1)
    }
    val completedTasks = progress.completedTaskIds.size
    val totalAvailableMachines = CompressorCatalog.equipmentLibrary.count { it.isAvailable }
    val surveyedMachines = progress.lookupHistory.count { item ->
        item.timestampMs > 0L && CompressorCatalog.equipmentLibrary.any { it.id == item.equipmentId && it.isAvailable }
    }
    val progressFraction = (completedTasks.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Practice Progress Statistics Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("practice_progress_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (completedTasks > 0) StatusGreenContainer else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.FactCheck,
                                        contentDescription = null,
                                        tint = if (completedTasks > 0) StatusGreen else VmuNavy,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Tiến độ khảo sát phòng máy",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Khảo sát $surveyedMachines/$totalAvailableMachines thiết bị · $completedTasks/$totalTasks quan sát",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (completedTasks == totalTasks) StatusGreenContainer else TechBlueContainer
                        ) {
                            Text(
                                text = "$completedTasks/$totalTasks",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (completedTasks == totalTasks) StatusGreenOnContainer else TechBlueOnContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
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

        // 2. Horizontal System Category Tabs above lookup history cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = VmuNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Thiết bị đã tra cứu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("system_category_tabs"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SYSTEM_CATEGORY_TABS.forEach { tab ->
                        val isSelected = selectedCategory == tab
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) VmuNavy else MaterialTheme.colorScheme.surface,
                            shadowElevation = if (isSelected) 2.dp else 1.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedCategory = tab }
                                .testTag("category_tab_$tab")
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Filtered Lookup History Cards
        if (filteredHistory.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Không tìm thấy thiết bị khớp \"$searchQuery\""
                            } else {
                                "Chưa có thiết bị thuộc \"$selectedCategory\" trong lịch sử"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selectedCategory != "Tất cả") {
                            TextButton(onClick = { selectedCategory = "Tất cả" }) {
                                Text("Hiển thị tất cả thiết bị")
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredHistory, key = { it.equipmentId }) { item ->
                LookupHistoryCard(
                    item = item,
                    hasScannedQr = progress.hasScannedQrFor(item.equipmentId),
                    timeText = if (item.timestampMs > 0L) timeFormatter.format(Date(item.timestampMs)) else null,
                    onClick = { onOpenEquipment(item.equipmentId) }
                )
            }
        }
    }
}

@Composable
private fun LookupHistoryCard(
    item: LookupHistoryItem,
    hasScannedQr: Boolean,
    timeText: String?,
    onClick: () -> Unit
) {
    val isScanned = hasScannedQr || item.sourceLabel.contains("QR", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("history_card_${item.equipmentId}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isScanned) StatusGreenContainer else TechBlueContainer,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isScanned) StatusGreen else TechBlue,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isScanned) "Đã quét QR" else item.sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isScanned) StatusGreenOnContainer else TechBlueOnContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (timeText != null) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.equipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.size(76.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_centrifugal_pump_3d),
                            contentDescription = item.titleVi,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.size(76.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_compressor_cover),
                            contentDescription = item.titleVi,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.titleVi,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.subtitleEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = TechBlue,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Small industrial technical specs in JetBrains Mono
                    Text(
                        text = item.specsSummary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Xem chi tiết thiết bị",
                            tint = VmuNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EquipmentLibraryScreen(
    externalSearchQuery: String = "",
    onExternalSearchChange: (String) -> Unit = {},
    onOpenEquipment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf("Tất cả") }
    val filteredEntries = remember(externalSearchQuery, selectedCategory) {
        val q = externalSearchQuery.trim().lowercase()
        CompressorCatalog.equipmentLibrary.filter { entry ->
            val matchesCategory = equipmentMatchesCategory(entry, selectedCategory)
            val matchesSearch = q.isEmpty() ||
                entry.nameVi.lowercase().contains(q) ||
                entry.nameEn.lowercase().contains(q) ||
                entry.systemGroup.lowercase().contains(q) ||
                entry.shortSpecs.lowercase().contains(q) ||
                entry.qrCode.lowercase().contains(q)
            matchesCategory && matchesSearch
        }
    }
    val availableCount = remember { CompressorCatalog.equipmentLibrary.count { it.isAvailable } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = VmuNavy,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Thư viện học liệu thiết bị",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Kho lưu trữ học liệu số Khoa Máy tàu biển",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusGreenContainer
                        ) {
                            Text(
                                text = "$availableCount/${CompressorCatalog.equipmentLibrary.size} sẵn sàng",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StatusGreenOnContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SYSTEM_CATEGORY_TABS.forEach { tab ->
                            val isSelected = selectedCategory == tab
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) VmuNavy else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { selectedCategory = tab }
                            ) {
                                Text(
                                    text = tab,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        items(filteredEntries, key = { it.id }) { entry ->
            LibraryEntryCard(
                entry = entry,
                onClick = {
                    if (entry.isAvailable) {
                        onOpenEquipment(entry.id)
                    }
                }
            )
        }
    }
}

@Composable
private fun LibraryEntryCard(
    entry: EquipmentLibraryEntry,
    onClick: () -> Unit
) {
    val cardModifier = if (entry.isAvailable) {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("library_item_${entry.id}")
    } else {
        Modifier
            .fillMaxWidth()
            .testTag("library_item_${entry.id}")
    }

    Card(
        modifier = cardModifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (entry.isAvailable) {
                MaterialTheme.colorScheme.surface
            } else {
                Color(0xFFFAFBFD)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (entry.isAvailable) 2.dp else 1.dp)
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentScale = ContentScale.Crop
                )
            } else if (entry.isAvailable) {
                Image(
                    painter = painterResource(id = R.drawable.img_compressor_cover),
                    contentDescription = entry.nameVi,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9)),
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
                        color = if (entry.isAvailable) {
                            StatusGreenContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (entry.isAvailable) Icons.Default.CheckCircle else Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (entry.isAvailable) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (entry.isAvailable) "Đã có học liệu" else "Sắp cập nhật",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (entry.isAvailable) StatusGreenOnContainer else MaterialTheme.colorScheme.onSurfaceVariant,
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
                Text(
                    text = entry.shortSpecs,
                    style = if (entry.isAvailable) {
                        MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    } else {
                        MaterialTheme.typography.labelSmall
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (entry.isAvailable) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Mở học liệu thiết bị",
                            tint = VmuNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
