package com.shahbuddindairy.app.ui.screens.runner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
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
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahbuddindairy.app.audio.SoundEffectManager
import com.shahbuddindairy.app.audio.SoundEvent
import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.gesture.GestureSettingsManager
import com.shahbuddindairy.app.ui.screens.DailyCustomerCardItem
import java.util.Locale

private val RatePresets = listOf(70.0, 65.0, 60.0)
private val MinusSteps = listOf(0.25 to "-250 ml", 0.50 to "-500 ml", 1.00 to "-1 L")
private val PlusSteps = listOf(0.25 to "+250 ml", 0.50 to "+500 ml", 1.00 to "+1 L")
private val CashPresets = listOf("5", "10", "20", "50", "100", "200")

@Composable
fun DailyTaskRunnerCard(
    item: DailyCustomerCardItem,
    currentIndex: Int,
    totalCount: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onQuantityChanged: (String) -> Unit,
    onCashChanged: (String) -> Unit,
    onOnlineCashChanged: (String) -> Unit,
    onSplitHalfClicked: (Double) -> Unit,
    onFullOnlineClicked: (Double) -> Unit,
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
    onBillEditClicked: () -> Unit,
    onDueEditClicked: () -> Unit,
    onAdvanceEditClicked: () -> Unit,
    onMoreClicked: () -> Unit,
    onCustomerNumberClicked: () -> Unit,
    onSkipClicked: () -> Unit,
    onWhatsAppReceiptClicked: () -> Unit,
    onAiNoteClicked: () -> Unit,
    onPoliteReminderClicked: () -> Unit,
    onQrClicked: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val gestureManager = remember { GestureSettingsManager.getInstance(context) }
    val soundMgr = remember { SoundEffectManager.getInstance(context) }

    val latestOnPrev by rememberUpdatedState(onPrev)
    val latestOnNext by rememberUpdatedState(onNext)
    val latestOnCashChanged by rememberUpdatedState(onCashChanged)

    var totalDragX by remember(item.customer.id) { mutableFloatStateOf(0f) }

    // Accurate Invariant Accounting (includes both Cash & Online/UPI)
    val milkVal = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters
    val rateVal = item.applicableRate
    val todayBillVal = CalculationEngine.round2(milkVal * rateVal)
    val existingPbs = if (item.prevDue > 0) item.prevDue else 0.0
    val existingAdvance = if (item.prevDue < 0) -item.prevDue else 0.0
    val totalRequiredVal = CalculationEngine.round2(todayBillVal + existingPbs)
    val cashReceivedVal = item.currentCashInput.toDoubleOrNull() ?: 0.0
    val onlineReceivedVal = item.currentOnlineInput.toDoubleOrNull() ?: 0.0
    val totalPaidNow = CalculationEngine.round2(cashReceivedVal + onlineReceivedVal)
    val netBalance = CalculationEngine.round2(totalRequiredVal - (totalPaidNow + existingAdvance))
    val remainingDueVal = if (netBalance > 0) netBalance else 0.0
    val advanceRemainingVal = if (netBalance < 0) CalculationEngine.round2(-netBalance) else 0.0
    val exactPayableAmt = (totalRequiredVal - existingAdvance).coerceAtLeast(0.0)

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
            // Horizontal-only swipe: zero conflict with vertical card scrolling!
            .pointerInput(item.customer.id) {
                detectHorizontalDragGestures(
                    onDragStart = { totalDragX = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        totalDragX += dragAmount
                        if (kotlin.math.abs(totalDragX) > 24f) {
                            change.consume()
                        }
                    },
                    onDragEnd = {
                        if (!gestureManager.isMasterGestureEnabled) return@detectHorizontalDragGestures
                        val threshold = gestureManager.sensitivityThresholdPx
                        if (kotlin.math.abs(totalDragX) > threshold) {
                            if (totalDragX < 0) {
                                if (gestureManager.isSwipeLeftPrevEnabled) {
                                    if (gestureManager.isGestureHapticEnabled) soundMgr.vibrate(30)
                                    if (gestureManager.isGestureSoundEnabled) soundMgr.play(SoundEvent.NEXT_CUSTOMER)
                                    latestOnNext()
                                }
                            } else {
                                if (gestureManager.isSwipeRightNextEnabled) {
                                    if (gestureManager.isGestureHapticEnabled) soundMgr.vibrate(30)
                                    if (gestureManager.isGestureSoundEnabled) soundMgr.play(SoundEvent.PREV_CUSTOMER)
                                    latestOnPrev()
                                }
                            }
                        }
                    }
                )
            }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            border = BorderStroke(1.5.dp, colorScheme.outlineVariant),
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
                        color = colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPrev()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "पिछला", tint = colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("पिछला", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCustomerNumberClicked()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ग्राहक ${currentIndex + 1} / $totalCount",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(Icons.Default.ExpandMore, contentDescription = "सूची", tint = colorScheme.primary, modifier = Modifier.size(14.dp))
                            }
                        }

                        if (item.isDone || item.isNaga) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                modifier = Modifier.clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onUndoClicked()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Undo, contentDescription = "Undo", tint = Color(0xFFB45309), modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Undo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onNext()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("अगला", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(Icons.Default.ChevronRight, contentDescription = "अगला", tint = colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // 1. CUSTOMER HEADER ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primaryContainer)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCustomerNumberClicked()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${item.routeIndex + 1}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.customer.name,
                                fontSize = 17.5.sp,
                                fontWeight = FontWeight.Black,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when {
                                    item.isDone -> Color(0xFFDCFCE7)
                                    item.isNaga -> Color(0xFFFEE2E2)
                                    else -> Color(0xFFFEF3C7)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        item.isDone -> Color(0xFF86EFAC)
                                        item.isNaga -> Color(0xFFFCA5A5)
                                        else -> Color(0xFFFCD34D)
                                    }
                                )
                            ) {
                                Text(
                                    text = when {
                                        item.isDone -> "✓ DONE"
                                        item.isNaga -> "✕ नागा"
                                        else -> "बाकी"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = when {
                                        item.isDone -> Color(0xFF15803D)
                                        item.isNaga -> Color(0xFFDC2626)
                                        else -> Color(0xFFB45309)
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "ID: #${item.customer.id} • ${item.customer.mohalla}${if (item.customer.landmark.isNotBlank()) " • ${item.customer.landmark}" else ""}",
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (item.customer.phone.isNotBlank()) {
                        IconButton(onClick = onCallClicked, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onKhataClicked, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.History, contentDescription = "Khata", tint = colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onAiNoteClicked, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Mic, contentDescription = "AI Note", tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoreClicked, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                    }
                }

                // 7-DAY AI MINI PATTERN STRIP + PAYMENT RISK BADGE + NOTES BADGE
                if (item.weeklyHistory.isNotEmpty() || item.paymentRiskAlert != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item.weeklyHistory.forEach { day ->
                                val bg = when {
                                    day.isNaga -> Color(0xFFFEE2E2)
                                    day.hasRecord && day.liters > 0 -> Color(0xFFDCFCE7)
                                    else -> colorScheme.surfaceVariant
                                }
                                val txtColor = when {
                                    day.isNaga -> Color(0xFFDC2626)
                                    day.hasRecord && day.liters > 0 -> Color(0xFF15803D)
                                    else -> colorScheme.onSurfaceVariant
                                }
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = bg
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(day.dayLabel.take(1), fontSize = 8.sp, color = txtColor, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (day.isNaga) "✕" else if (day.hasRecord) "%.1f".format(Locale.US, day.liters).removeSuffix(".0") else "-",
                                            fontSize = 8.5.sp,
                                            color = txtColor,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (item.notesCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { onNotesClicked() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.EditNote, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(12.dp))
                                        Text("${item.notesCount}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                                    }
                                }
                            }
                            if (item.paymentRiskAlert != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (item.isHighPaymentRisk) Color(0xFFFEE2E2) else Color(0xFFFEF3C7),
                                    border = BorderStroke(0.5.dp, if (item.isHighPaymentRisk) Color(0xFFFCA5A5) else Color(0xFFFCD34D))
                                ) {
                                    Text(
                                        text = item.paymentRiskAlert,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isHighPaymentRisk) Color(0xFFB91C1C) else Color(0xFF92400E),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // PINNED NOTE
                if (item.pinnedNote != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(0.5.dp, Color(0xFFF59E0B)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAiNoteClicked() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📌 ${item.pinnedNote}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF92400E), modifier = Modifier.weight(1f))
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF92400E), modifier = Modifier.size(12.dp))
                        }
                    }
                }

                // YESTERDAY SUMMARY + NOTES CHIP
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.yesterdayWasNaga) {
                        Text("कल: नागा (0L)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    } else if (item.yesterdayDeliveredLiters != null && item.yesterdayDeliveredLiters > 0.0) {
                        Text(
                            "कल: ${item.yesterdayDeliveredLiters}L • बिल ₹%.0f • जमा ₹%.0f".format(
                                item.yesterdayBill ?: 0.0,
                                item.yesterdayPaidCash ?: 0.0
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text("कल: 0L", fontSize = 11.sp, color = colorScheme.onSurfaceVariant)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { onNotesClicked() }
                        ) {
                            Text("📝 नोट्स", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                        if (item.pinnedNote == null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFEF3C7),
                                modifier = Modifier.clickable { onAiNoteClicked() }
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Mic, contentDescription = null, tint = Color(0xFF92400E), modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("AI नोट", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                }
                            }
                        }
                    }
                }

                // ALTERNATE DAY NOTICE + 1-TAP ALTERNATE OFF BUTTON
                if (item.isAlternateOff && !item.isDone && !item.isNaga) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🔵 अल्टरनेट ऑफ़ दिन",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E40AF)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF2563EB),
                                modifier = Modifier.clickable { onAlternateClicked() }
                            ) {
                                Text("आज अवकाश ✓", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))
                HorizontalDivider(color = colorScheme.outlineVariant, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(5.dp))

                // 2. RATE PRESETS SELECTOR (1-Tap: ₹70, ₹65, ₹60, Custom)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("रेट:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant)
                    RatePresets.forEach { rPreset ->
                        val isSel = item.applicableRate == rPreset
                        FilterChip(
                            selected = isSel,
                            onClick = { onRateSelected(rPreset) },
                            label = { Text("₹%.0f".format(rPreset), fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF15803D),
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(30.dp)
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
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(30.dp)
                    )
                }

                // AI Smart Liters / Routine Predictor
                val suggestedLiters: Double? = when {
                    item.suggestedMilkFromCash != null && item.suggestedMilkFromCash > 0 -> item.suggestedMilkFromCash
                    item.smartRoutineSuggestedLiters != null && item.smartRoutineSuggestedLiters != milkVal -> item.smartRoutineSuggestedLiters
                    item.yesterdayDeliveredLiters != null && item.yesterdayDeliveredLiters > 0 && item.yesterdayDeliveredLiters != milkVal -> item.yesterdayDeliveredLiters
                    else -> null
                }

                if (suggestedLiters != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF3E8FF),
                        border = BorderStroke(0.5.dp, Color(0xFFC084FC)),
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuantityChanged("%.2f".format(Locale.US, suggestedLiters))
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = Color(0xFF7E22CE), modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "✨ AI सुझाव: %.2fL लागू करें".format(Locale.US, suggestedLiters),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7E22CE)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 3. MAIN MILK QUANTITY DISPLAY & INPUT
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = item.currentMilkInput,
                        onValueChange = onQuantityChanged,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        prefix = { Text("🥛 ", fontSize = 15.sp) },
                        suffix = { Text("L", fontWeight = FontWeight.Black, color = colorScheme.primary, fontSize = 17.sp) },
                        textStyle = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Black, color = colorScheme.onSurface, textAlign = TextAlign.Center),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    )

                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuantityChanged("%.2f".format(Locale.US, item.customer.defaultLiters))
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("डिफ़ॉल्ट", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                            Text("%.1fL".format(Locale.US, item.customer.defaultLiters), fontSize = 12.sp, fontWeight = FontWeight.Black, color = colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 3.1 DUAL-COLUMN +/- MATRIX
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MinusSteps.forEach { (stepQty, stepLabel) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFFF1F2),
                                border = BorderStroke(1.2.dp, Color(0xFFFECDD3)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val nextVal = (milkVal - stepQty).coerceAtLeast(0.0)
                                        onQuantityChanged("%.2f".format(Locale.US, nextVal))
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(stepLabel, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBE123C))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PlusSteps.forEach { (stepQty, stepLabel) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF0FDF4),
                                border = BorderStroke(1.2.dp, Color(0xFFBBF7D0)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val nextVal = milkVal + stepQty
                                        onQuantityChanged("%.2f".format(Locale.US, nextVal))
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(stepLabel, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                // 4. ACCOUNTING GRID (4 Distinct Boxes)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AccountingBox(
                        title = "आज बिल",
                        amount = todayBillVal,
                        bg = Color(0xFFEFF6FF),
                        border = Color(0xFFBFDBFE),
                        textColor = Color(0xFF1E40AF),
                        onClick = onBillEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                    AccountingBox(
                        title = "पुराना PBS",
                        amount = existingPbs,
                        bg = if (existingPbs > 0) Color(0xFFFFF7ED) else colorScheme.surfaceVariant,
                        border = if (existingPbs > 0) Color(0xFFFED7AA) else colorScheme.outlineVariant,
                        textColor = if (existingPbs > 0) Color(0xFFC2410C) else colorScheme.onSurfaceVariant,
                        onClick = onPbsEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                    AccountingBox(
                        title = "कुल देय",
                        amount = totalRequiredVal,
                        bg = Color(0xFFF8FAFC),
                        border = Color(0xFFCBD5E1),
                        textColor = Color(0xFF0F172A),
                        onClick = onDueEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                    AccountingBox(
                        title = "एडवांस",
                        amount = existingAdvance,
                        bg = if (existingAdvance > 0) Color(0xFFF0FDF4) else colorScheme.surfaceVariant,
                        border = if (existingAdvance > 0) Color(0xFFBBF7D0) else colorScheme.outlineVariant,
                        textColor = if (existingAdvance > 0) Color(0xFF15803D) else colorScheme.onSurfaceVariant,
                        onClick = onAdvanceEditClicked,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (item.prevDue > 500) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPoliteReminderClicked() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    "💡 विनम्र तकादा (पिछला बकाया ₹%.0f)".format(item.prevDue),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                            }
                            Text("तकादा ➔", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                // 5. REAL SPLIT CASH + ONLINE/UPI PAYMENT INPUTS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = item.currentCashInput,
                        onValueChange = onCashChanged,
                        placeholder = { Text("0", fontSize = 14.sp, color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                        label = { Text("💵 नकद (₹)", fontSize = 10.sp) },
                        singleLine = true,
                        trailingIcon = {
                            if (item.currentCashInput.isNotBlank()) {
                                IconButton(onClick = { onCashChanged("") }, modifier = Modifier.size(20.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear Cash", modifier = Modifier.size(14.dp))
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF15803D)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                    )

                    OutlinedTextField(
                        value = item.currentOnlineInput,
                        onValueChange = onOnlineCashChanged,
                        placeholder = { Text("0", fontSize = 14.sp, color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                        label = { Text("📲 UPI/ऑनलाइन", fontSize = 10.sp) },
                        singleLine = true,
                        trailingIcon = {
                            if (item.currentOnlineInput.isNotBlank()) {
                                IconButton(onClick = { onOnlineCashChanged("") }, modifier = Modifier.size(20.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear Online", modifier = Modifier.size(14.dp))
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF1D4ED8)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                    )

                    // [⚡ चुकता]
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFDCFCE7),
                        border = BorderStroke(1.5.dp, Color(0xFF22C55E)),
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOnlineCashChanged("")
                                onCashChanged("%.0f".format(Locale.US, exactPayableAmt))
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("⚡ चुकता", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            Text("₹${exactPayableAmt.toInt()}", fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = Color(0xFF15803D))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Quick Cash Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CashPresets.forEach { pVal ->
                        val isCurrentVal = item.currentCashInput == pVal
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCurrentVal) Color(0xFF15803D) else colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, if (isCurrentVal) Color(0xFF15803D) else colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCashChanged(pVal)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "₹$pVal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrentVal) Color.White else colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Dynamic UPI QR, 50/50 Split Pay, and 100% UPI Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF3E8FF),
                        border = BorderStroke(1.dp, Color(0xFFD8B4FE)),
                        modifier = Modifier
                            .weight(1f)
                            .height(31.dp)
                            .clickable { onQrClicked() }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.QrCode, contentDescription = null, tint = Color(0xFF7E22CE), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("UPI QR", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7E22CE))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(31.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSplitHalfClicked(todayBillVal)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("💵 50% + 📲 50% UPI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF))
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFDBEAFE),
                        border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                        modifier = Modifier
                            .weight(1f)
                            .height(31.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onFullOnlineClicked(exactPayableAmt)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("📲 पूरा UPI", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                        }
                    }
                }

                // 6. NET STATUS SUMMARY
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        advanceRemainingVal > 0 -> Color(0xFFF0FDF4)
                        remainingDueVal > 0 -> Color(0xFFFEF2F2)
                        else -> Color(0xFFF8FAFC)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (advanceRemainingVal > 0) {
                            Text("बचा एडवांस: ₹%.0f (अगले बिल में जमा)".format(advanceRemainingVal), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        } else if (remainingDueVal > 0) {
                            Text("बाकी बकाया: ₹%.0f".format(remainingDueVal), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        } else {
                            Text("हिसाब बराबर ✓", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        }

                        if (item.suggestedMilkFromCash != null) {
                            Text(
                                "💡 जमा = %.2fL".format(item.suggestedMilkFromCash),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                modifier = Modifier.clickable { onUseSuggestedMilk(item.suggestedMilkFromCash) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 7. BIG ACTION BUTTONS ROW (Naga + Skip + Deliver + WhatsApp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (item.isNaga) Color(0xFFDC2626) else Color(0xFFFEE2E2),
                        border = BorderStroke(1.5.dp, if (item.isNaga) Color(0xFF991B1B) else Color(0xFFEF4444)),
                        modifier = Modifier
                            .weight(0.28f)
                            .height(52.dp)
                            .clickable { onNagaClicked() }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "नागा", tint = if (item.isNaga) Color.White else Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                            Text(if (item.isNaga) "नागा ✓" else "नागा", fontSize = 11.sp, fontWeight = FontWeight.Black, color = if (item.isNaga) Color.White else Color(0xFFB91C1C), maxLines = 1)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(0.28f)
                            .height(52.dp)
                            .clickable { onSkipClicked() }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = "बाद में", tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text("बाद में", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = onSaveClicked,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.44f)
                            .height(52.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (item.isDone) "SAVED ✓" else "डिलीवर ✓",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF25D366),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { onWhatsAppReceiptClicked() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Share, contentDescription = "WhatsApp Receipt", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                // 8. SAFE HORIZONTAL GESTURE HINT
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "👈 बायां स्वाइप: अगला | दायां स्वाइप: पिछला 👉 | 👆👆 डबल-टैप: चुकता",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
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
        border = BorderStroke(1.dp, border),
        modifier = modifier
            .height(58.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = textColor)
                Text("✎", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = textColor)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("₹%.0f".format(amount), fontSize = 14.5.sp, fontWeight = FontWeight.Black, color = textColor)
        }
    }
}
