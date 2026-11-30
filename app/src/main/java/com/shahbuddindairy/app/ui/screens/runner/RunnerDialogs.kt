package com.shahbuddindairy.app.ui.screens.runner

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.shahbuddindairy.app.ai.PrivateAiApiClient
import com.shahbuddindairy.app.ai.VoiceFeedbackManager
import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.pdf.PdfReportGenerator
import com.shahbuddindairy.app.receipt.ReceiptData
import com.shahbuddindairy.app.receipt.ReceiptImageGenerator
import com.shahbuddindairy.app.receipt.UpiQrGenerator
import com.shahbuddindairy.app.ui.screens.DailyCustomerCardItem
import com.shahbuddindairy.app.ui.screens.DailyTaskUiState
import com.shahbuddindairy.app.ui.screens.DailyTaskViewModel
import com.shahbuddindairy.app.ui.screens.PbsHistoryItem
import com.shahbuddindairy.app.ui.theme.StatusRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.util.Locale

@Composable
fun SmartMilkInventoryDialog(
    uiState: DailyTaskUiState,
    onDismiss: () -> Unit,
    onSaveOpening: (Double, Double) -> Unit
) {
    var editMode by remember { mutableStateOf(false) }
    var buffaloInput by remember { mutableStateOf(uiState.buffaloOpening.toString()) }
    var cowInput by remember { mutableStateOf(uiState.cowOpening.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("🥛 स्मार्ट दूध स्टॉक एवं कल की मांग", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.isAutoStockCalculated) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF0FDF4),
                        border = BorderStroke(1.2.dp, Color(0xFF16A34A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "🧠 30-दिन औसत (${uiState.autoStockSampleDays} दिन) + 2L बफ़र ऑटो-स्टॉक",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF15803D)
                            )
                            Text(
                                "आज कोई मैन्युअल स्टॉक नहीं भरा गया था, इसलिए पिछले 30 दिनों की डिलीवरी औसत के हिसाब से शुरुआती स्टॉक स्वतः तैयार हुआ है।",
                                fontSize = 11.sp,
                                color = Color(0xFF166534)
                            )
                        }
                    }
                }

                uiState.tomorrowDemand?.let { forecast ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF3E8FF),
                        border = BorderStroke(1.dp, Color(0xFFD8B4FE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("✨ कल की AI दूध मांग (Tomorrow Forecast)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B21A8))
                            Text(forecast.explanation, fontSize = 11.5.sp, color = Color(0xFF581C87))
                        }
                    }
                }

                if (uiState.isCanShortageWarning) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEE2E2),
                        border = BorderStroke(1.dp, Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("⚠️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "स्टॉक चेतावनी: शेष दूध कम है और ${uiState.pendingCount} ग्राहक अभी बाकी हैं!",
                                fontSize = 11.5.sp,
                                color = Color(0xFFB91C1C),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("भैंस का दूध (Buffalo Milk)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("शुरुआती (Opening):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${uiState.buffaloOpening} L", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("वितरित (Delivered):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${uiState.buffaloDelivered} L", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("शेष (Remaining):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${uiState.buffaloRemaining} L", fontSize = 13.sp, fontWeight = FontWeight.Black, color = if (uiState.buffaloRemaining < 5.0) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("गाय का दूध (Cow Milk)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFB45309))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("शुरुआती (Opening):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${uiState.cowOpening} L", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("वितरित (Delivered):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${uiState.cowDelivered} L", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("शेष (Remaining):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${uiState.cowRemaining} L", fontSize = 13.sp, fontWeight = FontWeight.Black, color = if (uiState.cowRemaining < 2.0) Color(0xFFDC2626) else Color(0xFFB45309))
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("दर अनुसार बिक्री (Rate Breakdown)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹70/L दर:", fontSize = 11.sp)
                            Text("${uiState.rate70Liters} L", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹65/L दर:", fontSize = 11.sp)
                            Text("${uiState.rate65Liters} L", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹60/L दर:", fontSize = 11.sp)
                            Text("${uiState.rate60Liters} L", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (uiState.rateOtherLiters > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("अन्य दरें:", fontSize = 11.sp)
                                Text("${uiState.rateOtherLiters} L", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (editMode) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("कैन स्टॉक सेट करें (Set Opening Cans)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            OutlinedTextField(
                                value = buffaloInput,
                                onValueChange = { buffaloInput = it },
                                label = { Text("भैंस का दूध (Liters)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cowInput,
                                onValueChange = { cowInput = it },
                                label = { Text("गाय का दूध (Liters)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val b = buffaloInput.toDoubleOrNull() ?: uiState.buffaloOpening
                                    val c = cowInput.toDoubleOrNull() ?: uiState.cowOpening
                                    onSaveOpening(b, c)
                                    editMode = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("स्टॉक सुरक्षित करें (Save)")
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { editMode = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("शुरुआती स्टॉक बदलें (Edit Opening)")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("बंद करें (OK)")
            }
        }
    )
}

@Composable
fun DailyClosingSummaryDialog(
    uiState: DailyTaskUiState,
    onDismiss: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onSharePdf: () -> Unit,
    onCallCustomer: (DailyCustomerCardItem) -> Unit = {},
    onWhatsAppCustomer: (DailyCustomerCardItem) -> Unit = {}
) {
    val totalCashCombined = CalculationEngine.round2(uiState.totalCashCollected + uiState.todaySeparateDuePayments)
    val totalCollected = CalculationEngine.round2(totalCashCombined + uiState.totalOnlineCollected)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("🌙 शाम का हिसाब व क्लोजिंग (Closing)", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF0F172A))
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFDBEAFE),
                    border = BorderStroke(1.2.dp, Color(0xFF2563EB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("तारीख: ${CalculationEngine.formatDateDisplay(uiState.selectedDate)}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF1E3A8A))
                        Text(
                            "ग्राहक: ${uiState.allActiveCustomers.size} | पूर्ण: ${uiState.completedCount} | नागा: ${uiState.nagaCount} | बाकी: ${uiState.pendingCount} | Alt ऑफ़: ${uiState.alternateOffCount}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E40AF)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("कुल दूध वितरण:", fontSize = 12.sp, color = Color(0xFF334155))
                            Text("${uiState.totalMilk} L", fontWeight = FontWeight.Black, fontSize = 13.sp, color = Color(0xFF1E3A8A))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("आज का कुल बिल:", fontSize = 12.sp, color = Color(0xFF334155))
                            Text(CalculationEngine.formatMoney(uiState.totalBill), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("डिलीवरी नकद (Milk Cash):", fontSize = 12.sp, color = Color(0xFF334155))
                            Text(CalculationEngine.formatMoney(uiState.totalCashCollected), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF15803D))
                        }
                        if (uiState.todaySeparateDuePayments > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("बकाया वसूली (Udhaari Rec.):", fontSize = 12.sp, color = Color(0xFF334155))
                                Text("+${CalculationEngine.formatMoney(uiState.todaySeparateDuePayments)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1D4ED8))
                            }
                        }
                        if (uiState.totalOnlineCollected > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ऑनलाइन वसूली (इतिहास):", fontSize = 12.sp, color = Color(0xFF334155))
                                Text(CalculationEngine.formatMoney(uiState.totalOnlineCollected), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1D4ED8))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("जेब में कुल नकद (Total Cash):", fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                            Text(CalculationEngine.formatMoney(totalCollected), fontWeight = FontWeight.Black, fontSize = 14.5.sp, color = Color(0xFF15803D))
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("कुल बाजार उधारी (Market Due):", fontSize = 12.sp, color = Color(0xFF334155))
                            Text(CalculationEngine.formatMoney(uiState.totalMarketDue), fontWeight = FontWeight.Black, fontSize = 13.sp, color = Color(0xFFB91C1C))
                        }
                        if (uiState.totalCustomerAdvance > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("कुल अग्रिम जमा (Advance):", fontSize = 12.sp, color = Color(0xFF334155))
                                Text(CalculationEngine.formatMoney(uiState.totalCustomerAdvance), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF15803D))
                            }
                        }
                    }
                }

                if (uiState.topPendingDueCustomers.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.2.dp, Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🔥 आज के टॉप ${uiState.topPendingDueCustomers.size} बड़े बकायेदार", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF991B1B))
                            uiState.topPendingDueCustomers.forEach { dueItem ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dueItem.customer.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), maxLines = 1)
                                        Text("बकाया: ${CalculationEngine.formatMoney(dueItem.remainingDue)}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFB91C1C))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, Color(0xFF2563EB)),
                                            modifier = Modifier.clickable { onCallCustomer(dueItem) }
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = "कॉल", tint = Color(0xFF1D4ED8), modifier = Modifier.padding(6.dp).size(15.dp))
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFDCFCE7),
                                            border = BorderStroke(1.dp, Color(0xFF16A34A)),
                                            modifier = Modifier.clickable { onWhatsAppCustomer(dueItem) }
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = Color(0xFF15803D), modifier = Modifier.padding(6.dp).size(15.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onShareWhatsApp()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("मालिक को WhatsApp भेजें", fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = onSharePdf,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Daily Statement PDF शेयर करें")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("बंद करें") }
        }
    )
}

@Composable
fun QuickJumpKeypadDialog(
    cards: List<DailyCustomerCardItem>,
    onSelectCustomer: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var numberInput by remember { mutableStateOf("") }
    val colorScheme = MaterialTheme.colorScheme

    val enteredNumber = numberInput.toIntOrNull()
    val previewItem = if (enteredNumber != null && enteredNumber in 1..cards.size) cards[enteredNumber - 1] else null

    val mohallaGroups = remember(cards) {
        cards.groupBy { it.customer.mohalla.ifBlank { "सामान्य" } }
            .toSortedMap()
            .entries
            .toList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Customer पर Jump करें", fontSize = 16.5.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("नंबर से (Number)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colorScheme.primary, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("मोहल्ला से (Area)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colorScheme.primary, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (selectedTab == 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colorScheme.surfaceVariant,
                        border = BorderStroke(1.5.dp, colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (numberInput.isEmpty()) "नंबर दर्ज करें (1 - ${cards.size})" else "#$numberInput",
                                fontSize = if (numberInput.isEmpty()) 13.sp else 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (numberInput.isEmpty()) colorScheme.onSurfaceVariant else colorScheme.primary
                            )
                            if (numberInput.isNotEmpty()) {
                                IconButton(onClick = { numberInput = "" }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    val keys = remember { listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "GO") }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until 4) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (col in 0 until 3) {
                                    val key = keys[row * 3 + col]
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when (key) {
                                            "GO" -> Color(0xFF15803D)
                                            "⌫" -> colorScheme.surfaceContainerHighest
                                            else -> colorScheme.surfaceContainerHigh
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .clickable {
                                                when (key) {
                                                    "⌫" -> if (numberInput.isNotEmpty()) numberInput = numberInput.dropLast(1)
                                                    "GO" -> if (previewItem != null) {
                                                        onSelectCustomer(previewItem.customer.id)
                                                        onDismiss()
                                                    }
                                                    else -> if (numberInput.length < 3) numberInput += key
                                                }
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(key, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (key == "GO") Color.White else colorScheme.onSurface)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (previewItem != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                            modifier = Modifier.fillMaxWidth().clickable {
                                onSelectCustomer(previewItem.customer.id)
                                onDismiss()
                            }
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(8.dp).clip(CircleShape).background(
                                        when {
                                            previewItem.isDone -> Color(0xFF15803D)
                                            previewItem.isNaga -> Color(0xFFDC2626)
                                            else -> Color(0xFF2563EB)
                                        }
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("#${previewItem.routeIndex + 1} ${previewItem.customer.name}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                                    Text("${previewItem.customer.mohalla} • ${previewItem.customer.defaultLiters}L", fontSize = 11.5.sp, color = colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = {
                                        onSelectCustomer(previewItem.customer.id)
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    Text("JUMP", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(mohallaGroups, key = { it.key }) { (mohalla, mohallaCustomers) ->
                            val firstInMohalla = mohallaCustomers.firstOrNull()
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (firstInMohalla != null) {
                                        onSelectCustomer(firstInMohalla.customer.id)
                                        onDismiss()
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(mohalla, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    Text("${mohallaCustomers.size} ग्राहक", fontSize = 12.sp, color = colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun NagaReasonDialog(
    item: DailyCustomerCardItem,
    onSelectReason: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val reasons = remember {
        listOf(
            "दुकान/घर बंद" to "दुकान या घर बंद मिला",
            "आज दूध नहीं चाहिए" to "ग्राहक ने आज दूध मना किया",
            "बाहर गए हैं" to "ग्राहक शहर से बाहर हैं",
            "कल डबल लेंगे" to "आज नहीं, कल दोगुना दूध लेंगे",
            "सामान्य नागा" to ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("नागा (छुट्टी) का कारण चुनें", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                Text("#${item.routeIndex + 1} ${item.customer.name}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                reasons.forEach { (title, sub) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier.fillMaxWidth().clickable { onSelectReason(title) }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF991B1B))
                            if (sub.isNotBlank()) {
                                Text(sub, fontSize = 11.sp, color = Color(0xFFB91C1C).copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("रद्द करें") }
        }
    )
}

@Composable
fun RunnerGuidelineDialog(onDismiss: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("समझ गया (ठीक है) ✓", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HelpOutline, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("स्मार्ट रनर गाइड", fontSize = 17.sp, fontWeight = FontWeight.Black)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = colorScheme.surfaceContainerHigh, border = BorderStroke(1.dp, colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("👆 सुरक्षित टच जेस्चर", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• 👈 बायाँ स्वाइप: अगला ग्राहक (Next)", fontSize = 11.5.sp)
                        Text("• 👉 दायाँ स्वाइप: पिछला ग्राहक (Prev)", fontSize = 11.5.sp)
                        Text("• 👆👆 डबल-टैप: पूरा बिल नकद बॉक्स में भरें", fontSize = 11.5.sp)
                        Text("• ऊपर/नीचे स्क्रॉल से गलती से Deliver/Naaga नहीं होगा", fontSize = 11.sp, color = Color(0xFF15803D))
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFEFF6FF), border = BorderStroke(1.dp, Color(0xFFBFDBFE))) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("💵 तेज नकद एंट्री (+₹10..+₹500)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• ₹50 दो बार दबाएं = ₹100 अपने आप जुड़ जाएगा", fontSize = 11.5.sp, color = Color(0xFF1E3A8A))
                        Text("• -10 / +10 और ⚡ चुकता बटन से 1-टैप में पूरा हिसाब", fontSize = 11.5.sp, color = Color(0xFF1E3A8A))
                        Text("• 30-दिन औसत + 2L बफ़र से सुबह का स्टॉक ऑटो सेट होता है", fontSize = 11.5.sp, color = Color(0xFF1E3A8A))
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFF0FDF4), border = BorderStroke(1.dp, Color(0xFFBBF7D0))) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("🧠 100% ऑफ़लाइन स्मार्ट AI (0ms लोकल)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• 'बोलें' माइक पर बोलें: '2.5 लीटर', '100 नकद', 'चुकता', 'अगला', या 'रमेश 2 लीटर'", fontSize = 11.5.sp, color = Color(0xFF14532D))
                        Text("• 7-दिन के कैलेंडर बॉक्स पर टैप करके पिछला दूध 1-टैप में दोहराएं", fontSize = 11.5.sp, color = Color(0xFF14532D))
                    }
                }
            }
        }
    )
}

@Composable
fun CashCustomerDialog(
    onDismiss: () -> Unit,
    onSaveAndDeliver: (name: String, milkType: String, liters: Double, rate: Double, cash: Double) -> Unit
) {
    var name by remember { mutableStateOf("नकद ग्राहक") }
    var milkType by remember { mutableStateOf("भैंस") }
    var litersText by remember { mutableStateOf("1.0") }
    var rate by remember { mutableFloatStateOf(70f) }
    var customRateText by remember { mutableStateOf("") }
    var isCustomRate by remember { mutableStateOf(false) }

    val currentLiters = litersText.toDoubleOrNull() ?: 1.0
    val activeRate = if (isCustomRate) (customRateText.toDoubleOrNull() ?: rate.toDouble()) else rate.toDouble()
    val totalBill = CalculationEngine.round2(currentLiters * activeRate)
    var cashText by remember { mutableStateOf("") }

    LaunchedEffect(totalBill) {
        if (cashText.isBlank() || cashText == "0") {
            cashText = "%.0f".format(Locale.US, totalBill)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("नकद / गेस्ट ग्राहक डिलीवरी", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ग्राहक का नाम", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("भैंस", "गाय").forEach { type ->
                        val isSel = milkType == type
                        FilterChip(
                            selected = isSel,
                            onClick = { milkType = type },
                            label = { Text(type, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("दूध की मात्रा (लीटर)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = {
                            val curr = litersText.toDoubleOrNull() ?: 1.0
                            litersText = "%.2f".format(Locale.US, (curr - 0.5).coerceAtLeast(0.5))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) { Text("-0.5L", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }

                    OutlinedTextField(
                        value = litersText,
                        onValueChange = { litersText = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        suffix = { Text("L", fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            val curr = litersText.toDoubleOrNull() ?: 1.0
                            litersText = "%.2f".format(Locale.US, curr + 0.5)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) { Text("+0.5L", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
                }

                Text("रेट तय करें", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(70f, 65f, 60f).forEach { rPreset ->
                        val isSel = !isCustomRate && rate == rPreset
                        FilterChip(
                            selected = isSel,
                            onClick = { isCustomRate = false; rate = rPreset },
                            label = { Text("₹%.0f".format(rPreset), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF15803D), selectedLabelColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    FilterChip(
                        selected = isCustomRate,
                        onClick = { isCustomRate = true },
                        label = { Text("Custom", fontWeight = if (isCustomRate) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF0284C7), selectedLabelColor = Color.White),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                if (isCustomRate) {
                    OutlinedTextField(
                        value = customRateText,
                        onValueChange = { customRateText = it },
                        label = { Text("कस्टम रेट (₹/लीटर)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF), border = BorderStroke(1.dp, Color(0xFFBFDBFE)), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("कुल बिल:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF))
                        Text("₹%.0f".format(totalBill), fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E40AF))
                    }
                }

                OutlinedTextField(
                    value = cashText,
                    onValueChange = { cashText = it },
                    label = { Text("नकद प्राप्त (₹)", fontSize = 12.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cashPaid = cashText.toDoubleOrNull() ?: totalBill
                    onSaveAndDeliver(name.ifBlank { "नकद ग्राहक" }, milkType, currentLiters, activeRate, cashPaid)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                shape = RoundedCornerShape(8.dp)
            ) { Text("✓ तुरंत दें और जोड़ें", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun DairyCalculatorDialog(onDismiss: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    var litersText by remember { mutableStateOf("1.5") }
    var rateText by remember { mutableStateOf("60") }
    var cashText by remember { mutableStateOf("") }
    var prevDueText by remember { mutableStateOf("0") }

    val liters = litersText.toDoubleOrNull() ?: 0.0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val cash = cashText.toDoubleOrNull() ?: 0.0
    val prevDue = prevDueText.toDoubleOrNull() ?: 0.0

    val bill = CalculationEngine.round2(liters * rate)
    val totalReq = CalculationEngine.round2(bill + prevDue)
    val suggestedMilkFromCash = if (rate > 0 && cash > 0) CalculationEngine.round2(cash / rate) else null
    val net = CalculationEngine.round2(totalReq - cash)
    val remDue = if (net > 0) net else 0.0
    val advance = if (net < 0) CalculationEngine.round2(-net) else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Calculate, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Dairy Calculator", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = litersText, onValueChange = { litersText = it }, label = { Text("Milk (L)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rateText, onValueChange = { rateText = it }, label = { Text("Rate (₹/L)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = prevDueText, onValueChange = { prevDueText = it }, label = { Text("Prev Due (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = cashText, onValueChange = { cashText = it }, label = { Text("Cash Given (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Milk Bill:", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                            Text(CalculationEngine.formatMoney(bill), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Required (Bill + Prev):", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                            Text(CalculationEngine.formatMoney(totalReq), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        if (suggestedMilkFromCash != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { litersText = "%.2f".format(Locale.US, suggestedMilkFromCash) },
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Cash ₹%.0f → Suggested Milk:".format(cash), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = colorScheme.primary)
                                Text("%.2f L (Tap)".format(suggestedMilkFromCash), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
                            }
                        }
                        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (advance > 0) "Advance:" else "Remaining Due:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (advance > 0) colorScheme.primary else StatusRed)
                            Text(if (advance > 0) CalculationEngine.formatMoney(advance) else CalculationEngine.formatMoney(remDue), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (advance > 0) colorScheme.primary else StatusRed)
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss, shape = RoundedCornerShape(8.dp)) { Text("Done") } },
        shape = RoundedCornerShape(16.dp),
        containerColor = colorScheme.surface
    )
}

@Composable
fun CustomerNotesDialog(
    customerId: Long,
    customerName: String,
    viewModel: DailyTaskViewModel,
    onDismiss: () -> Unit
) {
    val notesFlow = remember(customerId) { viewModel.getNotesForCustomer(customerId) }
    val notes by notesFlow.collectAsState(initial = emptyList())
    var noteContent by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("General") }
    var isPinned by remember { mutableStateOf(false) }
    val categories = remember { listOf("General", "Delivery", "Payment", "Timing") }
    val colorScheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Customer Notes (टिप्पणियाँ)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("#$customerId • $customerName", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    placeholder = { Text("Add note (e.g. सुबह 6 बजे, gate से देना है...)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = colorScheme.surfaceContainer, unfocusedContainerColor = colorScheme.surfaceContainer)
                )
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.forEach { cat ->
                        FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat, fontSize = 11.sp) }, shape = RoundedCornerShape(6.dp))
                    }
                }
                val quickPresets = remember {
                    listOf("गेट बंद रहता है", "सुबह जल्दी दें", "घंटी बजाएं", "कल डबल दें", "छुट्टा रखें")
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickPresets.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier.clickable {
                                noteContent = if (noteContent.isBlank()) preset else "$noteContent • $preset"
                                selectedCategory = "Delivery"
                                isPinned = true
                            }
                        ) {
                            Text("+ $preset", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { isPinned = !isPinned }) {
                        Checkbox(checked = isPinned, onCheckedChange = { isPinned = it })
                        Text("Pin note (पिन करें)", fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = {
                            if (noteContent.isNotBlank()) {
                                viewModel.saveCustomerNote(customerId, noteContent, selectedCategory, isPinned)
                                noteContent = ""
                                isPinned = false
                            }
                        },
                        enabled = noteContent.isNotBlank(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) { Text("+ Add", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }
                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
                if (notes.isEmpty()) {
                    Text("No notes recorded for this customer.", fontSize = 12.sp, color = colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                } else {
                    notes.forEach { note ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (note.isPinned) Color(0xFFFEF3C7) else colorScheme.surfaceContainer,
                            border = BorderStroke(0.5.dp, if (note.isPinned) Color(0xFFF59E0B) else colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (note.isPinned) Text("📌 ", fontSize = 11.sp)
                                        Text(note.category, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (note.isPinned) Color(0xFFB45309) else colorScheme.primary)
                                    }
                                    Text(note.content, fontSize = 12.5.sp, color = if (note.isPinned) Color(0xFF78350F) else colorScheme.onSurface)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.togglePinCustomerNote(note) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.PushPin, contentDescription = "Pin", tint = if (note.isPinned) Color(0xFFD97706) else colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(onClick = { viewModel.deleteCustomerNote(note.id) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done (बंद करें)") } }
    )
}

@Composable
fun EditCustomerMasterDialog(
    customer: CustomerEntity,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var name by remember { mutableStateOf(customer.name) }
    var phone by remember { mutableStateOf(customer.phone) }
    var mohalla by remember { mutableStateOf(customer.mohalla) }
    var landmark by remember { mutableStateOf(customer.landmark) }
    var milkType by remember { mutableStateOf(customer.milkType) }
    var defaultLitersText by remember { mutableStateOf(customer.defaultLiters.toString()) }
    var rateText by remember { mutableStateOf(customer.ratePerLiter.toString()) }
    var billingType by remember { mutableStateOf(customer.billingType) }
    var deliveryFrequency by remember { mutableStateOf(customer.deliveryFrequency) }
    var isActive by remember { mutableStateOf(customer.isActive == 1) }

    val milkOptions = remember { listOf("भैंस", "गाय", "Mix") }
    val billingOptions = remember { listOf("daily_cash" to "Daily Cash", "monthly" to "Monthly Khata") }
    val freqOptions = remember { listOf("daily" to "Daily", "alternate" to "Alternate") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Edit Customer Master", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Customer ID: #${customer.id} (READ-ONLY)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colorScheme.primary)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mohalla, onValueChange = { mohalla = it }, label = { Text("Mohalla") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Milk Type:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    milkOptions.forEach { m ->
                        FilterChip(selected = milkType.equals(m, ignoreCase = true), onClick = { milkType = m }, label = { Text(m, fontSize = 11.sp) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = defaultLitersText, onValueChange = { defaultLitersText = it }, label = { Text("Default Liters") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rateText, onValueChange = { rateText = it }, label = { Text("Rate / Liter (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Text("Billing Type:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    billingOptions.forEach { (type, label) ->
                        FilterChip(selected = billingType == type, onClick = { billingType = type }, label = { Text(label, fontSize = 11.sp) })
                    }
                }
                Text("Frequency:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    freqOptions.forEach { (freq, label) ->
                        FilterChip(selected = deliveryFrequency == freq, onClick = { deliveryFrequency = freq }, label = { Text(label, fontSize = 11.sp) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Customer Active Status", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Switch(checked = isActive, onCheckedChange = { isActive = it }, colors = SwitchDefaults.colors(checkedThumbColor = colorScheme.primary))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    customer.copy(
                        name = name.trim().ifBlank { customer.name },
                        phone = phone.trim(),
                        mohalla = mohalla.trim().ifBlank { customer.mohalla },
                        landmark = landmark.trim(),
                        milkType = milkType,
                        defaultLiters = defaultLitersText.toDoubleOrNull() ?: customer.defaultLiters,
                        ratePerLiter = rateText.toDoubleOrNull() ?: customer.ratePerLiter,
                        billingType = billingType,
                        deliveryFrequency = deliveryFrequency,
                        isActive = if (isActive) 1 else 0
                    )
                )
            }) { Text("Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ReconcileDueDialog(
    item: DailyCustomerCardItem,
    onDismiss: () -> Unit,
    onConfirm: (targetDue: Double, note: String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var targetDueText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    val currentDue = if (item.prevDue > 0) item.prevDue else item.remainingDue
    val targetDue = targetDueText.toDoubleOrNull() ?: 0.0
    val deltaAdjustment = CalculationEngine.round2(currentDue - targetDue)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Reconcile / Correct Due (बकाया सुधार)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Customer #${item.customer.id}: ${item.customer.name}", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Current Due: ${CalculationEngine.formatMoney(currentDue)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (currentDue > 0) colorScheme.error else colorScheme.onSurface)
                        if (targetDueText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Target Due: ${CalculationEngine.formatMoney(targetDue)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colorScheme.primary)
                            Text("Adjustment: ${if (deltaAdjustment >= 0) "-${CalculationEngine.formatMoney(deltaAdjustment)}" else "+${CalculationEngine.formatMoney(-deltaAdjustment)}"}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Button(
                    onClick = { onConfirm(0.0, "1-Tap Clear Due to ₹0") },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) { Text("🗑️ कुल बकाया क्लियर करें (₹0 चुकता)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626)) }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.primaryContainer, modifier = Modifier.clickable { targetDueText = "0" }) {
                        Text("Set to ₹0", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                    }
                    if (currentDue > 100.0) {
                        Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.clickable { targetDueText = "%.0f".format(Locale.US, currentDue - 100.0) }) {
                            Text("Reduce ₹100", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }

                OutlinedTextField(value = targetDueText, onValueChange = { targetDueText = it }, label = { Text("Target Due Amount (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("Reason / Audit Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(targetDue, noteText.trim()) }, enabled = targetDueText.isNotBlank()) { Text("Confirm Reconcile") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdjustAdvanceDialog(
    item: DailyCustomerCardItem,
    onDismiss: () -> Unit,
    onConfirm: (targetAdvance: Double, note: String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var targetAdvanceText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    val currentAdvance = item.advance
    val targetAdvance = targetAdvanceText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Adjust Advance Balance", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Customer #${item.customer.id}: ${item.customer.name}", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = colorScheme.primaryContainer.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                    Text("Current Advance: ${CalculationEngine.formatMoney(currentAdvance)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary, modifier = Modifier.padding(10.dp))
                }
                Button(
                    onClick = { onConfirm(0.0, "1-Tap Clear Advance to ₹0") },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) { Text("🗑️ एडवांस क्लियर करें (₹0 सेट)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626)) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.clickable { targetAdvanceText = "0" }) {
                        Text("Set ₹0", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.clickable { targetAdvanceText = "%.0f".format(Locale.US, currentAdvance + 100.0) }) {
                        Text("+₹100", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.clickable { targetAdvanceText = "%.0f".format(Locale.US, currentAdvance + 500.0) }) {
                        Text("+₹500", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                    }
                }
                OutlinedTextField(value = targetAdvanceText, onValueChange = { targetAdvanceText = it }, label = { Text("New Advance Amount (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("Reason / Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(targetAdvance, noteText.trim()) }, enabled = targetAdvanceText.isNotBlank()) { Text("Save Advance") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun OverrideBillDialog(
    item: DailyCustomerCardItem,
    onDismiss: () -> Unit,
    onConfirm: (customBill: Double?, customCash: Double?) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val liters = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters
    val rate = item.applicableRate
    val calcBill = CalculationEngine.round2(liters * rate)
    var manualBillText by remember { mutableStateOf(calcBill.toString()) }
    var cashText by remember { mutableStateOf(item.currentCashInput) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Override Today's Bill", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Customer #${item.customer.id}: ${item.customer.name}", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                    Text("Calculated: %.2f L × ₹%.0f/L = %s".format(liters, rate, CalculationEngine.formatMoney(calcBill)), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(10.dp))
                }
                Button(
                    onClick = { onConfirm(0.0, cashText.toDoubleOrNull()) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) { Text("🗑️ क्लियर करें (₹0 बिल सेट)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626)) }
                OutlinedTextField(value = manualBillText, onValueChange = { manualBillText = it }, label = { Text("Manual Override Bill (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cashText, onValueChange = { cashText = it }, label = { Text("Cash Received (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(manualBillText.toDoubleOrNull(), cashText.toDoubleOrNull()) }) { Text("Apply Bill") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun PbsManagerDialog(
    item: DailyCustomerCardItem,
    viewModel: DailyTaskViewModel,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedTab by remember { mutableIntStateOf(0) }
    var amountText by remember { mutableStateOf(if (item.pbsPending > 0) "%.0f".format(Locale.US, item.pbsPending) else "") }
    var reasonText by remember { mutableStateOf("") }
    var historyItems by remember { mutableStateOf<List<PbsHistoryItem>>(emptyList()) }

    LaunchedEffect(selectedTab, item.customer.id) {
        if (selectedTab == 1) {
            historyItems = viewModel.getPbsHistory(item.customer.id)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("PBS / External Book Manager", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Customer #${item.customer.id}: ${item.customer.name} (Current: ${CalculationEngine.formatMoney(item.pbsPending)})", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(colorScheme.surfaceContainerHigh).padding(2.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = if (selectedTab == 0) colorScheme.primary else Color.Transparent, modifier = Modifier.weight(1f).clickable { selectedTab = 0 }) {
                        Text("Edit / Adjust", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 0) colorScheme.onPrimary else colorScheme.onSurface, modifier = Modifier.padding(vertical = 6.dp), textAlign = TextAlign.Center)
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = if (selectedTab == 1) colorScheme.primary else Color.Transparent, modifier = Modifier.weight(1f).clickable { selectedTab = 1 }) {
                        Text("Audit History", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 1) colorScheme.onPrimary else colorScheme.onSurface, modifier = Modifier.padding(vertical = 6.dp), textAlign = TextAlign.Center)
                    }
                }

                if (selectedTab == 0) {
                    Button(
                        onClick = {
                            viewModel.updatePbsWithHistory(item.customer.id, item.pbsPending, 0.0, "1-Tap Clear PBS to ₹0") { onDismiss() }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) { Text("🗑️ पुराना PBS बकाया क्लियर करें (₹0)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626)) }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.clickable { amountText = "0" }) {
                            Text("Clear ₹0", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.clickable {
                            val curr = amountText.toDoubleOrNull() ?: item.pbsPending
                            amountText = "%.0f".format(Locale.US, (curr - 100.0).coerceAtLeast(0.0))
                        }) { Text("-₹100", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) }
                        Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.clickable {
                            val curr = amountText.toDoubleOrNull() ?: item.pbsPending
                            amountText = "%.0f".format(Locale.US, curr + 100.0)
                        }) { Text("+₹100", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) }
                    }
                    OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("PBS Pending Amount (₹)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reasonText, onValueChange = { reasonText = it }, label = { Text("Reason / Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                } else {
                    if (historyItems.isEmpty()) {
                        Text("No recorded adjustments yet.", fontSize = 12.sp, color = colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        historyItems.forEach { h ->
                            Surface(shape = RoundedCornerShape(6.dp), color = colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(h.timestamp, fontSize = 10.5.sp, color = colorScheme.onSurfaceVariant)
                                        Text(if (h.delta >= 0) "+₹%.0f".format(h.delta) else "-₹%.0f".format(-h.delta), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text("₹%.0f ➔ ₹%.0f".format(h.oldAmount, h.newAmount), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    if (h.reason.isNotBlank()) Text("Note: ${h.reason}", fontSize = 11.sp, color = colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedTab == 0) {
                Button(onClick = {
                    val newAmount = amountText.toDoubleOrNull() ?: 0.0
                    viewModel.updatePbsWithHistory(item.customer.id, item.pbsPending, newAmount, reasonText.trim()) { onDismiss() }
                }) { Text("Save Adjustment") }
            } else {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (selectedTab == 0) TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RunnerMoreMenuDialog(
    item: DailyCustomerCardItem,
    onDismiss: () -> Unit,
    onOpenKhata: () -> Unit,
    onQuickDuePayment: () -> Unit,
    onOpenReceipt: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onEditMaster: () -> Unit,
    onAiCleanName: () -> Unit,
    onAiDeliveryNote: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val cashVal = item.currentCashInput.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column {
                Text(item.customer.name, fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                Text("Customer #${item.customer.id} • ${item.customer.mohalla}", fontSize = 11.5.sp, color = Color(0xFF475569))
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFF8FAFC), border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("आज का बिल: ${CalculationEngine.formatMoney(item.todayBill)}", fontSize = 11.5.sp, color = Color(0xFF334155))
                            Text("नकद जमा: ${CalculationEngine.formatMoney(cashVal)}", fontSize = 12.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Black)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            if (item.advance > 0) {
                                Text("एडवांस: ${CalculationEngine.formatMoney(item.advance)}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF15803D))
                            } else {
                                Text("बकाया: ${CalculationEngine.formatMoney(item.remainingDue)}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (item.remainingDue > 0) Color(0xFFB91C1C) else Color(0xFF0F172A))
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onDismiss(); onAiCleanName() }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7E22CE)), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("नाम सुधारें", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { onDismiss(); onAiDeliveryNote() }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD97706)), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("🎙️ डिलीवरी नोट", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onDismiss(); onOpenKhata() }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Khata", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = { onDismiss(); onQuickDuePayment() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Text("💰 बकाया जमा", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onDismiss(); onOpenReceipt() }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Receipt", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { onDismiss(); onOpenNotes() }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Notes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onDismiss(); onOpenWhatsApp() }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF15803D)), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { onDismiss(); onEditMaster() }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f).height(42.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit Master", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun AiDeliveryNoteDialog(
    item: DailyCustomerCardItem,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    var noteText by remember { mutableStateOf(item.pinnedNote ?: "") }

    fun cleanLocalNote(raw: String): String {
        return raw.trim().replace(Regex("\\s+"), " ").take(120)
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                noteText = cleanLocalNote(spoken)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("डिलीवरी नोट (बोलकर/लिखकर)", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                    Text("#${item.routeIndex + 1} ${item.customer.name}", fontSize = 11.5.sp, color = Color(0xFF475569))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("डिलीवरी नोट (निर्देश)") },
                    placeholder = { Text("यहाँ लिखें या माइक दबाकर बोलें...") },
                    trailingIcon = {
                        IconButton(onClick = {
                            try {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "डिलीवरी नोट बोलें...")
                                }
                                speechLauncher.launch(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "माइक उपलब्ध नहीं है", Toast.LENGTH_SHORT).show()
                            }
                        }) { Icon(Icons.Default.Mic, contentDescription = "Speak", tint = colorScheme.primary) }
                    },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { if (noteText.isNotBlank()) noteText = cleanLocalNote(noteText) },
                        enabled = noteText.isNotBlank(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("टेक्स्ट साफ़ करें", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    if (item.pinnedNote != null) {
                        TextButton(onClick = { onSaveNote("") }, colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFDC2626))) {
                            Text("नोट हटाएं", fontSize = 11.5.sp)
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSaveNote(noteText.trim()) }, shape = RoundedCornerShape(8.dp)) { Text("📌 पिन व सहेजें") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } },
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun AiCustomerCleanDialog(
    item: DailyCustomerCardItem,
    onDismiss: () -> Unit,
    onSave: (cleanName: String, cleanMohalla: String, landmarkWithNick: String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    fun cleanLocalTitle(raw: String): String {
        return raw.replace(Regex("[\\p{So}\\p{Cn}]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
    var cleanName by remember { mutableStateOf(cleanLocalTitle(item.customer.name)) }
    var nickname by remember { mutableStateOf("") }
    var cleanMohalla by remember { mutableStateOf(cleanLocalTitle(item.customer.mohalla)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFF7E22CE), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("नाम व पता सुधारक", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                    Text("अनावश्यक इमोजी व स्पेस हटाकर साफ़ करें", fontSize = 11.sp, color = Color(0xFF475569))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF1F5F9), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("मूल नाम: ${item.customer.name}", fontSize = 11.5.sp, color = Color(0xFF475569))
                        Text("मूल मोहल्ला: ${item.customer.mohalla}", fontSize = 11.5.sp, color = Color(0xFF475569))
                    }
                }
                OutlinedTextField(value = cleanName, onValueChange = { cleanName = it }, label = { Text("साफ नाम") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("उपनाम / पेशा (वैकल्पिक)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                OutlinedTextField(value = cleanMohalla, onValueChange = { cleanMohalla = it }, label = { Text("साफ मोहल्ला / गली") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalLandmark = if (nickname.isNotBlank()) {
                        if (item.customer.landmark.isNotBlank() && !item.customer.landmark.contains(nickname)) "${item.customer.landmark} ($nickname)"
                        else if (item.customer.landmark.isBlank()) nickname else item.customer.landmark
                    } else item.customer.landmark
                    onSave(cleanName.trim(), cleanMohalla.trim(), finalLandmark)
                },
                shape = RoundedCornerShape(8.dp)
            ) { Text("स्वीकार करें व सहेजें ✓") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करें") } },
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun FaceToFaceReminderDialog(
    item: DailyCustomerCardItem,
    voiceManager: VoiceFeedbackManager,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val dueAmt = if (item.prevDue > 0) item.prevDue else item.remainingDue
    val totalAmt = item.totalRequired
    val politeHindiScript = "SHAHBUDDIN DAIRY: ${item.customer.name} जी, पिछला हिसाब ₹%.0f बाकी चल रहा है। आज का बिल मिलाकर कुल ₹%.0f हुआ है। कृपया देख लीजिएगा।".format(Locale.US, dueAmt, totalAmt)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFFC2410C), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("विनम्र तकादा (Face-to-Face)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("#${item.routeIndex + 1} ${item.customer.name} (बकाया: ₹%.0f)".format(Locale.US, dueAmt), fontSize = 11.5.sp, color = colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFFFBEB), border = BorderStroke(1.dp, Color(0xFFFDE68A)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("🗣️ ग्राहक से बोलने के लिए शब्द:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("\"$politeHindiScript\"", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF78350F), lineHeight = 19.sp)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { voiceManager.speak(politeHindiScript) }, modifier = Modifier.weight(1f).height(42.dp), shape = RoundedCornerShape(8.dp)) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("बोलें (TTS)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val cleanPhone = item.customer.phone.replace("+", "").replace(" ", "").replace("-", "")
                            val url = if (cleanPhone.isNotBlank()) {
                                val fullPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
                                "https://api.whatsapp.com/send?phone=$fullPhone&text=" + URLEncoder.encode(politeHindiScript, "UTF-8")
                            } else {
                                "https://api.whatsapp.com/send?text=" + URLEncoder.encode(politeHindiScript, "UTF-8")
                            }
                            try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) {}
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        modifier = Modifier.weight(1.2f).height(42.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("बंद करें") } },
        shape = RoundedCornerShape(14.dp),
        containerColor = colorScheme.surface
    )
}

@Composable
fun RunnerDueQrDialog(
    item: DailyCustomerCardItem,
    upiId: String,
    payeeName: String,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val effectiveAmount = if (item.remainingDue > 0) item.remainingDue else if (item.todayBill > 0) item.todayBill else 0.0

    val upiUri = remember(item, upiId, effectiveAmount) {
        val cleanUpi = upiId.ifBlank { "9897259461@upi" }
        UpiQrGenerator.buildUpiUri(
            upiId = cleanUpi,
            payeeName = payeeName.ifBlank { "Shahbuddin Dairy" },
            amount = if (effectiveAmount > 0) effectiveAmount else null,
            note = "Due Cust #${item.customer.id} ${item.customer.name}"
        )
    }
    val qrBitmap = remember(upiUri) { UpiQrGenerator.generateUpiQrBitmap(upiUri, size = 480) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCode, contentDescription = null, tint = colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Customer Due UPI QR", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.customer.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Customer #${item.customer.id} • Due: ${CalculationEngine.formatMoney(effectiveAmount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (effectiveAmount > 0) colorScheme.error else colorScheme.primary)
                if (qrBitmap != null) {
                    Surface(shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, colorScheme.outlineVariant), modifier = Modifier.padding(vertical = 6.dp)) {
                        Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "UPI Due QR", modifier = Modifier.size(200.dp).padding(6.dp))
                    }
                }
                Text("Scan with any UPI App\nAmount ₹${"%.0f".format(effectiveAmount)} pre-filled", fontSize = 10.5.sp, textAlign = TextAlign.Center, color = colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val shareText = "शाहबुद्दीन डेयरी (Shahbuddin Dairy)\nग्राहक: ${item.customer.name} (#${item.customer.id})\nबकाया राशि: ₹${"%.0f".format(effectiveAmount)}\nUPI ID: ${upiId.ifBlank { "9897259461@upi" }}\nभुगतान लिंक: $upiUri"
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }, "Share Due UPI Link"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("SHARE UPI LINK")
            }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Close") } },
        shape = RoundedCornerShape(14.dp),
        containerColor = colorScheme.surface
    )
}

@Composable
fun RunnerReceiptShareDialog(
    item: DailyCustomerCardItem,
    selectedDate: String,
    upiId: String,
    dairyPhone: String,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isGenerating by remember { mutableStateOf(false) }

    val receiptData = remember(item, selectedDate, upiId, dairyPhone) {
        val liters = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters
        val rate = item.applicableRate
        val bill = item.todayBill
        val cash = item.currentCashInput.toDoubleOrNull() ?: 0.0
        val online = item.currentOnlineInput.toDoubleOrNull() ?: 0.0
        val totalPaid = CalculationEngine.round2(cash + online)
        ReceiptData(
            businessName = "शाहबुद्दीन डेयरी (Shahbuddin Dairy)",
            businessPhone = dairyPhone.ifBlank { "9897259461" },
            upiId = upiId,
            customerName = item.customer.name,
            customerId = item.customer.id,
            date = selectedDate,
            milkLiters = liters,
            milkType = item.customer.milkType,
            rate = rate,
            billAmount = bill,
            previousDue = item.prevDue,
            cashPaid = cash,
            onlinePaid = online,
            totalPaid = totalPaid,
            advance = item.advance,
            remainingDue = item.remainingDue,
            pbsPending = item.pbsPending,
            receiptNumber = "RCP-${item.customer.id}-${System.currentTimeMillis() % 100000}"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Delivery Receipt", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${item.customer.name} • #${item.customer.id}", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = colorScheme.primary)
                Text(
                    text = "Date: ${CalculationEngine.formatDateDisplay(selectedDate)} • Milk: ${receiptData.milkLiters}L • Bill: ₹%.0f • Paid: ₹%.0f • Net Due: ₹%.0f".format(
                        receiptData.billAmount,
                        receiptData.totalPaid,
                        receiptData.remainingDue
                    ),
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant
                )

                if (isGenerating) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("रसीद तैयार हो रही है...", fontSize = 12.sp, color = colorScheme.primary)
                    }
                }

                Button(
                    enabled = !isGenerating,
                    onClick = {
                        isGenerating = true
                        scope.launch {
                            val uri = withContext(Dispatchers.IO) {
                                val upiUri = if (upiId.isNotBlank()) UpiQrGenerator.buildUpiUri(upiId, "Shahbuddin Dairy", receiptData.remainingDue) else null
                                val qrBitmap = upiUri?.let { UpiQrGenerator.generateUpiQrBitmap(it, 250) }
                                val bmp = ReceiptImageGenerator.createReceiptBitmap(receiptData, qrBitmap)
                                val file = ReceiptImageGenerator.saveReceiptImage(context, bmp, receiptData.customerId)
                                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            }
                            isGenerating = false
                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }, "Share Receipt Image"))
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SHARE DIGITAL IMAGE RECEIPT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                OutlinedButton(
                    enabled = !isGenerating,
                    onClick = {
                        isGenerating = true
                        scope.launch {
                            val pdfRes = withContext(Dispatchers.IO) {
                                PdfReportGenerator.generateSingleReceiptPdf(context, receiptData)
                            }
                            isGenerating = false
                            if (pdfRes.success && pdfRes.uri != null) {
                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, pdfRes.uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }, "Share Receipt PDF"))
                            } else {
                                Toast.makeText(context, pdfRes.message, Toast.LENGTH_SHORT).show()
                            }
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SHARE PDF RECEIPT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                OutlinedButton(
                    enabled = !isGenerating,
                    onClick = {
                        val text = buildString {
                            append("शाहबुद्दीन डेयरी (Shahbuddin Dairy)\n")
                            append("रसीद: ${receiptData.receiptNumber}\n")
                            append("ग्राहक: ${receiptData.customerName} (#${receiptData.customerId})\n")
                            append("दिनांक: ${CalculationEngine.formatDateDisplay(receiptData.date)}\n")
                            append("दूध: ${receiptData.milkLiters}L (${receiptData.milkType}) @ ₹${receiptData.rate}/L\n")
                            append("आज का बिल: ₹${receiptData.billAmount}\n")
                            append("पिछला बकाया: ₹${receiptData.previousDue}\n")
                            if (receiptData.cashPaid > 0) append("नकद जमा: ₹${receiptData.cashPaid}\n")
                            if (receiptData.onlinePaid > 0) append("UPI/ऑनलाइन जमा: ₹${receiptData.onlinePaid}\n")
                            append("कुल जमा: ₹${receiptData.totalPaid}\n")
                            append("कुल शेष बकाया: ₹${receiptData.remainingDue}\n")
                            if (upiId.isNotBlank()) append("UPI ID: $upiId\n")
                            append("धन्यवाद!")
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                            setPackage("com.whatsapp")
                        }
                        try {
                            context.startActivity(shareIntent)
                        } catch (_: Exception) {
                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }, "Share Receipt via WhatsApp"))
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SEND VIA WHATSAPP", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        shape = RoundedCornerShape(14.dp),
        containerColor = colorScheme.surface
    )
}

@Composable
fun QuickDuePaymentDialog(
    item: DailyCustomerCardItem,
    onDismiss: () -> Unit,
    onConfirmPayment: (amount: Double, note: String) -> Unit
) {
    val maxDue = if (item.remainingDue > 0) item.remainingDue else item.prevDue.coerceAtLeast(0.0)
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0

    fun addDelta(delta: Double) {
        val current = amountText.toDoubleOrNull() ?: 0.0
        val next = (current + delta).coerceAtLeast(0.0)
        amountText = if (next <= 0.0) "" else "%.0f".format(Locale.US, next)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column {
                Text("💰 अलग उधारी / बकाया जमा (Cash Only)", fontSize = 15.5.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                Text("#${item.routeIndex + 1} • ${item.customer.name}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF475569))
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (maxDue > 0) Color(0xFFFEF2F2) else Color(0xFFF0FDF4),
                    border = BorderStroke(1.2.dp, if (maxDue > 0) Color(0xFFEF4444) else Color(0xFF16A34A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (maxDue > 0) "कुल शेष बकाया:" else "खाता स्थिति:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text(
                            if (maxDue > 0) CalculationEngine.formatMoney(maxDue) else "एडवांस ${CalculationEngine.formatMoney(item.advance)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (maxDue > 0) Color(0xFFB91C1C) else Color(0xFF15803D)
                        )
                    }
                }

                Text("जल्दी नकद जोड़ें (दबाते जाएं):", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(100.0, 200.0, 500.0, 1000.0).forEach { chipAmt ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(1.2.dp, Color(0xFF94A3B8)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { addDelta(chipAmt) }
                        ) {
                            Text(
                                "+₹${chipAmt.toInt()}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (maxDue > 0) {
                        Button(
                            onClick = { amountText = "%.0f".format(Locale.US, maxDue) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("⚡ पूरा चुकता ₹%.0f".format(maxDue), fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                    OutlinedButton(
                        onClick = { amountText = "" },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("साफ़ (Clear)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("नकद प्राप्त राशि (₹)") },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Black) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("टिप्पणी (वैकल्पिक)") },
                    placeholder = { Text("जैसे: पुराना बकाया नकद मिला") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmPayment(parsedAmount, noteText.trim().ifBlank { "बकाया नकद जमा" }) },
                enabled = parsedAmount > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D))
            ) {
                Text("₹%.0f जमा करें ✓".format(parsedAmount), fontWeight = FontWeight.Black, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("रद्द करें") }
        },
        shape = RoundedCornerShape(14.dp)
    )
}
