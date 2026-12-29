package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AiAssistantViewModel
import com.example.data.CentrifugalPumpCatalog
import com.example.data.CompressorCatalog
import com.example.data.LearningProgress
import com.example.data.LearningProgressRepository
import com.example.qr.EquipmentQrBadgeDialog
import com.example.qr.InlineQrScannerCard
import com.example.ui.screens.AiQaScreen
import com.example.ui.screens.CentrifugalPumpDetailScreen
import com.example.ui.screens.EquipmentFullDetailScreen
import com.example.ui.screens.EquipmentLibraryScreen
import com.example.ui.screens.LookupHistoryScreen
import com.example.ui.screens.PracticeQuizScreen
import com.example.ui.theme.AlertRed
import com.example.ui.theme.VmuNavy
import com.example.ui.theme.VmuNavyContainer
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
    var quickSearchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPumpVariantName by rememberSaveable { mutableStateOf("FULL_5040FSJ") }

    if (showQrBadgeDialog) {
        if (selectedEquipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
            val isCutaway = selectedPumpVariantName == "CUTAWAY_F102"
            EquipmentQrBadgeDialog(
                onDismiss = { showQrBadgeDialog = false },
                qrCode = if (isCutaway) CentrifugalPumpCatalog.EQUIPMENT_QR_CUTAWAY
                else CentrifugalPumpCatalog.EQUIPMENT_QR_CODE,
                title = if (isCutaway) "Mã QR Mô hình cắt bổ EBARA" else "Mã QR Bơm EBARA 5040FSJ",
                contentDescription = if (isCutaway) "Mã QR Mô hình cắt bổ bơm ly tâm EBARA F102"
                else "Mã QR Bơm ly tâm EBARA 5040FSJ",
                note = if (isCutaway) {
                    "Dán dưới nhãn bơm trên tấm đứng giữa động cơ và bơm của mô hình cắt bổ EBARA F102."
                } else {
                    "Dán trên mặt bên giá đỡ ổ bi của bơm EBARA 5040FSJ nguyên chiếc tại phòng thực hành."
                }
            )
        } else {
            EquipmentQrBadgeDialog(onDismiss = { showQrBadgeDialog = false })
        }
    }

    fun toggleQrScanner() {
        val next = !isScanningQr
        isScanningQr = next
        if (next && selectedEquipmentId != null) {
            selectedEquipmentId = null
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                UnifiedNavyHeaderBar(
                    searchQuery = quickSearchQuery,
                    onSearchQueryChange = { query ->
                        quickSearchQuery = query
                        if (query.isNotBlank() && selectedEquipmentId != null) {
                            selectedEquipmentId = null
                        }
                    },
                    onSearchSubmit = {
                        if (activeTab != MainDestination.LOOKUP && activeTab != MainDestination.LIBRARY) {
                            activeTab = MainDestination.LIBRARY
                        }
                        selectedEquipmentId = null
                        isScanningQr = false
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    BottomBarWithCenterQr(
                        activeTab = activeTab,
                        isScanningQr = isScanningQr,
                        onSelectTab = { dest ->
                            activeTab = dest
                            isScanningQr = false
                            if (dest != MainDestination.LOOKUP && dest != MainDestination.LIBRARY) {
                                selectedEquipmentId = null
                            }
                        },
                        onToggleQr = { toggleQrScanner() }
                    )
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
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        // Prominent QR Button on wide layout rail
                        Surface(
                            shape = CircleShape,
                            color = if (isScanningQr) AlertRed else VmuNavy,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .clickable(onClick = { toggleQrScanner() })
                                .testTag("qr_scan_toggle_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isScanningQr) Icons.Default.Close else Icons.Default.QrCodeScanner,
                                    contentDescription = if (isScanningQr) "Đóng camera QR" else "Quét mã QR thiết bị",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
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
                    // Expandable QR Camera Card triggered from center circular QR button
                    AnimatedVisibility(
                        visible = isScanningQr,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            InlineQrScannerCard(
                                onQrScanned = { rawCode ->
                                    isScanningQr = false
                                    activeTab = MainDestination.LOOKUP
                                    val isCutawayQr = rawCode.contains("mo-hinh-cat-bo", ignoreCase = true) ||
                                        rawCode.contains("F102", ignoreCase = true) ||
                                        rawCode.contains("CUTAWAY", ignoreCase = true) ||
                                        rawCode == CentrifugalPumpCatalog.EQUIPMENT_QR_CUTAWAY
                                    val isPumpQr = isCutawayQr ||
                                        rawCode.contains("02-bom-ly-tam", ignoreCase = true) ||
                                        rawCode.contains("5040FSJ", ignoreCase = true) ||
                                        rawCode.contains("EBARA", ignoreCase = true) ||
                                        rawCode.contains("CENTRIFUGAL", ignoreCase = true) ||
                                        rawCode.contains("PUMP", ignoreCase = true) ||
                                        Regex("\\bBOM\\b", RegexOption.IGNORE_CASE).containsMatchIn(rawCode) ||
                                        rawCode.contains("BƠM", ignoreCase = true) ||
                                        rawCode == CentrifugalPumpCatalog.EQUIPMENT_QR_CODE
                                    val targetId = if (isPumpQr) {
                                        selectedPumpVariantName = if (isCutawayQr) "CUTAWAY_F102" else "FULL_5040FSJ"
                                        CentrifugalPumpCatalog.EQUIPMENT_ID
                                    } else {
                                        CompressorCatalog.EQUIPMENT_ID
                                    }
                                    selectedEquipmentId = targetId
                                    coroutineScope.launch {
                                        progressRepository.recordQrScan(rawCode, equipmentId = targetId)
                                        val isKnownCompressor = rawCode.contains("YANMAR", ignoreCase = true) ||
                                            rawCode.contains("MITSUBISHI", ignoreCase = true) ||
                                            rawCode.contains("COMPRESSOR", ignoreCase = true) ||
                                            rawCode == CompressorCatalog.EQUIPMENT_QR_CODE
                                        snackbarHostState.showSnackbar(
                                            when {
                                                isCutawayQr -> "Đã nhận diện QR: Mô hình cắt bổ EBARA (F102)"
                                                isPumpQr -> "Đã nhận diện QR: Bơm ly tâm EBARA 5040FSJ"
                                                isKnownCompressor -> "Đã nhận diện QR: Máy nén khí chính Yanmar 2T · Mitsubishi 11 kW"
                                                else -> "Đã quét mã: $rawCode · Mở học liệu Máy nén khí chính"
                                            }
                                        )
                                    }
                                },
                                onCloseScanner = { isScanningQr = false }
                            )
                        }
                    }

                    // Main Content Area
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                    ) {
                        when {
                            (activeTab == MainDestination.LOOKUP || activeTab == MainDestination.LIBRARY) &&
                                selectedEquipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID -> {
                                CentrifugalPumpDetailScreen(
                                    progress = progress,
                                    initialCutaway = selectedPumpVariantName == "CUTAWAY_F102",
                                    onUnitVariantChanged = { isCutaway ->
                                        selectedPumpVariantName = if (isCutaway) "CUTAWAY_F102" else "FULL_5040FSJ"
                                    },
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
                                    searchQuery = quickSearchQuery,
                                    onOpenEquipment = { equipId ->
                                        selectedEquipmentId = equipId
                                        coroutineScope.launch {
                                            progressRepository.recordEquipmentOpened("Tra cứu lịch sử", equipId)
                                        }
                                    }
                                )
                            }

                            activeTab == MainDestination.LIBRARY -> {
                                EquipmentLibraryScreen(
                                    externalSearchQuery = quickSearchQuery,
                                    onExternalSearchChange = { quickSearchQuery = it },
                                    onOpenEquipment = { equipId ->
                                        selectedEquipmentId = equipId
                                        coroutineScope.launch {
                                            progressRepository.recordEquipmentOpened("Thư viện học liệu", equipId)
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
                                    onQuizCompleted = { equipId, equipName, catLabel, score, total, questionIds ->
                                        coroutineScope.launch {
                                            progressRepository.recordQuizResult(
                                                equipmentId = equipId,
                                                equipmentName = equipName,
                                                categoryLabel = catLabel,
                                                score = score,
                                                totalQuestions = total,
                                                questionIds = questionIds
                                            )
                                        }
                                    },
                                    onClearQuizHistory = {
                                        coroutineScope.launch {
                                            progressRepository.clearQuizHistory()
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
private fun UnifiedNavyHeaderBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Surface(
        color = VmuNavy,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.size(34.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_khoa_may_tau_bien),
                    contentDescription = "Logo Khoa máy tàu biển",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }

            Text(
                text = "Khoa máy tàu biển",
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(0.95f, fill = false)
                    .testTag("app_header_title")
            )

            // Compact inline quick search bar inside the single header
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 112.dp)
                    .height(38.dp)
                    .testTag("header_quick_search")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = VmuNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Tìm thiết bị...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(VmuNavy),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    onSearchSubmit()
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(34.dp)
                                .clip(CircleShape)
                                .clickable { onSearchQueryChange("") }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa tìm kiếm",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBarWithCenterQr(
    activeTab: MainDestination,
    isScanningQr: Boolean,
    onSelectTab: (MainDestination) -> Unit,
    onToggleQr: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavSlot(
                        dest = MainDestination.LOOKUP,
                        selected = activeTab == MainDestination.LOOKUP,
                        onClick = { onSelectTab(MainDestination.LOOKUP) },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavSlot(
                        dest = MainDestination.LIBRARY,
                        selected = activeTab == MainDestination.LIBRARY,
                        onClick = { onSelectTab(MainDestination.LIBRARY) },
                        modifier = Modifier.weight(1f)
                    )

                    // Spacer slot under the center floating circular QR button
                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Text(
                            text = if (isScanningQr) "Đóng QR" else "Quét QR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isScanningQr) AlertRed else VmuNavy,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    BottomNavSlot(
                        dest = MainDestination.AI_QA,
                        selected = activeTab == MainDestination.AI_QA,
                        onClick = { onSelectTab(MainDestination.AI_QA) },
                        modifier = Modifier.weight(1f)
                    )
                    BottomNavSlot(
                        dest = MainDestination.QUIZ,
                        selected = activeTab == MainDestination.QUIZ,
                        onClick = { onSelectTab(MainDestination.QUIZ) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Prominent elevated circular QR Scan button centered in bottom bar
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(bottom = 22.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isScanningQr) AlertRed else VmuNavy,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClick = onToggleQr
                    )
                    .testTag("qr_scan_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isScanningQr) Icons.Default.Close else Icons.Default.QrCodeScanner,
                        contentDescription = if (isScanningQr) "Đóng camera QR" else "Quét mã QR thiết bị",
                        tint = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    dest: MainDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) VmuNavy else Color(0xFF64748B)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 32.dp),
                onClick = onClick
            )
            .testTag("nav_${dest.name.lowercase()}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) VmuNavyContainer else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                contentDescription = dest.label,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = dest.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
