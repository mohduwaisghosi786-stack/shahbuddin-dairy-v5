package com.shahbuddindairy.app.ui.screens.runner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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

@Composable
fun RunnerTopHeader(
    selectedDate: String,
    currentTimeStr: String,
    aiPingLatency: Long?,
    isCompactListMode: Boolean,
    onNavigateBack: () -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onOpenAiMunshi: () -> Unit,
    onOpenQuickJump: () -> Unit,
    onOpenSideTray: () -> Unit,
    onOpenCashCustomer: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenGuideline: () -> Unit,
    onToggleListMode: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Surface(
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f, fill = false)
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
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "रनर मोड",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Black,
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        // Hybrid Smart AI Status Badge
                        val isRemoteOnline = aiPingLatency != null
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isRemoteOnline) Color(0xFFDCFCE7) else Color(0xFFE0F2FE),
                            border = BorderStroke(1.dp, if (isRemoteOnline) Color(0xFF86EFAC) else Color(0xFF7DD3FC)),
                            modifier = Modifier.clickable { onOpenAiMunshi() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(if (isRemoteOnline) Color(0xFF15803D) else Color(0xFF0284C7))
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (isRemoteOnline) "AI ${aiPingLatency}ms" else "स्मार्ट AI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRemoteOnline) Color(0xFF15803D) else Color(0xFF0369A1)
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPrevDay()
                            },
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Day", tint = colorScheme.primary, modifier = Modifier.size(15.dp))
                        }
                        Text(
                            text = "${CalculationEngine.formatDateDisplay(selectedDate)} • $currentTimeStr",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNextDay()
                            },
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next Day", tint = colorScheme.primary, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Card <-> List Toggle
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCompactListMode) colorScheme.primary else colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, if (isCompactListMode) colorScheme.primary else colorScheme.outlineVariant),
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleListMode()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCompactListMode) Icons.Default.ViewAgenda else Icons.AutoMirrored.Filled.FormatListBulleted,
                            contentDescription = "View Switch",
                            tint = if (isCompactListMode) Color.White else colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isCompactListMode) "कार्ड" else "लिस्ट",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompactListMode) Color.White else colorScheme.onSurface
                        )
                    }
                }

                // Quick Jump
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenQuickJump()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Dialpad, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("जंप", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                    }
                }

                // Side Tray
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSideTray()
                    }
                ) {
                    Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
                        Text("सूची", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                    }
                }

                // + Cash Guest
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF15803D),
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenCashCustomer()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Text("नकद", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Calculator & Guide compact icons
                IconButton(onClick = onOpenCalculator, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.Calculate, contentDescription = "Calculator", tint = colorScheme.primary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onOpenGuideline, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.HelpOutline, contentDescription = "Guide", tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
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
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, if (uiState.isCanShortageWarning) Color(0xFFDC2626) else colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenInventory()
            }
    ) {
        Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "गाड़ी/कैन: %.1fL बचा".format(Locale.US, uiState.remainingCanLiters),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.isCanShortageWarning) Color(0xFFDC2626) else Color(0xFF1E40AF)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(भैंस: %.0fL • गाय: %.0fL)".format(Locale.US, uiState.buffaloRemaining, uiState.cowRemaining),
                        fontSize = 10.sp,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.tomorrowDemand != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF3E8FF),
                            border = BorderStroke(0.5.dp, Color(0xFFD8B4FE)),
                            modifier = Modifier.clickable { onOpenInventory() }
                        ) {
                            Text(
                                text = "कल: %.0fL".format(Locale.US, uiState.tomorrowDemand.totalLiters),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7E22CE),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF25D366),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenClosingSummary()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "मालिक रिपोर्ट", tint = Color.White, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("🌙 बंद", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(0.5.dp, Color(0xFF86EFAC)),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenInventory()
                        }
                    ) {
                        Text("स्टॉक ⚙", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            val canProgress = if (uiState.loadedCanLiters > 0) ((uiState.totalMilk / uiState.loadedCanLiters).toFloat()).coerceIn(0f, 1f) else 0f
            LinearProgressIndicator(
                progress = { canProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = if (uiState.isCanShortageWarning) Color(0xFFDC2626) else Color(0xFF15803D),
                trackColor = colorScheme.outlineVariant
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
    isVoiceProcessing: Boolean,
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
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxWidth()) {
        // Queue progress + Auto-Next + Search + Inline Voice Mic
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPrevClick()
                    },
                    enabled = canPrev,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", tint = if (canPrev) colorScheme.primary else colorScheme.outlineVariant, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "${if (cardsSize > 0) currentIndex + 1 else 0}/$cardsSize",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = colorScheme.onSurface
                )
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onNextClick()
                    },
                    enabled = canNext,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = if (canNext) colorScheme.primary else colorScheme.outlineVariant, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${uiState.pendingCount} बाकी • ${uiState.nagaCount} नागा",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Auto-Next toggle chip
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (autoNextEnabled) Color(0xFFDCFCE7) else colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (autoNextEnabled) Color(0xFF86EFAC) else colorScheme.outlineVariant),
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleAutoNext()
                    }
                ) {
                    Text(
                        text = if (autoNextEnabled) "⚡ Auto" else "Manual",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (autoNextEnabled) Color(0xFF15803D) else colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                    )
                }

                // Search toggle
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (showSearchBar || uiState.searchQuery.isNotBlank()) colorScheme.primaryContainer else colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { onToggleSearch() }
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        tint = if (showSearchBar || uiState.searchQuery.isNotBlank()) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(14.dp)
                    )
                }

                // 1-Tap Hands-Free Voice Runner Mic
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF15803D),
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onInlineMicClick()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Hands-free Mic", tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = if (isVoiceProcessing) "..." else "बोलें",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Full AI Munshi Dialog (Text + Receipt Scan)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colorScheme.primaryContainer,
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenAiMunshiDialog()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(11.dp))
                        Text("AI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                    }
                }
            }
        }

        // Expandable Quick Search Bar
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
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        // Voice AI Feedback Strip
        AnimatedVisibility(visible = !voiceFeedbackBanner.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = voiceFeedbackBanner ?: "",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF166534),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Compact Status Filter + Route Filter Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp),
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
                    label = { Text(label, fontSize = 10.5.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(26.dp)
                )
            }

            if (uiState.availableRoutes.size > 1) {
                Text("•", fontSize = 12.sp, color = colorScheme.outlineVariant)
                FilterChip(
                    selected = uiState.selectedRouteId == "ALL",
                    onClick = { onRouteSelected("ALL") },
                    label = { Text("सभी रूट", fontSize = 10.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0284C7),
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(26.dp)
                )
                uiState.availableRoutes.forEach { route ->
                    val rSel = uiState.selectedRouteId == route.id
                    FilterChip(
                        selected = rSel,
                        onClick = { onRouteSelected(route.id) },
                        label = { Text(route.name, fontSize = 10.5.sp, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF0284C7),
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }
        }
    }
}
