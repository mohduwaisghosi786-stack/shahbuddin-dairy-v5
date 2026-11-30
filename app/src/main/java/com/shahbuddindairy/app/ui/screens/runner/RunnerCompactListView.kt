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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.ui.screens.DailyCustomerCardItem
import java.util.Locale

@Composable
fun RunnerCompactListView(
    cards: List<DailyCustomerCardItem>,
    activeCustomerId: Long?,
    onSelectCard: (Long) -> Unit,
    onQuickDeliver: (DailyCustomerCardItem) -> Unit,
    onQuickNaga: (DailyCustomerCardItem) -> Unit,
    onQuickUndo: (DailyCustomerCardItem) -> Unit,
    onCall: (DailyCustomerCardItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(cards, key = { it.customer.id }) { item ->
            val isActive = item.customer.id == activeCustomerId
            val bgColor = when {
                item.isDone -> Color(0xFFF0FDF4)
                item.isNaga -> Color(0xFFFEF2F2)
                isActive -> colorScheme.primaryContainer.copy(alpha = 0.4f)
                else -> colorScheme.surface
            }
            val borderColor = when {
                isActive -> colorScheme.primary
                item.isDone -> Color(0xFF86EFAC)
                item.isNaga -> Color(0xFFFCA5A5)
                else -> colorScheme.outlineVariant
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectCard(item.customer.id) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${item.routeIndex + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.customer.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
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
                                item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters,
                                item.customer.milkType,
                                item.todayBill,
                                if (item.remainingDue > 0) " • बाकी ₹%.0f".format(Locale.US, item.remainingDue) else ""
                            ),
                            fontSize = 11.sp,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.pinnedNote != null) {
                            Text(
                                text = "📌 ${item.pinnedNote}",
                                fontSize = 10.sp,
                                color = Color(0xFF92400E),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    if (item.customer.phone.isNotBlank()) {
                        IconButton(onClick = { onCall(item) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }

                    if (item.isDone || item.isNaga) {
                        OutlinedButton(
                            onClick = { onQuickUndo(item) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Undo, contentDescription = "Undo", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Undo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        IconButton(
                            onClick = { onQuickNaga(item) },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEE2E2))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Naaga", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Button(
                            onClick = { onQuickDeliver(item) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("दें", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
