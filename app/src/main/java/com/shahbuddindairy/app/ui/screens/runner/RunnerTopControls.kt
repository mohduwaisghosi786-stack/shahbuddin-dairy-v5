package com.shahbuddindairy.app.ui.screens.runner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.ui.screens.DailyFilter
import com.shahbuddindairy.app.ui.screens.DailyTaskUiState
import java.util.Locale

private val TopInk = Color(0xFF0F172A)
private val TopMuted = Color(0xFF334155)
private val TopBorder = Color(0xFF94A3B8)
private val TopEmerald = Color(0xFF15803D)

@Composable
fun RunnerTopHeader(
    selectedDate: String,
    currentTimeStr: String,
    onNavigateBack: () -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onOpenDateCalendar: () -> Unit,
    onJumpToToday: () -> Unit,
    onOpenAiMunshi: () -> Unit,
    onOpenCashCustomer: () -> Unit,
    onOpenGuideline: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isToday = selectedDate == CalculationEngine.todayStr()

    Surface(
        color = Color.White,
        border = BorderStroke(1.2.dp, TopBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            // Top Row: Back + Title + Offline AI Badge + "+ नकद" + Help
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNavigateBack()
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "वापस (Back)",
                            tint = TopInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "रनर मोड",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = TopInk
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    // 100% In-House Offline AI Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.dp, TopEmerald),
                        modifier = Modifier.clickable { onOpenAiMunshi() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(TopEmerald))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ऑफ़लाइन AI", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = TopEmerald)
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = TopEmerald,
                        shadowElevation = 2.dp,
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenCashCustomer()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("नकद", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }

                    IconButton(onClick = onOpenGuideline, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Guide", tint = TopMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Prominent Date Switcher Bar (Large, clear, opens Month Calendar on tap!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, TopBorder),
                    modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPrevDay()
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "पिछला दिन", tint = TopInk, modifier = Modifier.size(20.dp))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isToday) Color(0xFFF8FAFC) else Color(0xFFFEF3C7),
                    border = BorderStroke(1.3.dp, if (isToday) TopEmerald else Color(0xFFD97706)),
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenDateCalendar()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "कैलेंडर खोलें",
                            tint = if (isToday) TopEmerald else Color(0xFFB45309),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${CalculationEngine.formatDateDisplay(selectedDate)} • $currentTimeStr",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isToday) TopInk else Color(0xFF78350F),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = if (isToday) TopEmerald else Color(0xFFB45309),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, TopBorder),
                    modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNextDay()
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "अगला दिन", tint = TopInk, modifier = Modifier.size(20.dp))
                    }
                }

                if (!isToday) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = TopEmerald,
                        modifier = Modifier
                            .height(34.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onJumpToToday()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Today, contentDescription = "आज", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("आज", fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RunnerInventoryAndForecastStrip(
    uiState: DailyTaskUiState,
    onOpenInventory: () -> Unit,
    onOpenClosingSummary: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.2.dp, if (uiState.isCanShortageWarning) Color(0xFFDC2626) else TopBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenInventory()
            }
    ) {
        Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "गाड़ी/कैन: %.1fL बचा".format(Locale.US, uiState.remainingCanLiters),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        color = if (uiState.isCanShortageWarning) Color(0xFFB91C1C) else Color(0xFF1E3A8A)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(भैंस: %.0fL • गाय: %.0fL)".format(Locale.US, uiState.buffaloRemaining, uiState.cowRemaining),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TopMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.tomorrowDemand != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF3E8FF),
                            border = BorderStroke(1.dp, Color(0xFF9333EA)),
                            modifier = Modifier.clickable { onOpenInventory() }
                        ) {
                            Text(
                                text = "कल: %.0fL".format(Locale.US, uiState.tomorrowDemand.totalLiters),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF6B21A8),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF16A34A),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenClosingSummary()
                        }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Share, contentDescription = "मालिक रिपोर्ट", tint = Color.White, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("🌙 बंद", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.dp, TopEmerald),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenInventory()
                        }
                    ) {
                        Text(
                            text = if (uiState.isAutoStockCalculated) "स्टॉक (30d)" else "स्टॉक ⚙",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            color = TopEmerald,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            val canProgress = if (uiState.loadedCanLiters > 0) ((uiState.totalMilk / uiState.loadedCanLiters).toFloat()).coerceIn(0f, 1f) else 0f
            LinearProgressIndicator(
                progress = { canProgress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = if (uiState.isCanShortageWarning) Color(0xFFDC2626) else TopEmerald,
                trackColor = Color(0xFFCBD5E1)
            )
        }
    }
}

@Composable
fun RunnerFilterAndVoiceBar(
    uiState: DailyTaskUiState,
    currentIndex: Int,
    cardsSize: Int,
    canPrev: Boolean,
    canNext: Boolean,
    autoNextEnabled: Boolean,
    showSearchBar: Boolean,
    voiceFeedbackBanner: String?,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit,
    onToggleAutoNext: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchChanged: (String) -> Unit,
    onFilterSelected: (DailyFilter) -> Unit,
    onRouteSelected: (String) -> Unit,
    onInlineMicClick: () -> Unit,
    onOpenAiMunshiDialog: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onPrevClick() }, enabled = canPrev, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", tint = if (canPrev) TopInk else Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                }
                Text("${if (cardsSize > 0) currentIndex + 1 else 0}/$cardsSize", fontSize = 12.sp, fontWeight = FontWeight.Black, color = TopInk)
                IconButton(onClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onNextClick() }, enabled = canNext, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = if (canNext) TopInk else Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("${uiState.pendingCount} बाकी • ${uiState.nagaCount} नागा", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TopMuted)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (autoNextEnabled) Color(0xFFDCFCE7) else Color.White,
                    border = BorderStroke(1.dp, if (autoNextEnabled) TopEmerald else TopBorder),
                    modifier = Modifier.clickable { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onToggleAutoNext() }
                ) {
                    Text(if (autoNextEnabled) "⚡ Auto" else "Manual", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = if (autoNextEnabled) TopEmerald else TopInk, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (showSearchBar || uiState.searchQuery.isNotBlank()) Color(0xFFDBEAFE) else Color.White,
                    border = BorderStroke(1.dp, TopBorder),
                    modifier = Modifier.clickable { onToggleSearch() }
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TopInk, modifier = Modifier.padding(4.dp).size(14.dp))
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = TopEmerald,
                    modifier = Modifier.clickable { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onInlineMicClick() }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mic, contentDescription = "Hands-free Mic", tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("बोलें", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, TopEmerald),
                    modifier = Modifier.clickable { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onOpenAiMunshiDialog() }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = TopEmerald, modifier = Modifier.size(11.dp))
                        Text("AI", fontSize = 10.sp, fontWeight = FontWeight.Black, color = TopEmerald)
                    }
                }
            }
        }

        AnimatedVisibility(visible = showSearchBar || uiState.searchQuery.isNotBlank()) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChanged,
                placeholder = { Text("नाम, #ID, मोहल्ला या नोट खोजें...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChanged("") }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(15.dp))
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = TopEmerald, unfocusedBorderColor = TopBorder),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        AnimatedVisibility(visible = !voiceFeedbackBanner.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFFDCFCE7),
                border = BorderStroke(1.2.dp, TopEmerald),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(voiceFeedbackBanner ?: "", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TopEmerald, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusChips = listOf(
                DailyFilter.ALL to "सभी",
                DailyFilter.PENDING to "बाकी",
                DailyFilter.DONE to "पूर्ण",
                DailyFilter.NAGA to "नागा",
                DailyFilter.ALTERNATE to "अल्टरनेट",
                DailyFilter.DUE to "उधारी"
            )
            statusChips.forEach { (filter, label) ->
                val selected = uiState.activeFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterSelected(filter) },
                    label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TopEmerald, selectedLabelColor = Color.White, containerColor = Color.White, labelColor = TopInk),
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = TopBorder, selectedBorderColor = TopEmerald),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(27.dp)
                )
            }

            if (uiState.availableRoutes.size > 1) {
                Text("•", fontSize = 12.sp, color = TopMuted)
                FilterChip(
                    selected = uiState.selectedRouteId == "ALL",
                    onClick = { onRouteSelected("ALL") },
                    label = { Text("सभी रूट", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF0284C7), selectedLabelColor = Color.White, containerColor = Color.White, labelColor = TopInk),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(27.dp)
                )
                uiState.availableRoutes.forEach { route ->
                    val rSel = uiState.selectedRouteId == route.id
                    FilterChip(
                        selected = rSel,
                        onClick = { onRouteSelected(route.id) },
                        label = { Text(route.name, fontSize = 10.5.sp, maxLines = 1, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF0284C7), selectedLabelColor = Color.White, containerColor = Color.White, labelColor = TopInk),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(27.dp)
                    )
                }
            }
        }
    }
}
