package com.shahbuddindairy.app.ui.screens.runner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahbuddindairy.app.ui.screens.DailyCustomerCardItem
import java.util.Locale

private val ListInk = Color(0xFF0F172A)
private val ListMuted = Color(0xFF334155)
private val ListBorder = Color(0xFF94A3B8)
private val ListEmerald = Color(0xFF15803D)
private val ListCrimson = Color(0xFFB91C1C)

@Composable
fun RunnerCompactListView(
    cards: List<DailyCustomerCardItem>,
    activeCustomerId: Long?,
    onSelectCard: (Long) -> Unit,
    onQuickDeliver: (DailyCustomerCardItem) -> Unit,
    onQuickNaga: (DailyCustomerCardItem) -> Unit,
    onQuickUndo: (DailyCustomerCardItem) -> Unit,
    onAdjustMilkDelta: (DailyCustomerCardItem, Double) -> Unit,
    onEditCustomer: (DailyCustomerCardItem) -> Unit,
    onCall: (DailyCustomerCardItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(cards, key = { it.customer.id }) { item ->
            val isActive = item.customer.id == activeCustomerId
            val bgColor = when {
                item.isDone -> Color(0xFFF0FDF4)
                item.isNaga -> Color(0xFFFEF2F2)
                else -> Color.White
            }
            val borderColor = when {
                isActive -> ListEmerald
                item.isDone -> Color(0xFF22C55E)
                item.isNaga -> Color(0xFFEF4444)
                else -> ListBorder
            }
            val milkQty = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                border = BorderStroke(if (isActive) 2.dp else 1.2.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectCard(item.customer.id) }
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("#${item.routeIndex + 1}", fontSize = 11.sp, fontWeight = FontWeight.Black, color = ListEmerald)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.customer.name,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ListInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (item.isHighPaymentRisk) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("⚠️", fontSize = 11.sp)
                                }
                            }
                            Text(
                                text = "%.2fL (%s) • बिल ₹%.0f%s".format(
                                    Locale.US,
                                    milkQty,
                                    item.customer.milkType,
                                    item.todayBill,
                                    if (item.remainingDue > 0) " • बाकी ₹%.0f".format(Locale.US, item.remainingDue) else ""
                                ),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ListMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.pinnedNote != null) {
                                Text(
                                    text = "📌 ${item.pinnedNote}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF92400E),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(onClick = { onEditCustomer(item) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ListInk, modifier = Modifier.size(16.dp))
                        }

                        if (item.customer.phone.isNotBlank()) {
                            IconButton(onClick = { onCall(item) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Call, contentDescription = "Call", tint = ListEmerald, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick ±0.5L Stepper + Deliver/Naaga/Undo Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = Color(0xFFFEE2E2),
                                border = BorderStroke(1.dp, Color(0xFFEF4444)),
                                modifier = Modifier.height(30.dp).clickable { onAdjustMilkDelta(item, -0.5) }
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                                    Text("-0.5L", fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = ListCrimson)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = Color(0xFFDCFCE7),
                                border = BorderStroke(1.dp, ListEmerald),
                                modifier = Modifier.height(30.dp).clickable { onAdjustMilkDelta(item, 0.5) }
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                                    Text("+0.5L", fontSize = 10.5.sp, fontWeight = FontWeight.Black, color = ListEmerald)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (item.isDone || item.isNaga) {
                                OutlinedButton(
                                    onClick = { onQuickUndo(item) },
                                    border = BorderStroke(1.2.dp, Color(0xFFD97706)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo", tint = Color(0xFF92400E), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Undo", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF92400E))
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFEE2E2),
                                    border = BorderStroke(1.2.dp, Color(0xFFDC2626)),
                                    modifier = Modifier.size(32.dp).clickable { onQuickNaga(item) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Close, contentDescription = "Naaga", tint = ListCrimson, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Button(
                                    onClick = { onQuickDeliver(item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ListEmerald),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("दें", fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
