package com.shahbuddindairy.app.ui.screens.runner

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.shahbuddindairy.app.domain.CalculationEngine
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val CalInk = Color(0xFF0F172A)
private val CalMuted = Color(0xFF475569)
private val CalBorder = Color(0xFFCBD5E1)
private val CalEmerald = Color(0xFF15803D)

private val WeekDayLabels = listOf("सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि", "रवि")
private val MonthShortLabels = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

@Composable
fun RunnerMonthCalendarDialog(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isoFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val todayDate = remember {
        try {
            LocalDate.parse(CalculationEngine.todayStr().take(10), isoFmt)
        } catch (_: Exception) {
            LocalDate.now()
        }
    }
    val initialSelected = remember(selectedDate) {
        try {
            LocalDate.parse(selectedDate.take(10), isoFmt)
        } catch (_: Exception) {
            todayDate
        }
    }

    var displayedMonth by remember { mutableStateOf(YearMonth.from(initialSelected)) }
    var isMonthPickerMode by remember { mutableStateOf(false) }
    var pickerYear by remember { mutableIntStateOf(displayedMonth.year) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, CalBorder),
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Dialog Title Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = CalEmerald, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "तारीख़ चुनें (कैलेंडर)",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Black,
                            color = CalInk
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFDCFCE7),
                            border = BorderStroke(1.dp, CalEmerald),
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDateSelected(todayDate.format(isoFmt))
                                onDismiss()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Today, contentDescription = null, tint = CalEmerald, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("आज", fontSize = 11.sp, fontWeight = FontWeight.Black, color = CalEmerald)
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = CalMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Month / Year Header + Mode Toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, CalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isMonthPickerMode) {
                                    pickerYear -= 1
                                } else {
                                    displayedMonth = displayedMonth.minusMonths(1)
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", tint = CalInk)
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isMonthPickerMode) CalEmerald else Color.White,
                            border = BorderStroke(1.dp, if (isMonthPickerMode) CalEmerald else CalBorder),
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickerYear = displayedMonth.year
                                isMonthPickerMode = !isMonthPickerMode
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val monthLabel = if (isMonthPickerMode) {
                                    "$pickerYear (महीना चुनें)"
                                } else {
                                    "${displayedMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${displayedMonth.year}"
                                }
                                Text(
                                    text = monthLabel,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isMonthPickerMode) Color.White else CalInk
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = if (isMonthPickerMode) Color.White else CalEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isMonthPickerMode) {
                                    pickerYear += 1
                                } else {
                                    displayedMonth = displayedMonth.plusMonths(1)
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = CalInk)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedContent(targetState = isMonthPickerMode, label = "calMode") { monthMode ->
                    if (monthMode) {
                        // 12-Month Grid Picker
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (row in 0 until 4) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (col in 0 until 3) {
                                        val mIdx = row * 3 + col + 1
                                        val ym = YearMonth.of(pickerYear, mIdx)
                                        val isCurrentDisplayed = ym == displayedMonth
                                        val isTodayMonth = ym == YearMonth.from(todayDate)
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = when {
                                                isCurrentDisplayed -> CalEmerald
                                                isTodayMonth -> Color(0xFFDCFCE7)
                                                else -> Color(0xFFF8FAFC)
                                            },
                                            border = BorderStroke(
                                                1.2.dp,
                                                if (isCurrentDisplayed || isTodayMonth) CalEmerald else CalBorder
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    displayedMonth = ym
                                                    isMonthPickerMode = false
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = MonthShortLabels[mIdx - 1],
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isCurrentDisplayed) Color.White else CalInk
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Day Grid for displayedMonth
                        Column {
                            // Weekday Header
                            Row(modifier = Modifier.fillMaxWidth()) {
                                WeekDayLabels.forEach { dayName ->
                                    Text(
                                        text = dayName,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CalMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            val firstOfMonth = displayedMonth.atDay(1)
                            val leadingEmpty = firstOfMonth.dayOfWeek.value - 1 // Monday = 0
                            val daysInMonth = displayedMonth.lengthOfMonth()
                            val totalCells = leadingEmpty + daysInMonth
                            val rows = (totalCells + 6) / 7

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (r in 0 until rows) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        for (c in 0 until 7) {
                                            val cellIndex = r * 7 + c
                                            val dayNum = cellIndex - leadingEmpty + 1
                                            if (dayNum in 1..daysInMonth) {
                                                val dateObj = displayedMonth.atDay(dayNum)
                                                val isSel = dateObj == initialSelected
                                                val isToday = dateObj == todayDate
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = when {
                                                        isSel -> CalEmerald
                                                        isToday -> Color(0xFFDBEAFE)
                                                        else -> Color(0xFFF8FAFC)
                                                    },
                                                    border = BorderStroke(
                                                        width = if (isSel || isToday) 1.5.dp else 1.dp,
                                                        color = when {
                                                            isSel -> CalEmerald
                                                            isToday -> Color(0xFF2563EB)
                                                            else -> Color(0xFFE2E8F0)
                                                        }
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .clickable {
                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            onDateSelected(dateObj.format(isoFmt))
                                                            onDismiss()
                                                        }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Text(
                                                                text = "$dayNum",
                                                                fontSize = 13.sp,
                                                                fontWeight = if (isSel || isToday) FontWeight.Black else FontWeight.Bold,
                                                                color = when {
                                                                    isSel -> Color.White
                                                                    isToday -> Color(0xFF1E3A8A)
                                                                    else -> CalInk
                                                                }
                                                            )
                                                            if (isToday && !isSel) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(4.dp)
                                                                        .clip(CircleShape)
                                                                        .background(Color(0xFF2563EB))
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
