package com.shahbuddindairy.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.ui.components.AppTopHeader
import com.shahbuddindairy.app.ui.components.EmptyState
import com.shahbuddindairy.app.ui.theme.DairyGreenDark
import com.shahbuddindairy.app.ui.theme.StatusAmber
import com.shahbuddindairy.app.ui.theme.StatusRed
import com.shahbuddindairy.app.whatsapp.WhatsAppReportManager
import java.util.Locale

private val ReportCanvasBg = Color(0xFFE2E8F0)
private val InkPrimary = Color(0xFF0F172A)
private val InkSecondary = Color(0xFF475569)
private val BorderCrisp = Color(0xFFCBD5E1)
private val GreenSolid = Color(0xFF15803D)
private val GreenSoft = Color(0xFFDCFCE7)
private val GreenBorder = Color(0xFF16A34A)
private val RedSolid = Color(0xFFB91C1C)
private val RedSoft = Color(0xFFFEE2E2)
private val RedBorder = Color(0xFFEF4444)
private val BlueSolid = Color(0xFF1D4ED8)
private val BlueSoft = Color(0xFFDBEAFE)
private val BlueBorder = Color(0xFF3B82F6)
private val AmberSolid = Color(0xFFB45309)
private val AmberSoft = Color(0xFFFEF3C7)
private val AmberBorder = Color(0xFFF59E0B)

@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel,
    onNavigateToCustomerKhata: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isGeneratingPdf by viewModel.isGeneratingPdf.collectAsState()
    val context = LocalContext.current

    var listFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var showWhatsAppDialog by remember { mutableStateOf(false) }
    var showSummaryAlerts by remember { mutableStateOf(false) }

    val cleanSubtitle = remember(uiState.selectedPeriod, uiState.selectedDate) {
        when (uiState.selectedPeriod) {
            ReportPeriod.DAILY -> "आज की रिपोर्ट • Daily Report"
            ReportPeriod.WEEKLY -> "पिछले 7 दिन • Weekly Report"
            ReportPeriod.MONTHLY -> "पिछले 30 दिन • Monthly Report"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReportCanvasBg)
    ) {
        AppTopHeader(
            title = "दैनिक रिपोर्ट",
            subtitle = cleanSubtitle
        )

        // PERIOD SELECTOR (DAILY / WEEKLY / MONTHLY)
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportPeriodTab(
                    label = "दैनिक (Daily)",
                    selected = uiState.selectedPeriod == ReportPeriod.DAILY,
                    onClick = { viewModel.onPeriodSelected(ReportPeriod.DAILY) },
                    modifier = Modifier.weight(1f)
                )
                ReportPeriodTab(
                    label = "7 दिन (Week)",
                    selected = uiState.selectedPeriod == ReportPeriod.WEEKLY,
                    onClick = { viewModel.onPeriodSelected(ReportPeriod.WEEKLY) },
                    modifier = Modifier.weight(1f)
                )
                ReportPeriodTab(
                    label = "30 दिन (Month)",
                    selected = uiState.selectedPeriod == ReportPeriod.MONTHLY,
                    onClick = { viewModel.onPeriodSelected(ReportPeriod.MONTHLY) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // SINGLE CLEAR DATE SELECTOR BAR (ONLY FOR DAILY)
        if (uiState.selectedPeriod == ReportPeriod.DAILY) {
            Surface(
                color = Color.White,
                border = BorderStroke(1.dp, BorderCrisp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, BorderCrisp),
                        modifier = Modifier.clickable { viewModel.onPrevDay() }
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "पिछला दिन",
                            tint = InkPrimary,
                            modifier = Modifier.padding(6.dp).size(20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GreenSoft)
                            .border(1.dp, GreenBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable { viewModel.onDateSelected(CalculationEngine.todayStr()) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Today, contentDescription = null, tint = GreenSolid, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = CalculationEngine.formatDateDisplay(uiState.selectedDate),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = InkPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, BorderCrisp),
                        modifier = Modifier.clickable { viewModel.onNextDay() }
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "अगला दिन",
                            tint = InkPrimary,
                            modifier = Modifier.padding(6.dp).size(20.dp)
                        )
                    }
                }
            }
        }

        val filteredRows = uiState.customerRows.filter { r ->
            val matchesFilter = when (listFilter) {
                "SERVED" -> r.isServed
                "NAGA" -> r.isNaga
                "ALTDAY" -> r.isAltDay
                "PENDING" -> !r.isServed && !r.isNaga && !r.isAltDay
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                r.customer.name.contains(searchQuery, ignoreCase = true) ||
                r.customer.id.toString() == searchQuery.trim() ||
                r.customer.mohalla.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. TREND STRIP (IF AVAILABLE)
            if (uiState.trendVsYesterdayPercent != null) {
                item {
                    val trend = uiState.trendVsYesterdayPercent!!
                    val isUp = trend >= 0
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isUp) GreenSoft else AmberSoft,
                        border = BorderStroke(1.2.dp, if (isUp) GreenBorder else AmberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isUp) "📈" else "📉", fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "कल की तुलना में ${if (isUp) "+$trend%" else "$trend%"} दूध (${CalculationEngine.formatLiters(uiState.totalSoldLiters)})",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            // 2. 2x2 BIG HERO KPI GRID (SUN-GUARD DAYLIGHT TYPOGRAPHY)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DaylightKpiCard(
                            title = "कुल दूध • Milk",
                            value = CalculationEngine.formatLiters(uiState.totalSoldLiters),
                            subtitle = "भैंस %.1fL • गाय %.1fL".format(Locale.US, uiState.buffaloLiters, uiState.cowLiters),
                            accentColor = BlueSolid,
                            containerColor = Color.White,
                            borderColor = BlueBorder.copy(alpha = 0.65f),
                            icon = Icons.Default.LocalDrink,
                            modifier = Modifier.weight(1f)
                        )
                        DaylightKpiCard(
                            title = "नकद जमा • Cash",
                            value = CalculationEngine.formatMoney(uiState.totalCashCollected),
                            subtitle = if (uiState.totalOnlineCollected > 0)
                                "ऑनलाइन: ${CalculationEngine.formatMoney(uiState.totalOnlineCollected)}"
                            else
                                "${uiState.cashReceiptsList.size} ग्राहकों से प्राप्त",
                            accentColor = GreenSolid,
                            containerColor = GreenSoft,
                            borderColor = GreenBorder,
                            icon = Icons.Default.Payments,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DaylightKpiCard(
                            title = "आज का बिल • Bill",
                            value = CalculationEngine.formatMoney(uiState.totalBill),
                            subtitle = "${uiState.servedCount} डिलीवर ग्राहकों का बिल",
                            accentColor = InkPrimary,
                            containerColor = Color.White,
                            borderColor = BorderCrisp,
                            icon = Icons.Default.ReceiptLong,
                            modifier = Modifier.weight(1f)
                        )
                        DaylightKpiCard(
                            title = "आज बाकी • Due",
                            value = CalculationEngine.formatMoney(uiState.pendingDue),
                            subtitle = "बाजार बकाया: ${CalculationEngine.formatMoney(uiState.totalMarketDue)}",
                            accentColor = if (uiState.pendingDue > 0) RedSolid else GreenSolid,
                            containerColor = Color.White,
                            borderColor = if (uiState.pendingDue > 0) RedBorder.copy(alpha = 0.7f) else BorderCrisp,
                            icon = Icons.Default.AccountBalanceWallet,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. 4 COLOR-CODED DELIVERY STATUS BOXES + MILK RATIO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.3.dp, BorderCrisp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "डिलीवरी स्थिति • Delivery Status",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = InkPrimary
                            )
                            Text(
                                text = "कुल ${uiState.customerRows.size} ग्राहक",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DeliveryCountBox("डिलीवर", uiState.servedCount, GreenSolid, GreenSoft, GreenBorder, Modifier.weight(1f))
                            DeliveryCountBox("नागा", uiState.nagaCount, RedSolid, RedSoft, RedBorder, Modifier.weight(1f))
                            DeliveryCountBox("अल्टरनेट", uiState.altDayCount, BlueSolid, BlueSoft, BlueBorder, Modifier.weight(1f))
                            DeliveryCountBox("बाकी", uiState.pendingCount, AmberSolid, AmberSoft, AmberBorder, Modifier.weight(1f))
                        }

                        // Milk Breakdown Progress Strip
                        val totalL = (uiState.buffaloLiters + uiState.cowLiters).coerceAtLeast(0.01)
                        val buffaloW = (uiState.buffaloLiters / totalL).toFloat().coerceIn(0.04f, 0.96f)
                        val cowW = 1f - buffaloW
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "भैंस: %.1f L".format(Locale.US, uiState.buffaloLiters),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GreenSolid
                                )
                                Text(
                                    text = "गाय: %.1f L".format(Locale.US, uiState.cowLiters),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AmberSolid
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(if (uiState.buffaloLiters > 0) buffaloW else 0.001f)
                                        .fillMaxHeight()
                                        .background(GreenSolid)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(if (uiState.cowLiters > 0) cowW else 0.001f)
                                        .fillMaxHeight()
                                        .background(AmberBorder)
                                )
                            }
                        }
                    }
                }
            }

            // 4. EXPORT PDF & WHATSAPP REPORT ACTION CARDS
            item {
                val ownerPhone = WhatsAppReportManager.getOwnerReportPhone(context)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !isGeneratingPdf) { viewModel.exportDailyPdf(context) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, GreenSolid)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = GreenSolid)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GreenSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GreenSolid, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isGeneratingPdf) "PDF बन रहा..." else "PDF बनाएं",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp,
                                    color = GreenSolid
                                )
                                Text(
                                    text = "3-पेज रिपोर्ट",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1.15f)
                            .clickable { showWhatsAppDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = GreenSolid),
                        border = BorderStroke(1.5.dp, Color(0xFF14532D))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "WhatsApp भेजें",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "मालिक ($ownerPhone)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 5. COLLAPSIBLE SMART SUMMARY & ALERTS BAR
            if (uiState.factualAlerts.isNotEmpty() || uiState.factualObservations.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .clickable { showSummaryAlerts = !showSummaryAlerts },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.2.dp, if (uiState.factualAlerts.isNotEmpty()) AmberBorder else BorderCrisp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (uiState.factualAlerts.isNotEmpty()) "⚠️" else "💡", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (showSummaryAlerts) "सारांश व अलर्ट छुपाएं" else "सारांश व अलर्ट देखें (${uiState.factualAlerts.size + uiState.factualObservations.size})",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkPrimary
                                    )
                                }
                                Icon(
                                    imageVector = if (showSummaryAlerts) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = InkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            AnimatedVisibility(visible = showSummaryAlerts) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    HorizontalDivider(color = BorderCrisp)
                                    if (uiState.factualAlerts.isNotEmpty()) {
                                        Text(
                                            text = "ज़रूरी अलर्ट • Alerts",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = RedSolid
                                        )
                                        uiState.factualAlerts.forEach { alert ->
                                            Text(
                                                text = "• ${formatHindiInsight(alert)}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = InkPrimary
                                            )
                                        }
                                    }
                                    if (uiState.factualObservations.isNotEmpty()) {
                                        if (uiState.factualAlerts.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                        Text(
                                            text = "आज का सारांश • Summary",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = GreenSolid
                                        )
                                        uiState.factualObservations.forEach { obs ->
                                            Text(
                                                text = "• ${formatHindiInsight(obs)}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. FULL-WIDTH DAYLIGHT SEARCH BAR
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "नाम, #ID या मोहल्ला से खोजें...",
                            fontSize = 13.5.sp,
                            color = InkSecondary
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(20.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "साफ़ करें", tint = RedSolid, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = GreenSolid,
                        unfocusedBorderColor = BorderCrisp,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 7. 2-ROW FILTER BUTTONS GRID (ZERO EDGE CUTOFF)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReportFilterPill(
                            label = "सभी (${uiState.customerRows.size})",
                            selected = listFilter == "ALL",
                            selectedColor = InkPrimary,
                            onClick = { listFilter = "ALL" },
                            modifier = Modifier.weight(1f)
                        )
                        ReportFilterPill(
                            label = "डिलीवर (${uiState.servedCount})",
                            selected = listFilter == "SERVED",
                            selectedColor = GreenSolid,
                            onClick = { listFilter = "SERVED" },
                            modifier = Modifier.weight(1f)
                        )
                        ReportFilterPill(
                            label = "नागा (${uiState.nagaCount})",
                            selected = listFilter == "NAGA",
                            selectedColor = RedSolid,
                            onClick = { listFilter = "NAGA" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReportFilterPill(
                            label = "अल्टरनेट (${uiState.altDayCount})",
                            selected = listFilter == "ALTDAY",
                            selectedColor = BlueSolid,
                            onClick = { listFilter = "ALTDAY" },
                            modifier = Modifier.weight(1f)
                        )
                        ReportFilterPill(
                            label = "बाकी (${uiState.pendingCount})",
                            selected = listFilter == "PENDING",
                            selectedColor = AmberSolid,
                            onClick = { listFilter = "PENDING" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 8. SECTION HEADER
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ग्राहक सूची • Customer Deliveries (${filteredRows.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = InkPrimary
                    )
                    Text(
                        text = "खोलने के लिए टैप करें",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary
                    )
                }
            }

            // 9. CUSTOMER CARDS
            if (filteredRows.isEmpty()) {
                item {
                    EmptyState(
                        title = "कोई ग्राहक नहीं मिला",
                        message = if (searchQuery.isNotBlank()) "'$searchQuery' के लिए कोई रिकॉर्ड नहीं मिला।" else "इस फ़िल्टर में कोई ग्राहक नहीं है।"
                    )
                }
            } else {
                items(filteredRows, key = { it.customer.id }) { row ->
                    DailyReportRowCard(
                        row = row,
                        onClick = { onNavigateToCustomerKhata(row.customer.id) }
                    )
                }
            }
        }
    }

    // PDF RESULT DIALOG
    uiState.pdfResult?.let { res ->
        AlertDialog(
            onDismissRequest = { viewModel.clearPdfResult() },
            containerColor = Color.White,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = if (res.success) GreenSolid else RedSolid,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (res.success) "3-पेज PDF तैयार है ✓" else "PDF त्रुटि",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = InkPrimary
                    )
                }
            },
            text = {
                Column {
                    Text(
                        text = if (res.success) "शाहबुद्दीन डेयरी की दैनिक रिपोर्ट PDF सफलतापूर्वक बन गई है।" else res.message,
                        fontSize = 13.sp,
                        color = InkPrimary
                    )
                    if (res.success && res.file != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, BorderCrisp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("📄 फ़ाइल: ${res.file.name}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = InkPrimary)
                                Text("📊 साइज़: ${(res.file.length() / 1024).coerceAtLeast(1)} KB", fontSize = 11.sp, color = InkSecondary)
                                Text("📑 सामग्री: डैशबोर्ड • डिलीवरी • खाता सारांश", fontSize = 11.sp, color = InkSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (res.success && res.uri != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(res.uri, "application/pdf")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(viewIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "PDF खोलने वाला ऐप नहीं मिला: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("खोलें", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                try {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, res.uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        val ownerPhone = WhatsAppReportManager.getOwnerReportPhone(context)
                                        putExtra(Intent.EXTRA_TEXT, "🥛 शाहबुद्दीन डेयरी — दैनिक रिपोर्ट (${uiState.selectedDate})\nमो०: $ownerPhone")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "PDF शेयर करें"))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "शेयर नहीं हो सका: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenSolid),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("शेयर करें", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearPdfResult() }) {
                    Text("बंद करें", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(14.dp)
        )
    }

    // WHATSAPP SALES REPORT DIALOG
    if (showWhatsAppDialog) {
        val reportText = remember(uiState) { viewModel.generateWhatsAppReportText(uiState) }
        AlertDialog(
            onDismissRequest = { showWhatsAppDialog = false },
            containerColor = Color.White,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = GreenSolid, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WhatsApp दैनिक रिपोर्ट", fontWeight = FontWeight.Black, fontSize = 16.sp, color = InkPrimary)
                }
            },
            text = {
                Column {
                    Text(
                        text = "रिपोर्ट प्रीव्यू (Preview):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                            .border(1.2.dp, BorderCrisp, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = reportText,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = InkPrimary
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Daily Sales Report", reportText)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "रिपोर्ट कॉपी हो गई ✓", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("कॉपी", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val ownerPhone = WhatsAppReportManager.getOwnerReportPhone(context)
                            WhatsAppReportManager.launchWhatsApp(context, ownerPhone, reportText)
                            showWhatsAppDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenSolid),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp भेजें", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showWhatsAppDialog = false }) {
                    Text("बंद करें", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@Composable
private fun ReportPeriodTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) GreenSolid else Color(0xFFF8FAFC),
        border = BorderStroke(1.2.dp, if (selected) GreenSolid else BorderCrisp),
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = if (selected) Color.White else InkPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun DaylightKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.4.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = title,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DeliveryCountBox(
    label: String,
    count: Int,
    textColor: Color,
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = textColor
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ReportFilterPill(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) selectedColor else Color.White,
        border = BorderStroke(1.2.dp, if (selected) selectedColor else BorderCrisp),
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else InkPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        )
    }
}

private fun formatHindiInsight(raw: String): String {
    return when {
        raw.contains("marked Naga", ignoreCase = true) ->
            raw.replace("customers marked Naga (नागा) today", "ग्राहकों ने आज नागा किया")
        raw.contains("Pending route balance today:", ignoreCase = true) ->
            raw.replace("Pending route balance today:", "आज का बाकी हिसाब:")
        raw.contains("Local database backup has not been created yet", ignoreCase = true) ->
            "अभी तक लोकल बैकअप नहीं बनाया गया है"
        raw.contains("customer deliveries remain pending today", ignoreCase = true) ->
            raw.replace("customer deliveries remain pending today", "ग्राहकों की डिलीवरी अभी बाकी है")
        raw.contains("Route ", ignoreCase = true) && raw.contains("completed", ignoreCase = true) ->
            raw.replace("Route ", "रूट ").replace("completed", "पूरा हुआ").replace("delivered", "डिलीवर")
        raw.contains("Total collection volume:", ignoreCase = true) ->
            raw.replace("Total collection volume:", "आज का कुल बिल:").replace("Collected:", "नकद मिला:")
        raw.contains("pinned customer notes active", ignoreCase = true) ->
            raw.replace("pinned customer notes active", "ग्राहक नोट्स पिन किए हुए हैं")
        else -> raw
    }
}

@Composable
fun DailyReportRowCard(
    row: DailyCustomerReportRow,
    onClick: () -> Unit
) {
    val badgeBg: Color
    val badgeBorder: Color
    val badgeTextColor: Color
    when {
        row.isServed -> {
            badgeBg = GreenSoft
            badgeBorder = GreenBorder
            badgeTextColor = GreenSolid
        }
        row.isNaga -> {
            badgeBg = RedSoft
            badgeBorder = RedBorder
            badgeTextColor = RedSolid
        }
        row.isAltDay -> {
            badgeBg = BlueSoft
            badgeBorder = BlueBorder
            badgeTextColor = BlueSolid
        }
        else -> {
            badgeBg = AmberSoft
            badgeBorder = AmberBorder
            badgeTextColor = AmberSolid
        }
    }

    val isCow = row.customer.milkType.equals("cow", ignoreCase = true) || row.customer.milkType.contains("गाय")
    val milkLabel = if (isCow) "गाय" else "भैंस"
    val billMode = if (row.customer.billingType == "daily_cash") "Cash" else "Monthly"
    val mohallaText = row.customer.mohalla.ifBlank { "बरेली" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.3.dp, if (row.isNaga) RedBorder.copy(alpha = 0.55f) else BorderCrisp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // LINE 1: Bada Rounded Square #ID Badge + Full-Width Customer Name + Mohalla/Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg)
                        .border(1.2.dp, badgeBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#${row.customer.id}",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.5.sp,
                        color = badgeTextColor
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = row.customer.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$mohallaText • $milkLabel ₹%.0f/L ($billMode)".format(Locale.US, row.rate),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (row.deliveryTime.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(0.8.dp, BorderCrisp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = row.deliveryTime,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // LINE 2: Distinct Color-Coded Pills for Milk/Status, Cash Collected, & Due/Advance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    row.isServed -> {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = BlueSoft,
                            border = BorderStroke(1.dp, BlueBorder.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "%.2f L • ₹%.0f".format(Locale.US, row.liters, row.bill),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Black,
                                color = BlueSolid,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    row.isNaga -> {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = RedSoft,
                            border = BorderStroke(1.dp, RedBorder)
                        ) {
                            Text(
                                text = "नागा • NAAGA",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = RedSolid,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    row.isAltDay -> {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = BlueSoft,
                            border = BorderStroke(1.dp, BlueBorder)
                        ) {
                            Text(
                                text = "अल्टरनेट • आज बंद",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = BlueSolid,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = AmberSoft,
                            border = BorderStroke(1.dp, AmberBorder)
                        ) {
                            Text(
                                text = "बाकी • PENDING",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = AmberSolid,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (row.cashPaid > 0) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = GreenSoft,
                        border = BorderStroke(1.dp, GreenBorder)
                    ) {
                        Text(
                            text = "नकद ₹%.0f".format(Locale.US, row.cashPaid),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = GreenSolid,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (row.netBalance > 0) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = RedSoft,
                        border = BorderStroke(1.dp, RedBorder.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = "बकाया ₹%.0f".format(Locale.US, row.netBalance),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = RedSolid,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (row.netBalance < 0) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = GreenSoft,
                        border = BorderStroke(1.dp, GreenBorder)
                    ) {
                        Text(
                            text = "एडवांस ₹%.0f".format(Locale.US, -row.netBalance),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = GreenSolid,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (row.isServed) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, BorderCrisp)
                    ) {
                        Text(
                            text = "चुकता ✓",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenSolid,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
