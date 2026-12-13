package com.shahbuddindairy.app.ui.screens.runner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahbuddindairy.app.ai.DayHistoryPoint
import com.shahbuddindairy.app.ai.WeeklyCustomerSummary
import com.shahbuddindairy.app.audio.SoundEffectManager
import com.shahbuddindairy.app.audio.SoundEvent
import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.gesture.GestureSettingsManager
import com.shahbuddindairy.app.ui.screens.DailyCustomerCardItem
import java.util.Locale

private val RatePresets = listOf(70.0, 65.0, 60.0)
private val MinusSteps = listOf(0.25 to "-250ml", 0.50 to "-500ml", 1.00 to "-1L")
private val PlusSteps = listOf(0.25 to "+250ml", 0.50 to "+500ml", 1.00 to "+1L")
private val AdditiveCashPresets = listOf(10.0, 20.0, 50.0, 100.0, 200.0, 500.0)

// Sun-Guard Daylight High-Contrast Colors
private val DaylightInk = Color(0xFF0F172A)
private val DaylightMuted = Color(0xFF334155)
private val DaylightBorder = Color(0xFF94A3B8)
private val DaylightEmerald = Color(0xFF15803D)
private val DaylightCrimson = Color(0xFFB91C1C)

@Composable
fun DailyTaskRunnerCard(
    item: DailyCustomerCardItem,
    selectedDate: String,
    currentIndex: Int,
    totalCount: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onTrackerDateSelected: (String) -> Unit,
    onQuantityChanged: (String) -> Unit,
    onCashChanged: (String) -> Unit,
    onAddCashDelta: (Double, Double) -> Unit,
    onUseSuggestedMilk: (Double) -> Unit,
    onSaveClicked: () -> Unit,
    onRateSelected: (Double) -> Unit,
    onCustomRateClicked: () -> Unit,
    onNagaClicked: () -> Unit,
    onAlternateClicked: () -> Unit,
    onUndoClicked: () -> Unit,
    onKhataClicked: () -> Unit,
    onPbsEditClicked: () -> Unit,
    onCallClicked: () -> Unit,
    onNotesClicked: () -> Unit,
    onQuickDuePaymentClicked: () -> Unit,
    onEditCustomerClicked: (CustomerEntity) -> Unit,
    onBillEditClicked: () -> Unit,
    onDueEditClicked: () -> Unit,
    onAdvanceEditClicked: () -> Unit,
    onMoreClicked: () -> Unit,
    onSkipClicked: () -> Unit,
    onWhatsAppReceiptClicked: () -> Unit,
    onAiNoteClicked: () -> Unit,
    onPoliteReminderClicked: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val latestOnCashChanged by rememberUpdatedState(onCashChanged)

    val milkVal = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters
    val rateVal = item.applicableRate
    val todayBillVal = CalculationEngine.round2(milkVal * rateVal)
    val existingPbs = if (item.prevDue > 0) item.prevDue else 0.0
    val existingAdvance = if (item.prevDue < 0) -item.prevDue else 0.0
    val totalRequiredVal = CalculationEngine.round2(todayBillVal + existingPbs)
    val cashReceivedVal = item.currentCashInput.toDoubleOrNull() ?: 0.0
    val netBalance = CalculationEngine.round2(totalRequiredVal - (cashReceivedVal + existingAdvance))
    val remainingDueVal = if (netBalance > 0) netBalance else 0.0
    val advanceRemainingVal = if (netBalance < 0) CalculationEngine.round2(-netBalance) else 0.0
    val exactPayableAmt = (totalRequiredVal - existingAdvance).coerceAtLeast(0.0)

    // Synchronous TextFieldValue state to prevent cursor jumping during async StateFlow updates
    var milkFieldValue by remember(item.customer.id, selectedDate) {
        mutableStateOf(TextFieldValue(item.currentMilkInput, TextRange(item.currentMilkInput.length)))
    }
    val recentMilkSent = remember(item.customer.id, selectedDate) { ArrayDeque<String>() }
    LaunchedEffect(item.currentMilkInput, selectedDate) {
        val idx = recentMilkSent.indexOf(item.currentMilkInput)
        if (idx >= 0) {
            repeat(idx + 1) { recentMilkSent.removeFirst() }
        } else if (milkFieldValue.text != item.currentMilkInput) {
            milkFieldValue = TextFieldValue(item.currentMilkInput, TextRange(item.currentMilkInput.length))
        }
    }

    var cashFieldValue by remember(item.customer.id, selectedDate) {
        mutableStateOf(TextFieldValue(item.currentCashInput, TextRange(item.currentCashInput.length)))
    }
    val recentCashSent = remember(item.customer.id, selectedDate) { ArrayDeque<String>() }
    LaunchedEffect(item.currentCashInput, selectedDate) {
        val idx = recentCashSent.indexOf(item.currentCashInput)
        if (idx >= 0) {
            repeat(idx + 1) { recentCashSent.removeFirst() }
        } else if (cashFieldValue.text != item.currentCashInput) {
            cashFieldValue = TextFieldValue(item.currentCashInput, TextRange(item.currentCashInput.length))
        }
    }

    val cardScrollState = rememberScrollState()
    LaunchedEffect(item.customer.id) {
        cardScrollState.scrollTo(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(item.customer.id, exactPayableAmt) {
                detectTapGestures(
                    onDoubleTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestOnCashChanged("%.0f".format(Locale.US, exactPayableAmt))
                    }
                )
            }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.5.dp, DaylightBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(cardScrollState)
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // TACTILE TOP NAV ROW (Prev / Jump / Undo / Next)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.2.dp, DaylightBorder),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPrev()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "पिछला", tint = DaylightInk, modifier = Modifier.size(16.dp))
                            Text("पिछला", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = DaylightInk)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE0F2FE),
                            border = BorderStroke(1.2.dp, Color(0xFF0284C7))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("ग्राहक ${currentIndex + 1} / $totalCount", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF0369A1))
                            }
                        }

                        if (item.isDone || item.isNaga) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7),
                                border = BorderStroke(1.5.dp, Color(0xFFD97706)),
                                modifier = Modifier.clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onUndoClicked()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", tint = Color(0xFF92400E), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Undo", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF92400E))
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.2.dp, DaylightEmerald),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNext()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("अगला", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = DaylightEmerald)
                            Icon(Icons.Default.ChevronRight, contentDescription = "अगला", tint = DaylightEmerald, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // 1. CUSTOMER HEADER ROW (Tap Name to Edit Master directly!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCFCE7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${item.routeIndex + 1}",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp,
                            color = DaylightEmerald
                        )
                    }
                    Spacer(modifier = Modifier.width(9.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onEditCustomerClicked(item.customer) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = item.customer.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = DaylightInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Edit, contentDescription = "Edit Customer", tint = Color(0xFF475569), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when {
                                    item.isDone -> Color(0xFF15803D)
                                    item.isNaga -> Color(0xFFDC2626)
                                    else -> Color(0xFFD97706)
                                }
                            ) {
                                Text(
                                    text = when {
                                        item.isDone -> "✓ DONE"
                                        item.isNaga -> "✕ नागा"
                                        else -> "बाकी"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "ID: #${item.customer.id} • ${item.customer.mohalla}${if (item.customer.landmark.isNotBlank()) " • ${item.customer.landmark}" else ""}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DaylightMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (item.customer.phone.isNotBlank()) {
                        IconButton(onClick = onCallClicked, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = DaylightEmerald, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onKhataClicked, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.History, contentDescription = "Khata", tint = Color(0xFF1D4ED8), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onAiNoteClicked, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Mic, contentDescription = "AI Note", tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoreClicked, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = DaylightInk, modifier = Modifier.size(19.dp))
                    }
                }

                // 2. CLEAN FULL-WIDTH 7-DAY WEEKLY TRACKER (MON/TUE + Date + Liters/Naaga — Tap any day to open & edit in Runner!)
                if (item.weeklyHistory.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    AdvancedWeeklyTrackerCard(
                        weeklyHistory = item.weeklyHistory,
                        selectedDate = selectedDate,
                        summary = item.weeklySummary,
                        onDateSelected = { targetDate ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTrackerDateSelected(targetDate)
                        }
                    )
                }

                // 5+ DAY RECOVERY SCORE / HIGH RISK ALERT + QUICK DUE PAY CHIP
                if (item.paymentRiskAlert != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (item.isHighPaymentRisk) Color(0xFFFEE2E2) else Color(0xFFFEF3C7),
                        border = BorderStroke(1.2.dp, if (item.isHighPaymentRisk) Color(0xFFEF4444) else Color(0xFFF59E0B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.paymentRiskAlert,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (item.isHighPaymentRisk) DaylightCrimson else Color(0xFF92400E),
                                modifier = Modifier.weight(1f).clickable { onPoliteReminderClicked() }
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF15803D),
                                modifier = Modifier.clickable { onQuickDuePaymentClicked() }
                            ) {
                                Text(
                                    text = "💰 जमा करें",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // PINNED GENUINE DELIVERY NOTE (Only real delivery instructions, never old auto payment notes!)
                if (item.pinnedNote != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.2.dp, Color(0xFFF59E0B)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNotesClicked() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📌 ${item.pinnedNote}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F), modifier = Modifier.weight(1f))
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF78350F), modifier = Modifier.size(13.dp))
                        }
                    }
                }

                // YESTERDAY SUMMARY + NOTES + QUICK DUE PAYMENT CHIPS
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.yesterdayWasNaga) {
                        Text("कल: नागा (0L)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = DaylightCrimson)
                    } else if (item.yesterdayDeliveredLiters != null && item.yesterdayDeliveredLiters > 0.0) {
                        Text(
                            "कल: ${item.yesterdayDeliveredLiters}L • बिल ₹%.0f • जमा ₹%.0f".format(
                                item.yesterdayBill ?: 0.0,
                                item.yesterdayPaidCash ?: 0.0
                            ),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DaylightMuted
                        )
                    } else {
                        Text("कल: 0L", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = DaylightMuted)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (existingPbs > 0 || remainingDueVal > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFDCFCE7),
                                border = BorderStroke(1.dp, DaylightEmerald),
                                modifier = Modifier.clickable { onQuickDuePaymentClicked() }
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = DaylightEmerald, modifier = Modifier.size(11.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("बकाया जमा", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = DaylightEmerald)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, DaylightBorder),
                            modifier = Modifier.clickable { onNotesClicked() }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EditNote, contentDescription = null, tint = DaylightInk, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = if (item.notesCount > 0) "नोट्स (${item.notesCount})" else "नोट्स",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DaylightInk
                                )
                            }
                        }
                    }
                }

                // ALTERNATE DAY NOTICE
                if (item.isAlternateOff && !item.isDone && !item.isNaga) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDBEAFE),
                        border = BorderStroke(1.2.dp, Color(0xFF2563EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🔵 अल्टरनेट ऑफ़ दिन", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E3A8A))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF1D4ED8),
                                modifier = Modifier.clickable { onAlternateClicked() }
                            ) {
                                Text("आज अवकाश ✓", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))

                // 3. RATE PRESETS SELECTOR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("रेट:", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = DaylightInk)
                    RatePresets.forEach { rPreset ->
                        val isSel = item.applicableRate == rPreset
                        FilterChip(
                            selected = isSel,
                            onClick = { onRateSelected(rPreset) },
                            label = { Text("₹%.0f".format(rPreset), fontSize = 12.sp, fontWeight = FontWeight.Black) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DaylightEmerald,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFF1F5F9),
                                labelColor = DaylightInk
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSel,
                                borderColor = DaylightBorder,
                                selectedBorderColor = DaylightEmerald
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(31.dp)
                        )
                    }
                    val isCustom = item.applicableRate !in RatePresets
                    FilterChip(
                        selected = isCustom,
                        onClick = onCustomRateClicked,
                        label = {
                            Text(
                                if (isCustom) "₹%.0f".format(item.applicableRate) else "कस्टम",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF0284C7),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFF1F5F9),
                            labelColor = DaylightInk
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isCustom,
                            borderColor = DaylightBorder,
                            selectedBorderColor = Color(0xFF0284C7)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(31.dp)
                    )
                }

                // AI SMART SUGGESTION + MILK ANOMALY ALERT
                val suggestedLiters: Double? = when {
                    item.suggestedMilkFromCash != null && item.suggestedMilkFromCash > 0 -> item.suggestedMilkFromCash
                    item.smartRoutineSuggestedLiters != null && item.smartRoutineSuggestedLiters != milkVal -> item.smartRoutineSuggestedLiters
                    item.yesterdayDeliveredLiters != null && item.yesterdayDeliveredLiters > 0 && item.yesterdayDeliveredLiters != milkVal -> item.yesterdayDeliveredLiters
                    else -> null
                }

                if (suggestedLiters != null || item.dudhAnomalyHint != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (suggestedLiters != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFF3E8FF),
                                border = BorderStroke(1.dp, Color(0xFF9333EA)),
                                modifier = Modifier.clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onQuantityChanged("%.2f".format(Locale.US, suggestedLiters))
                                }
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = Color(0xFF7E22CE), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("AI सुझाव: %.2fL".format(Locale.US, suggestedLiters), fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = Color(0xFF6B21A8))
                                }
                            }
                        }
                        if (item.dudhAnomalyHint != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFEF3C7),
                                border = BorderStroke(1.dp, Color(0xFFD97706)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = item.dudhAnomalyHint,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 4. MILK QUANTITY INPUT & DEFAULT BUTTON
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = milkFieldValue,
                        onValueChange = { newTfv ->
                            milkFieldValue = newTfv
                            if (recentMilkSent.size >= 10) recentMilkSent.removeFirst()
                            recentMilkSent.addLast(newTfv.text)
                            onQuantityChanged(newTfv.text)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        prefix = { Text("🥛 ", fontSize = 15.sp) },
                        suffix = { Text("L", fontWeight = FontWeight.Black, color = DaylightEmerald, fontSize = 17.sp) },
                        textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Black, color = DaylightInk, textAlign = TextAlign.Center),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DaylightEmerald,
                            unfocusedBorderColor = DaylightBorder,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color(0xFFF8FAFC)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    )

                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuantityChanged("%.2f".format(Locale.US, item.customer.defaultLiters))
                        },
                        border = BorderStroke(1.2.dp, DaylightBorder),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("डिफ़ॉल्ट", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = DaylightMuted)
                            Text("%.1fL".format(Locale.US, item.customer.defaultLiters), fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = DaylightInk)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // MILK +/- MATRIX
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MinusSteps.forEach { (stepQty, stepLabel) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEE2E2),
                                border = BorderStroke(1.2.dp, Color(0xFFEF4444)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val nextVal = (milkVal - stepQty).coerceAtLeast(0.0)
                                        onQuantityChanged("%.2f".format(Locale.US, nextVal))
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(stepLabel, fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = DaylightCrimson)
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PlusSteps.forEach { (stepQty, stepLabel) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFDCFCE7),
                                border = BorderStroke(1.2.dp, DaylightEmerald),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val nextVal = milkVal + stepQty
                                        onQuantityChanged("%.2f".format(Locale.US, nextVal))
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(stepLabel, fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = DaylightEmerald)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                // 5. 4 DAYLIGHT ACCOUNTING BOXES
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountingBox(
                        title = "आज बिल",
                        amount = todayBillVal,
                        bg = Color(0xFFDBEAFE),
                        border = Color(0xFF3B82F6),
                        textColor = Color(0xFF1E3A8A),
                        onClick = onBillEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                    AccountingBox(
                        title = "पुराना PBS",
                        amount = existingPbs,
                        bg = if (existingPbs > 0) Color(0xFFFFEDD5) else Color(0xFFF1F5F9),
                        border = if (existingPbs > 0) Color(0xFFF97316) else DaylightBorder,
                        textColor = if (existingPbs > 0) Color(0xFF9A3412) else DaylightInk,
                        onClick = onPbsEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                    AccountingBox(
                        title = "कुल देय",
                        amount = totalRequiredVal,
                        bg = Color(0xFFF1F5F9),
                        border = Color(0xFF64748B),
                        textColor = DaylightInk,
                        onClick = onDueEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                    AccountingBox(
                        title = "एडवांस",
                        amount = existingAdvance,
                        bg = if (existingAdvance > 0) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                        border = if (existingAdvance > 0) DaylightEmerald else DaylightBorder,
                        textColor = if (existingAdvance > 0) DaylightEmerald else DaylightInk,
                        onClick = onAdvanceEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (item.prevDue > 500) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.2.dp, Color(0xFFD97706)),
                        modifier = Modifier.fillMaxWidth().clickable { onPoliteReminderClicked() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color(0xFF92400E), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("💡 विनम्र तकादा (पिछला बकाया ₹%.0f)".format(item.prevDue), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF78350F))
                            }
                            Text("तकादा ➔", fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = Color(0xFF92400E))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                // 6. PURE CASH-FIRST ADDITIVE CONTROLS (Unclipped Material 3 Input!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEE2E2),
                        border = BorderStroke(1.2.dp, Color(0xFFEF4444)),
                        modifier = Modifier
                            .width(44.dp)
                            .fillMaxHeight()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAddCashDelta(cashReceivedVal, -10.0)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("-10", fontSize = 12.sp, fontWeight = FontWeight.Black, color = DaylightCrimson)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, if (cashFieldValue.text.isNotBlank()) DaylightEmerald else DaylightBorder),
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "💵 नकद (₹)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DaylightMuted,
                                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                BasicTextField(
                                    value = cashFieldValue,
                                    onValueChange = { newTfv ->
                                        cashFieldValue = newTfv
                                        if (recentCashSent.size >= 10) recentCashSent.removeFirst()
                                        recentCashSent.addLast(newTfv.text)
                                        onCashChanged(newTfv.text)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = TextStyle(
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Black,
                                        color = DaylightEmerald,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    ),
                                    cursorBrush = SolidColor(DaylightEmerald),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (cashFieldValue.text.isEmpty()) {
                                                Text(
                                                    text = "0",
                                                    fontSize = 19.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DaylightMuted.copy(alpha = 0.45f)
                                                )
                                            }
                                            innerTextField()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (cashFieldValue.text.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        cashFieldValue = TextFieldValue("")
                                        recentCashSent.clear()
                                        onCashChanged("")
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear Cash", tint = DaylightInk, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.2.dp, DaylightEmerald),
                        modifier = Modifier
                            .width(44.dp)
                            .fillMaxHeight()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAddCashDelta(cashReceivedVal, 10.0)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("+10", fontSize = 12.sp, fontWeight = FontWeight.Black, color = DaylightEmerald)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.5.dp, DaylightEmerald),
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCashChanged("%.0f".format(Locale.US, exactPayableAmt))
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("⚡ चुकता", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = DaylightEmerald)
                            Text("₹${exactPayableAmt.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = DaylightEmerald)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                // ADDITIVE CASH PRESETS (+₹10, +₹20, +₹50, +₹100, +₹200, +₹500 — tapping ₹50 twice = ₹100!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AdditiveCashPresets.forEach { addAmt ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(1.2.dp, DaylightBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddCashDelta(cashReceivedVal, addAmt)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+₹${addAmt.toInt()}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DaylightInk
                                )
                            }
                        }
                    }
                }

                // 7. NET STATUS SUMMARY
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        advanceRemainingVal > 0 -> Color(0xFFDCFCE7)
                        remainingDueVal > 0 -> Color(0xFFFEE2E2)
                        else -> Color(0xFFDCFCE7)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            advanceRemainingVal > 0 -> DaylightEmerald
                            remainingDueVal > 0 -> Color(0xFFEF4444)
                            else -> DaylightEmerald
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (advanceRemainingVal > 0) {
                            Text("बचा एडवांस: ₹%.0f (अगले बिल में जमा)".format(advanceRemainingVal), fontSize = 12.sp, fontWeight = FontWeight.Black, color = DaylightEmerald)
                        } else if (remainingDueVal > 0) {
                            Text("बाकी बकाया: ₹%.0f".format(remainingDueVal), fontSize = 12.sp, fontWeight = FontWeight.Black, color = DaylightCrimson)
                        } else {
                            Text("हिसाब बराबर ✓", fontSize = 12.sp, fontWeight = FontWeight.Black, color = DaylightEmerald)
                        }

                        if (item.suggestedMilkFromCash != null) {
                            Text(
                                "💡 जमा = %.2fL".format(item.suggestedMilkFromCash),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1D4ED8),
                                modifier = Modifier.clickable { onUseSuggestedMilk(item.suggestedMilkFromCash) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(9.dp))

                // 8. BIG DAYLIGHT ACTION BUTTONS ROW (Naga + Skip + Deliver + WhatsApp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (item.isNaga) Color(0xFFDC2626) else Color(0xFFFEE2E2),
                        border = BorderStroke(1.5.dp, if (item.isNaga) Color(0xFF7F1D1D) else Color(0xFFDC2626)),
                        modifier = Modifier
                            .weight(0.28f)
                            .height(54.dp)
                            .clickable { onNagaClicked() }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.Close, contentDescription = "नागा", tint = if (item.isNaga) Color.White else DaylightCrimson, modifier = Modifier.size(17.dp))
                            Text(if (item.isNaga) "नागा ✓" else "नागा", fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = if (item.isNaga) Color.White else DaylightCrimson, maxLines = 1)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.5.dp, DaylightBorder),
                        modifier = Modifier
                            .weight(0.28f)
                            .height(54.dp)
                            .clickable { onSkipClicked() }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.Schedule, contentDescription = "बाद में", tint = DaylightInk, modifier = Modifier.size(17.dp))
                            Text("बाद में", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = DaylightInk, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = onSaveClicked,
                        colors = ButtonDefaults.buttonColors(containerColor = DaylightEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.44f)
                            .height(54.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                            Text(
                                text = if (item.isDone) "SAVED ✓" else "डिलीवर ✓",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF16A34A),
                        modifier = Modifier
                            .size(54.dp)
                            .clickable { onWhatsAppReceiptClicked() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Share, contentDescription = "WhatsApp Receipt", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(
                        text = "👈 बायां स्वाइप: अगला | दायां स्वाइप: पिछला 👉 | 👆👆 डबल-टैप: चुकता",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DaylightMuted
                    )
                }
            }
        }
    }
}

@Composable
fun AdvancedWeeklyTrackerCard(
    weeklyHistory: List<DayHistoryPoint>,
    selectedDate: String,
    summary: WeeklyCustomerSummary?,
    onDateSelected: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.2.dp, DaylightBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📅 7-DAY TRACKER (तारीख़ पर टैप करें)",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    color = DaylightInk
                )
                if (summary != null) {
                    Text(
                        text = "कुल: %.1fL • औसत: %.1fL • नागा: %d".format(
                            Locale.US,
                            summary.totalLiters,
                            summary.avgLiters,
                            summary.nagaCount
                        ),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                weeklyHistory.forEach { day ->
                    val isSelectedDay = day.date == selectedDate
                    val shortDate = CalculationEngine.formatDateDisplay(day.date)
                        .substringBeforeLast(" ") // e.g., "13 Dec"
                    val bg = when {
                        isSelectedDay && day.isNaga -> Color(0xFFFECACA)
                        isSelectedDay -> Color(0xFFBBF7D0)
                        day.isNaga -> Color(0xFFFEE2E2)
                        day.hasRecord && day.liters > 0 -> Color(0xFFDCFCE7)
                        else -> Color.White
                    }
                    val border = when {
                        isSelectedDay -> Color(0xFF0284C7)
                        day.isNaga -> Color(0xFFEF4444)
                        day.hasRecord && day.liters > 0 -> DaylightEmerald
                        else -> Color(0xFFCBD5E1)
                    }
                    val txtColor = when {
                        day.isNaga -> DaylightCrimson
                        day.hasRecord && day.liters > 0 -> DaylightEmerald
                        else -> DaylightMuted
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = bg,
                        border = BorderStroke(if (isSelectedDay) 2.dp else 1.dp, border),
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .clickable {
                                onDateSelected(day.date)
                            }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = day.dayLabel,
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelectedDay) Color(0xFF0369A1) else DaylightMuted,
                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                                maxLines = 1
                            )
                            Text(
                                text = shortDate,
                                fontSize = 8.5.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelectedDay) Color(0xFF0369A1) else DaylightMuted.copy(alpha = 0.85f),
                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                                maxLines = 1
                            )
                            Text(
                                text = if (day.isNaga) "✕" else if (day.hasRecord) "%.1f".format(Locale.US, day.liters).removeSuffix(".0") + "L" else "—",
                                fontSize = 12.5.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = txtColor,
                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountingBox(
    title: String,
    amount: Double,
    bg: Color,
    border: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.3.dp, border),
        modifier = modifier
            .height(60.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                Text("✎", fontSize = 10.sp, fontWeight = FontWeight.Black, color = textColor)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("₹%.0f".format(amount), fontSize = 15.sp, fontWeight = FontWeight.Black, color = textColor)
        }
    }
}
