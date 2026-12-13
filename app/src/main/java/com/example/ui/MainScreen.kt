package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AiAssistantViewModel
import com.example.data.CompressorCatalog
import com.example.data.LearningProgress
import com.example.data.LearningProgressRepository
import com.example.qr.EquipmentQrBadgeDialog
import com.example.qr.InlineQrScannerCard
import com.example.ui.screens.AiQaScreen
import com.example.ui.screens.EquipmentFullDetailScreen
import com.example.ui.screens.EquipmentLibraryScreen
import com.example.ui.screens.LookupHistoryScreen
import com.example.ui.screens.PracticeQuizScreen
import kotlinx.coroutines.launch

enum class MainDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LOOKUP("Tra cứu", Icons.Filled.History, Icons.Outlined.History),
    LIBRARY("Thư viện", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    AI_QA("AI Hỏi đáp", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    QUIZ("Luyện tập", Icons.Filled.Quiz, Icons.Outlined.Quiz)
}

@Composable
fun MarineQrMainScreen(
    aiViewModel: AiAssistantViewModel,
    progressRepository: LearningProgressRepository
) {
    val progress by progressRepository.progressFlow.collectAsStateWithLifecycle(
        initialValue = LearningProgress()
    )
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by rememberSaveable { mutableStateOf(MainDestination.LOOKUP) }
    var isScanningQr by rememberSaveable { mutableStateOf(false) }
    var selectedEquipmentId by rememberSaveable { mutableStateOf<String?>(null) }
    var showQrBadgeDialog by rememberSaveable { mutableStateOf(false) }

    if (showQrBadgeDialog) {
        EquipmentQrBadgeDialog(onDismiss = { showQrBadgeDialog = false })
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    Column {
                        androidx.compose.material3.HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            MainDestination.entries.forEach { dest ->
                                val selected = activeTab == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        activeTab = dest
                                        isScanningQr = false
                                        if (dest != MainDestination.LOOKUP && dest != MainDestination.LIBRARY) {
                                            selectedEquipmentId = null
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    activeTab = dest
                                    isScanningQr = false
                                    if (dest != MainDestination.LOOKUP && dest != MainDestination.LIBRARY) {
                                        selectedEquipmentId = null
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. TOP APP HEADER: Official Faculty Logo + Name (no QR code icon)
                    TopAppTitleBar()

                    // 2. QR SCAN TOGGLE BUTTON (shown on Lookup screen when not inside detail view)
                    if (activeTab == MainDestination.LOOKUP && selectedEquipmentId == null) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QrScanToggleButtonCard(
                                isScanningQr = isScanningQr,
                                onToggle = { isScanningQr = !isScanningQr }
                            )

                            AnimatedVisibility(
                                visible = isScanningQr,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                InlineQrScannerCard(
                                    onQrScanned = { rawCode ->
                                        isScanningQr = false
                                        activeTab = MainDestination.LOOKUP
                                        selectedEquipmentId = CompressorCatalog.EQUIPMENT_ID
                                        coroutineScope.launch {
                                            progressRepository.recordQrScan(rawCode)
                                            val isKnownCompressor = rawCode.contains("YANMAR", ignoreCase = true) ||
                                                rawCode.contains("MITSUBISHI", ignoreCase = true) ||
                                                rawCode.contains("COMPRESSOR", ignoreCase = true) ||
                                                rawCode == CompressorCatalog.EQUIPMENT_QR_CODE
                                            snackbarHostState.showSnackbar(
                                                if (isKnownCompressor) {
                                                    "Đã nhận diện QR: Máy nén khí chính Yanmar 2T · Mitsubishi 11 kW"
                                                } else {
                                                    "Đã quét mã: $rawCode · Mở học liệu Máy nén khí chính"
                                                }
                                            )
                                        }
                                    },
                                    onCloseScanner = { isScanningQr = false }
                                )
                            }
                        }
                    }

                    // 3. MAIN CONTENT AREA
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                    ) {
                        when {
                            (activeTab == MainDestination.LOOKUP || activeTab == MainDestination.LIBRARY) &&
                                selectedEquipmentId != null -> {
                                EquipmentFullDetailScreen(
                                    progress = progress,
                                    onBack = { selectedEquipmentId = null },
                                    onShowQrBadge = { showQrBadgeDialog = true },
                                    onToggleTask = { taskId ->
                                        coroutineScope.launch {
                                            progressRepository.toggleObservationTask(taskId)
                                        }
                                    },
                                    onToggleNarrationLanguage = { isEnglish ->
                                        coroutineScope.launch {
                                            progressRepository.setNarrationLanguage(isEnglish)
                                        }
                                    }
                                )
                            }

                            activeTab == MainDestination.LOOKUP -> {
                                LookupHistoryScreen(
                                    progress = progress,
                                    onOpenEquipment = { equipId ->
                                        selectedEquipmentId = equipId
                                        coroutineScope.launch {
                                            progressRepository.recordEquipmentOpened("Tra cứu lịch sử")
                                        }
                                    }
                                )
                            }

                            activeTab == MainDestination.LIBRARY -> {
                                EquipmentLibraryScreen(
                                    onOpenEquipment = { equipId ->
                                        selectedEquipmentId = equipId
                                        coroutineScope.launch {
                                            progressRepository.recordEquipmentOpened("Thư viện học liệu")
                                        }
                                    }
                                )
                            }

                            activeTab == MainDestination.AI_QA -> {
                                AiQaScreen(viewModel = aiViewModel)
                            }

                            activeTab == MainDestination.QUIZ -> {
                                PracticeQuizScreen(
                                    progress = progress,
                                    onQuizCompleted = { score, total ->
                                        coroutineScope.launch {
                                            progressRepository.recordQuizResult(score, total)
                                        }
                                    }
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
private fun QrScanToggleButtonCard(
    isScanningQr: Boolean,
    onToggle: () -> Unit
) {
    val containerColor = if (isScanningQr) {
        Color(0xFF8C3136)
    } else {
        Color(0xFF234D78)
    }
    val contentColor = Color(0xFFF1F5F9)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .testTag("qr_scan_toggle_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isScanningQr) Icons.Default.Close else Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isScanningQr) {
                        "Đang mở Camera quét QR"
                    } else {
                        "Quét mã QR thiết bị"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
                Text(
                    text = if (isScanningQr) {
                        "Nhấn để đóng camera và trở về bình thường"
                    } else {
                        "Đưa camera vào tem QR trên thiết bị phòng thực hành"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f)
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.16f)
            ) {
                Text(
                    text = if (isScanningQr) "Trở về" else "Quét QR",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun TopAppTitleBar() {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEEF2F6),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(42.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_khoa_may_tau_bien),
                        contentDescription = "Logo Khoa máy tàu biển",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                    )
                }
                Column {
                    Text(
                        text = "Khoa máy tàu biển",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("app_header_title")
                    )
                    Text(
                        text = "Faculty of Marine Engineering · VMU",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}
