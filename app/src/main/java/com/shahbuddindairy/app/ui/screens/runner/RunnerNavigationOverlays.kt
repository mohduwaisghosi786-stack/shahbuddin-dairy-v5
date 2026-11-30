package com.shahbuddindairy.app.ui.screens.runner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahbuddindairy.app.ui.screens.DailyCustomerCardItem

@Composable
fun Runner2DFastScrubber(
    cards: List<DailyCustomerCardItem>,
    currentItemId: Long?,
    onSelectCustomer: (Long) -> Unit,
    onScrubbingCustomerChanged: (DailyCustomerCardItem?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (cards.isEmpty()) return
    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var scrubberHeightPx by remember { mutableFloatStateOf(1f) }
    val latestCards by rememberUpdatedState(cards)
    val latestOnSelect by rememberUpdatedState(onSelectCustomer)
    val latestOnScrub by rememberUpdatedState(onScrubbingCustomerChanged)

    Surface(
        color = colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
        shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
        border = BorderStroke(1.2.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxHeight()
            .width(28.dp)
            .padding(vertical = 4.dp)
            .onGloballyPositioned { layoutCoordinates ->
                scrubberHeightPx = layoutCoordinates.size.height.toFloat().coerceAtLeast(1f)
            }
            // Keyed on Unit so typing in card inputs never cancels an active scrub gesture
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val activeCards = latestCards
                    if (activeCards.isEmpty()) return@awaitEachGesture

                    val initialFraction = (down.position.y / scrubberHeightPx).coerceIn(0f, 0.999f)
                    val initialIdx = (initialFraction * activeCards.size).toInt().coerceIn(0, activeCards.size - 1)
                    val initialCard = activeCards[initialIdx]
                    latestOnSelect(initialCard.customer.id)
                    latestOnScrub(initialCard)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                    var lastIdx = initialIdx
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break

                        val curCards = latestCards
                        if (curCards.isEmpty()) break
                        val fraction = (change.position.y / scrubberHeightPx).coerceIn(0f, 0.999f)
                        val targetIdx = (fraction * curCards.size).toInt().coerceIn(0, curCards.size - 1)
                        if (targetIdx != lastIdx) {
                            lastIdx = targetIdx
                            val targetCard = curCards[targetIdx]
                            latestOnSelect(targetCard.customer.id)
                            latestOnScrub(targetCard)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        change.consume()
                    }
                    latestOnScrub(null)
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val step = if (cards.size > 14) (cards.size / 10).coerceAtLeast(1) else 1
            for (i in 0 until cards.size step step) {
                val card = cards[i]
                val isCurrent = card.customer.id == currentItemId
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> colorScheme.primary
                                card.isDone -> Color(0xFF15803D).copy(alpha = 0.25f)
                                card.isNaga -> Color(0xFFDC2626).copy(alpha = 0.25f)
                                else -> Color.Transparent
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${i + 1}",
                        fontSize = 9.sp,
                        fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                        color = if (isCurrent) Color.White else colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RunnerScrubberHudCard(scrubItem: DailyCustomerCardItem) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(end = 36.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A),
            shadowElevation = 20.dp,
            border = BorderStroke(2.dp, Color(0xFF38BDF8)),
            modifier = Modifier.widthIn(min = 220.dp, max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${scrubItem.routeIndex + 1}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF38BDF8)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when {
                            scrubItem.isDone -> Color(0xFF15803D)
                            scrubItem.isNaga -> Color(0xFFB91C1C)
                            else -> Color(0xFF334155)
                        }
                    ) {
                        Text(
                            text = when {
                                scrubItem.isDone -> "✓ DONE"
                                scrubItem.isNaga -> "✕ नागा"
                                else -> "बाकी"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = scrubItem.customer.name,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🥛 ${scrubItem.customer.defaultLiters} L (${scrubItem.customer.milkType})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE2E8F0)
                    )
                    if (scrubItem.prevDue > 0) {
                        Text(
                            text = "बकाया: ₹%.0f".format(scrubItem.prevDue),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFF87171)
                        )
                    } else if (scrubItem.prevDue < 0) {
                        Text(
                            text = "एडवांस: ₹%.0f".format(-scrubItem.prevDue),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF4ADE80)
                        )
                    }
                }
                if (scrubItem.customer.mohalla.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "📍 ${scrubItem.customer.mohalla}",
                        fontSize = 11.5.sp,
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun RunnerLeftCustomerDrawer(
    cards: List<DailyCustomerCardItem>,
    currentItemId: Long?,
    onSelectCustomer: (Long) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val colorScheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredCards = remember(cards, searchQuery, selectedFilter) {
        cards.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                item.customer.name.contains(searchQuery, ignoreCase = true) ||
                item.customer.mohalla.contains(searchQuery, ignoreCase = true) ||
                "${item.routeIndex + 1}" == searchQuery.trim()
            val matchesFilter = when (selectedFilter) {
                "PENDING" -> !item.isDone && !item.isNaga
                "DONE" -> item.isDone
                "NAGA" -> item.isNaga
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    val pendingCnt = remember(cards) { cards.count { !it.isDone && !it.isNaga } }
    val doneCnt = remember(cards) { cards.count { it.isDone } }
    val nagaCnt = remember(cards) { cards.count { it.isNaga } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable { onClose() }
    ) {
        Surface(
            color = colorScheme.surface,
            shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.78f)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ग्राहक सूची (${cards.size})",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Black,
                        color = colorScheme.onSurface
                    )
                    IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("नाम, मोहल्ला या नंबर खोजें...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(22.dp)) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(15.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                val filterTabs = remember(cards.size, pendingCnt, doneCnt, nagaCnt) {
                    listOf(
                        "ALL" to "सभी (${cards.size})",
                        "PENDING" to "बाकी ($pendingCnt)",
                        "DONE" to "पूर्ण ($doneCnt)",
                        "NAGA" to "नागा ($nagaCnt)"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    filterTabs.forEach { (fKey, fLabel) ->
                        val isSel = selectedFilter == fKey
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSel) colorScheme.primary else colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedFilter = fKey }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fLabel,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) Color.White else colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(
                        items = filteredCards,
                        key = { _, item -> item.customer.id }
                    ) { _, item ->
                        val isCurrent = item.customer.id == currentItemId
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isCurrent -> colorScheme.primaryContainer
                                item.isDone -> Color(0xFFF0FDF4)
                                item.isNaga -> Color(0xFFFEF2F2)
                                else -> colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                if (isCurrent) 1.5.dp else 0.5.dp,
                                if (isCurrent) colorScheme.primary else colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectCustomer(item.customer.id)
                                    onClose()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                item.isDone -> Color(0xFF15803D)
                                                item.isNaga -> Color(0xFFDC2626)
                                                else -> Color(0xFF9CA3AF)
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${item.routeIndex + 1} ${item.customer.name}",
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                        color = if (isCurrent) colorScheme.primary else colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.customer.mohalla} • ${item.customer.defaultLiters}L",
                                        fontSize = 10.5.sp,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                                if (item.isDone) {
                                    Text("✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                } else if (item.isNaga) {
                                    Text("✕", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
