package com.shahbuddindairy.app.ui.screens

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.shahbuddindairy.app.DairyApplication
import com.shahbuddindairy.app.ai.CustomerPaymentRisk
import com.shahbuddindairy.app.ai.DairyAiMunshiCommand
import com.shahbuddindairy.app.ai.DairyAiPredictor
import com.shahbuddindairy.app.ai.DayHistoryPoint
import com.shahbuddindairy.app.ai.DemandForecast
import com.shahbuddindairy.app.ai.WeeklyCustomerSummary
import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.data.model.CustomerNoteEntity
import com.shahbuddindairy.app.data.model.DeliveryEntity
import com.shahbuddindairy.app.data.model.PaymentEntity
import com.shahbuddindairy.app.data.model.RouteEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.pdf.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class PbsHistoryItem(
    val timestamp: String,
    val oldAmount: Double,
    val newAmount: Double,
    val delta: Double,
    val reason: String
)

enum class DailyFilter {
    ALL,
    PENDING,
    DONE,
    NAGA,
    ALTERNATE,
    PAYMENT_PENDING,
    DUE,
    ADVANCE
}

@Immutable
data class RouteProgressInfo(
    val routeId: String,
    val routeName: String,
    val totalCustomers: Int,
    val deliveredCount: Int,
    val pendingCount: Int,
    val nagaCount: Int,
    val percentComplete: Int
)

@Immutable
data class DailyCustomerCardItem(
    val customer: CustomerEntity,
    val delivery: DeliveryEntity?,
    val isDone: Boolean,
    val isNaga: Boolean,
    val isAlternateOff: Boolean,
    val statusText: String,
    val applicableRate: Double,
    val currentMilkInput: String,
    val currentCashInput: String,
    val todayBill: Double,
    val prevDue: Double,
    val totalRequired: Double,
    val remainingDue: Double,
    val advance: Double,
    val lastPaymentDate: String?,
    val lastPaymentAmount: Double?,
    val lastPaymentMode: String?,
    val pbsPending: Double = 0.0,
    val suggestedMilkFromCash: Double? = null,
    val hasUnsavedChanges: Boolean = false,
    val routeIndex: Int = 0,
    val pinnedNote: String? = null,
    val notesCount: Int = 0,
    val routeId: String = "default",
    val routeName: String = "Main Route",
    val yesterdayDeliveredLiters: Double? = null,
    val yesterdayBill: Double? = null,
    val yesterdayPaidCash: Double? = null,
    val yesterdayWasNaga: Boolean = false,
    val paymentRiskAlert: String? = null,
    val isHighPaymentRisk: Boolean = false,
    val weeklyHistory: List<DayHistoryPoint> = emptyList(),
    val currentOnlineInput: String = "",
    val paidOnlineAmount: Double = 0.0,
    val smartRoutineSuggestedLiters: Double? = null,
    val isSkippedLater: Boolean = false,
    val weeklySummary: WeeklyCustomerSummary? = null,
    val dudhAnomalyHint: String? = null
)

@Immutable
data class DailyTaskUiState(
    val selectedDate: String = CalculationEngine.todayStr(),
    val searchQuery: String = "",
    val activeFilter: DailyFilter = DailyFilter.ALL,
    val customerCards: List<DailyCustomerCardItem> = emptyList(),
    val totalMilk: Double = 0.0,
    val totalBill: Double = 0.0,
    val totalCashCollected: Double = 0.0,
    val completedCount: Int = 0,
    val pendingCount: Int = 0,
    val nagaCount: Int = 0,
    val totalMarketDue: Double = 0.0,
    val totalPbsPending: Double = 0.0,
    val isLoading: Boolean = false,
    val allActiveCustomers: List<CustomerEntity> = emptyList(),
    val availableRoutes: List<RouteEntity> = emptyList(),
    val selectedRouteId: String = "ALL",
    val routeProgress: RouteProgressInfo? = null,
    val motivationText: String = "",
    val showMotivation: Boolean = true,
    val loadedCanLiters: Double = 85.0,
    val remainingCanLiters: Double = 85.0,
    val isCanShortageWarning: Boolean = false,
    val tomorrowDemand: DemandForecast? = null,
    val buffaloOpening: Double = 75.0,
    val buffaloDelivered: Double = 0.0,
    val buffaloRemaining: Double = 75.0,
    val cowOpening: Double = 10.0,
    val cowDelivered: Double = 0.0,
    val cowRemaining: Double = 10.0,
    val rate70Liters: Double = 0.0,
    val rate65Liters: Double = 0.0,
    val rate60Liters: Double = 0.0,
    val rateOtherLiters: Double = 0.0,
    val totalOnlineCollected: Double = 0.0,
    val alternateOffCount: Int = 0,
    val totalCustomerAdvance: Double = 0.0,
    val skippedCustomerIds: List<Long> = emptyList(),
    val isAutoStockCalculated: Boolean = true,
    val autoStockSampleDays: Int = 0,
    val todaySeparateDuePayments: Double = 0.0,
    val topPendingDueCustomers: List<DailyCustomerCardItem> = emptyList()
)

class DailyTaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as DairyApplication).repository

    private val _selectedDate = MutableStateFlow(CalculationEngine.todayStr())
    val selectedDate = _selectedDate.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _activeFilter = MutableStateFlow(DailyFilter.ALL)
    val activeFilter = _activeFilter.asStateFlow()

    private val _selectedRouteId = MutableStateFlow("ALL")
    val selectedRouteId = _selectedRouteId.asStateFlow()

    private val _showMotivation = MutableStateFlow(true)
    val showMotivation = _showMotivation.asStateFlow()

    // Bumps when DB mutations occur (save delivery, payment, route update, note update)
    private val _refreshTrigger = MutableStateFlow(0)

    // Transient inputs keyed strictly by immutable customerId
    private val _quantities = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val _cashInputs = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val _onlineInputs = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val _skippedCustomerIds = MutableStateFlow<List<Long>>(emptyList())

    private var lastPaymentActionTime = 0L

    private val _pendingConfirmItem = MutableStateFlow<DailyCustomerCardItem?>(null)
    val pendingConfirmItem: StateFlow<DailyCustomerCardItem?> = _pendingConfirmItem.asStateFlow()

    private val _autoNextEnabled = MutableStateFlow(true)
    val autoNextEnabled: StateFlow<Boolean> = _autoNextEnabled.asStateFlow()

    private val _activeRunnerCustomerId = MutableStateFlow<Long?>(null)
    val activeRunnerCustomerId: StateFlow<Long?> = _activeRunnerCustomerId.asStateFlow()

    fun setAutoNextEnabled(enabled: Boolean) {
        _autoNextEnabled.value = enabled
    }

    fun setActiveRunnerCustomerId(customerId: Long?) {
        _activeRunnerCustomerId.value = customerId
    }

    fun skipCustomerForLater(customerId: Long) {
        val current = _skippedCustomerIds.value
        _skippedCustomerIds.value = current.filter { it != customerId } + customerId
    }

    fun clearSkippedQueue() {
        _skippedCustomerIds.value = emptyList()
    }

    fun findSmartNextCustomerId(
        currentCustomerId: Long,
        cards: List<DailyCustomerCardItem>,
        skipCompleted: Boolean = true
    ): Long? {
        if (cards.isEmpty()) return null
        val currentIndex = cards.indexOfFirst { it.customer.id == currentCustomerId }
        if (currentIndex == -1) return cards.first().customer.id

        if (skipCompleted) {
            for (i in (currentIndex + 1) until cards.size) {
                if (!cards[i].isDone && !cards[i].isNaga) {
                    return cards[i].customer.id
                }
            }
            for (i in 0 until currentIndex) {
                if (!cards[i].isDone && !cards[i].isNaga) {
                    return cards[i].customer.id
                }
            }
        }

        return if (currentIndex < cards.size - 1) cards[currentIndex + 1].customer.id else cards[currentIndex].customer.id
    }

    fun findPrevCustomerId(
        currentCustomerId: Long,
        cards: List<DailyCustomerCardItem>
    ): Long? {
        if (cards.isEmpty()) return null
        val currentIndex = cards.indexOfFirst { it.customer.id == currentCustomerId }
        return if (currentIndex > 0) cards[currentIndex - 1].customer.id else null
    }

    private data class CustomerProfile(
        val prevDue: Double,
        val currentBal: Double,
        val lastPayment: CalculationEngine.LastPaymentInfo?,
        val pbsPending: Double,
        val pinnedNote: String?,
        val notesCount: Int,
        val yesterdayDelivery: DeliveryEntity?,
        val paymentRisk: CustomerPaymentRisk?,
        val weeklyHistory: List<DayHistoryPoint>,
        val weeklySummary: WeeklyCustomerSummary,
        val smartRoutineLiters: Double?
    )

    private data class BaseDailyData(
        val date: String,
        val activeCustomers: List<CustomerEntity>,
        val todayDeliveries: Map<Long, DeliveryEntity>,
        val todaySeparatePaymentsTotal: Double,
        val profiles: Map<Long, CustomerProfile>,
        val totalMarketDue: Double,
        val totalCustomerAdvance: Double,
        val totalPbsPending: Double,
        val routes: List<RouteEntity>,
        val buffaloOpening: Double,
        val cowOpening: Double,
        val isAutoStock: Boolean,
        val autoStockDays: Int,
        val tomorrowForecast: DemandForecast?
    )

    private val baseDataFlow = combine(
        _selectedDate,
        repository.getAllActiveCustomers(),
        repository.getAllPbsSettingsFlow(),
        _refreshTrigger
    ) { date, customers, pbsSettings, _ ->
        withContext(Dispatchers.IO) {
            val todayDeliveries = repository.getDeliveriesForDateDirect(date)
            val todayDelivMap = todayDeliveries.associateBy { it.customerId }

            val allDeliveries = repository.getAllDeliveriesDirect()
            val allPayments = repository.getAllPaymentsDirect()
            val allNotes = repository.getAllNotesDirect()
            val allRoutes = repository.getAllRoutesDirect()

            val deliveriesByCust = allDeliveries.groupBy { it.customerId }
            val paymentsByCust = allPayments.groupBy { it.customerId }

            // Only pin genuine delivery/instruction notes (hide legacy auto-generated Payment notes from card banner)
            val pinnedNotesMap = allNotes
                .filter { it.isPinned && !it.category.equals("Payment", ignoreCase = true) }
                .associateBy { it.customerId }
            val notesCountMap = allNotes
                .filter { !it.category.equals("Payment", ignoreCase = true) }
                .groupingBy { it.customerId }
                .eachCount()

            val pbsMap = HashMap<Long, Double>(pbsSettings.size)
            for (s in pbsSettings) {
                if (s.key.startsWith("pbs_pending_")) {
                    val cId = s.key.removePrefix("pbs_pending_").toLongOrNull()
                    if (cId != null) {
                        pbsMap[cId] = s.value.toDoubleOrNull() ?: 0.0
                    }
                }
            }

            val todaySeparatePayments = allPayments
                .filter { !it.isVoid && it.date == date && it.amount > 0.0 && !it.paymentMode.contains("Adjustment", ignoreCase = true) }
                .sumOf { it.amount }

            val yesterdayStr = CalculationEngine.prevDayStr(date)
            val activeCustomers = customers.filter { it.isArchived == 0 }

            var marketDue = 0.0
            var totalAdvance = 0.0
            var sumPbs = 0.0
            val profileMap = HashMap<Long, CustomerProfile>(activeCustomers.size)

            for (c in activeCustomers) {
                val custDelivs = deliveriesByCust[c.id] ?: emptyList()
                val custPayments = paymentsByCust[c.id] ?: emptyList()

                val prevDue = CalculationEngine.calculatePrevDueBefore(c.id, date, custDelivs, custPayments)
                val currentBal = CalculationEngine.calculateCustomerBalance(c.id, custDelivs, custPayments)
                if (currentBal > 0) {
                    marketDue += currentBal
                } else if (currentBal < 0) {
                    totalAdvance += -currentBal
                }

                val lastPay = CalculationEngine.getLastPayment(c.id, custDelivs, custPayments)
                val custPbs = pbsMap[c.id] ?: 0.0
                sumPbs += custPbs

                val yDeliv = custDelivs.firstOrNull { it.date == yesterdayStr && !it.isVoid }
                val risk = DairyAiPredictor.evaluatePaymentRiskForCustomer(c, currentBal, custDelivs)
                val weeklyHistory = DairyAiPredictor.get7DayHistoryForCustomer(date, custDelivs)
                val weeklySummary = DairyAiPredictor.summarize7DayHistory(weeklyHistory)
                val smartRoutine = DairyAiPredictor.suggestSmartRoutineLiters(c, custDelivs, date)

                profileMap[c.id] = CustomerProfile(
                    prevDue = prevDue,
                    currentBal = currentBal,
                    lastPayment = lastPay,
                    pbsPending = custPbs,
                    pinnedNote = pinnedNotesMap[c.id]?.content,
                    notesCount = notesCountMap[c.id] ?: 0,
                    yesterdayDelivery = yDeliv,
                    paymentRisk = risk,
                    weeklyHistory = weeklyHistory,
                    weeklySummary = weeklySummary,
                    smartRoutineLiters = smartRoutine
                )
            }

            // 30-day average + 2L buffer auto opening stock unless manually overridden for this date
            val manualBuf = repository.getSetting("inv_opening_buffalo_$date")?.toDoubleOrNull()
            val manualCow = repository.getSetting("inv_opening_cow_$date")?.toDoubleOrNull()
            val autoStock = DairyAiPredictor.calculate30DayAutoOpeningStock(allDeliveries, date, bufferPerTypeLiters = 2.0)

            val bufOpening = manualBuf ?: autoStock.buffaloLiters
            val cowOpening = manualCow ?: autoStock.cowLiters
            val isAutoStock = manualBuf == null && manualCow == null

            val tomorrowStr = CalculationEngine.nextDayStr(date)
            val tomorrowForecast = DairyAiPredictor.forecastTomorrowDemand(activeCustomers, allDeliveries, tomorrowStr)

            BaseDailyData(
                date = date,
                activeCustomers = activeCustomers,
                todayDeliveries = todayDelivMap,
                todaySeparatePaymentsTotal = CalculationEngine.round2(todaySeparatePayments),
                profiles = profileMap,
                totalMarketDue = marketDue,
                totalCustomerAdvance = totalAdvance,
                totalPbsPending = sumPbs,
                routes = allRoutes,
                buffaloOpening = bufOpening,
                cowOpening = cowOpening,
                isAutoStock = isAutoStock,
                autoStockDays = autoStock.sampleDaysCount,
                tomorrowForecast = tomorrowForecast
            )
        }
    }

    private data class FilterState(
        val query: String,
        val filter: DailyFilter,
        val routeFilter: String,
        val showMotivation: Boolean
    )

    private data class InputState(
        val quantities: Map<Long, String>,
        val cashInputs: Map<Long, String>,
        val onlineInputs: Map<Long, String>,
        val skippedIds: List<Long>
    )

    private val filterFlow = combine(
        _searchQuery,
        _activeFilter,
        _selectedRouteId,
        _showMotivation
    ) { q, f, r, m ->
        FilterState(q, f, r, m)
    }

    private val inputFlow = combine(
        _quantities,
        _cashInputs,
        _onlineInputs,
        _skippedCustomerIds
    ) { q, c, o, s ->
        InputState(q, c, o, s)
    }

    val uiState: StateFlow<DailyTaskUiState> = combine(
        baseDataFlow,
        filterFlow,
        inputFlow
    ) { base, filters, inputs ->
        val query = filters.query
        val filter = filters.filter
        val routeFilter = filters.routeFilter
        val showMotiv = filters.showMotivation
        val quantities = inputs.quantities
        val cashInputs = inputs.cashInputs
        val onlineInputs = inputs.onlineInputs
        val skippedIds = inputs.skippedIds
        val skippedSet = skippedIds.toSet()

        var sumMilk = 0.0
        var sumBill = 0.0
        var sumCash = 0.0
        var sumOnline = 0.0
        var completed = 0
        var pending = 0
        var naga = 0
        var altOffCount = 0

        var bufDeliv = 0.0
        var cowDeliv = 0.0
        var r70 = 0.0
        var r65 = 0.0
        var r60 = 0.0
        var rOther = 0.0

        val routesMap = base.routes.associateBy { it.id }
        val activeCustomers = base.activeCustomers
        val matchedCards = ArrayList<DailyCustomerCardItem>(activeCustomers.size)
        val allDueCustomers = ArrayList<DailyCustomerCardItem>()

        var routeTotal = 0
        var routeDelivered = 0
        var routePending = 0
        var routeNaga = 0

        val qTrimmed = query.trim()

        for ((idx, c) in activeCustomers.withIndex()) {
            val d = base.todayDeliveries[c.id]
            val isDone = d != null && !d.isVoid && d.status == "delivered"
            val isNaga = d != null && !d.isVoid && (d.status == "skipped" || d.status == "naga")
            val isAltOff = CalculationEngine.isOffDay(c, base.date)

            if (isAltOff && !isDone && !isNaga) {
                altOffCount++
            }

            val statusText = when {
                isDone -> "DONE"
                isNaga -> "NAGA"
                isAltOff -> "ALTERNATE"
                c.isActive == 0 -> "PAUSED"
                else -> "PENDING"
            }

            if (isDone && d != null) {
                completed++
                sumMilk += d.liters
                sumBill += d.totalAmount
                sumCash += d.paidCash
                sumOnline += d.paidOnline
                if (d.milkType == "गाय") cowDeliv += d.liters else bufDeliv += d.liters
                when (d.rate) {
                    70.0 -> r70 += d.liters
                    65.0 -> r65 += d.liters
                    60.0 -> r60 += d.liters
                    else -> rOther += d.liters
                }
            } else if (isNaga) {
                naga++
            } else if (!isAltOff && c.isActive == 1) {
                pending++
            }

            if (routeFilter == "ALL" || c.routeId == routeFilter) {
                routeTotal++
                if (isDone) routeDelivered++
                else if (isNaga) routeNaga++
                else if (!isAltOff && c.isActive == 1) routePending++
            }

            val rName = routesMap[c.routeId]?.name ?: "Main Route"
            val profile = base.profiles[c.id]

            val applicableRate = when {
                c.billingType == "daily_cash" -> if (c.ratePerLiter > 0) c.ratePerLiter else 60.0
                c.ratePerLiter > 0 -> c.ratePerLiter
                else -> 0.0
            }

            val existingQuantityStr = quantities[c.id]
            val milkQuantity = when {
                existingQuantityStr != null -> existingQuantityStr.toDoubleOrNull() ?: 0.0
                d != null && d.status == "delivered" -> d.liters
                else -> c.defaultLiters
            }
            val milkInputStr = existingQuantityStr ?: if (d != null && d.status == "delivered") {
                "%.2f".format(Locale.US, d.liters)
            } else {
                "%.2f".format(Locale.US, c.defaultLiters)
            }

            val existingCashStr = cashInputs[c.id]
            val cashPaid = when {
                existingCashStr != null -> existingCashStr.toDoubleOrNull() ?: 0.0
                d != null -> d.paidCash
                else -> 0.0
            }
            val cashInputStr = existingCashStr ?: if (d != null && d.paidCash > 0) {
                "%.0f".format(Locale.US, d.paidCash)
            } else ""

            val existingOnlineStr = onlineInputs[c.id]
            val onlinePaid = when {
                existingOnlineStr != null -> existingOnlineStr.toDoubleOrNull() ?: 0.0
                d != null -> d.paidOnline
                else -> 0.0
            }
            val onlineInputStr = existingOnlineStr ?: if (d != null && d.paidOnline > 0) {
                "%.0f".format(Locale.US, d.paidOnline)
            } else ""

            val prevDue = profile?.prevDue ?: 0.0
            val todayBill = CalculationEngine.round2(milkQuantity * applicableRate)
            val totalReq = CalculationEngine.round2(todayBill + prevDue)
            val totalPaidNow = CalculationEngine.round2(cashPaid + onlinePaid)
            val net = CalculationEngine.round2(totalReq - totalPaidNow)
            val remDue = if (net > 0) net else 0.0
            val advance = if (net < 0) CalculationEngine.round2(-net) else 0.0

            val suggestedMilk = if (totalPaidNow > 0 && applicableRate > 0) {
                CalculationEngine.suggestMilkFromCash(totalPaidNow, applicableRate)
            } else null

            val yDeliv = profile?.yesterdayDelivery
            val yLiters = if (yDeliv != null && yDeliv.status == "delivered") yDeliv.liters else null
            val yBill = if (yDeliv != null && yDeliv.status == "delivered") yDeliv.totalAmount else null
            val yCash = yDeliv?.totalPaid
            val yNaga = yDeliv?.status == "skipped" || yDeliv?.status == "naga"

            val anomalyHint = if (!isNaga) {
                DairyAiPredictor.detectMilkQuantityAnomaly(c, milkQuantity, profile?.weeklySummary)
            } else null

            val cardItem = DailyCustomerCardItem(
                customer = c,
                delivery = d,
                isDone = isDone,
                isNaga = isNaga,
                isAlternateOff = isAltOff,
                statusText = statusText,
                applicableRate = applicableRate,
                currentMilkInput = milkInputStr,
                currentCashInput = cashInputStr,
                todayBill = todayBill,
                prevDue = prevDue,
                totalRequired = totalReq,
                remainingDue = remDue,
                advance = advance,
                lastPaymentDate = profile?.lastPayment?.date,
                lastPaymentAmount = profile?.lastPayment?.amount,
                lastPaymentMode = profile?.lastPayment?.mode,
                pbsPending = profile?.pbsPending ?: 0.0,
                suggestedMilkFromCash = suggestedMilk,
                hasUnsavedChanges = existingQuantityStr != null || existingCashStr != null || existingOnlineStr != null,
                routeIndex = idx,
                pinnedNote = profile?.pinnedNote,
                notesCount = profile?.notesCount ?: 0,
                routeId = c.routeId,
                routeName = rName,
                yesterdayDeliveredLiters = yLiters,
                yesterdayBill = yBill,
                yesterdayPaidCash = yCash,
                yesterdayWasNaga = yNaga,
                paymentRiskAlert = profile?.paymentRisk?.alertMessage,
                isHighPaymentRisk = profile?.paymentRisk?.isHighRisk ?: false,
                weeklyHistory = profile?.weeklyHistory ?: emptyList(),
                currentOnlineInput = onlineInputStr,
                paidOnlineAmount = onlinePaid,
                smartRoutineSuggestedLiters = profile?.smartRoutineLiters,
                isSkippedLater = c.id in skippedSet,
                weeklySummary = profile?.weeklySummary,
                dudhAnomalyHint = anomalyHint
            )

            if ((profile?.currentBal ?: 0.0) > 0.0 || remDue > 0.0) {
                allDueCustomers.add(cardItem)
            }

            if (routeFilter != "ALL" && c.routeId != routeFilter) {
                continue
            }

            val matchesQuery = qTrimmed.isBlank() ||
                c.name.contains(qTrimmed, ignoreCase = true) ||
                c.id.toString() == qTrimmed ||
                c.phone.contains(qTrimmed) ||
                c.mohalla.contains(qTrimmed, ignoreCase = true) ||
                c.landmark.contains(qTrimmed, ignoreCase = true) ||
                rName.contains(qTrimmed, ignoreCase = true) ||
                (profile?.pinnedNote != null && profile.pinnedNote.contains(qTrimmed, ignoreCase = true))

            if (!matchesQuery) continue

            val matchesFilter = when (filter) {
                DailyFilter.ALL -> true
                DailyFilter.PENDING -> !isDone && !isNaga && !isAltOff && c.isActive == 1
                DailyFilter.DONE -> isDone
                DailyFilter.NAGA -> isNaga
                DailyFilter.ALTERNATE -> isAltOff
                DailyFilter.PAYMENT_PENDING -> todayBill > 0 && totalPaidNow == 0.0
                DailyFilter.DUE -> remDue > 0 || (profile?.currentBal ?: 0.0) > 0
                DailyFilter.ADVANCE -> advance > 0 || (profile?.currentBal ?: 0.0) < 0
            }

            if (matchesFilter) {
                matchedCards.add(cardItem)
            }
        }

        val orderedCards = if (skippedSet.isEmpty()) {
            matchedCards
        } else {
            val nonSkipped = matchedCards.filter { !it.isSkippedLater }
            val skipped = matchedCards.filter { it.isSkippedLater }
            nonSkipped + skipped
        }

        val topDue5 = allDueCustomers
            .sortedByDescending { it.remainingDue.coerceAtLeast(it.prevDue) }
            .take(5)

        val routeProgressPercent = if (routeTotal > 0) ((routeDelivered.toDouble() / routeTotal) * 100).toInt() else 0
        val activeRouteName = if (routeFilter == "ALL") "All Routes" else routesMap[routeFilter]?.name ?: "Route"
        val progressInfo = RouteProgressInfo(
            routeId = routeFilter,
            routeName = activeRouteName,
            totalCustomers = routeTotal,
            deliveredCount = routeDelivered,
            pendingCount = routePending,
            nagaCount = routeNaga,
            percentComplete = routeProgressPercent
        )

        val totalCollectedNow = CalculationEngine.round2(sumCash + sumOnline + base.todaySeparatePaymentsTotal)
        val motiv = when {
            completed == 0 && pending > 0 -> "आज $pending डिलीवरी बाकी हैं। पहला ग्राहक शुरू करें!"
            pending == 0 && completed > 0 -> "शानदार! आज की सभी $completed डिलीवरी पूरी हो गईं ✓"
            else -> "आज $completed/${completed + pending} पूरी • $pending बाकी • वसूली ₹%,d".format(Locale.ENGLISH, totalCollectedNow.toLong())
        }

        val bufOpening = base.buffaloOpening
        val cowOpening = base.cowOpening
        val bufDelivRounded = CalculationEngine.round2(bufDeliv)
        val cowDelivRounded = CalculationEngine.round2(cowDeliv)
        val bufRem = CalculationEngine.round2((bufOpening - bufDelivRounded).coerceAtLeast(0.0))
        val cowRem = CalculationEngine.round2((cowOpening - cowDelivRounded).coerceAtLeast(0.0))
        val loadedCan = CalculationEngine.round2(bufOpening + cowOpening)
        val remainingCan = CalculationEngine.round2(bufRem + cowRem)
        val isShortage = (bufRem < 5.0 || cowRem < 2.0 || remainingCan < 10.0) && pending > 0

        DailyTaskUiState(
            selectedDate = base.date,
            searchQuery = query,
            activeFilter = filter,
            customerCards = orderedCards,
            totalMilk = CalculationEngine.round2(sumMilk),
            totalBill = CalculationEngine.round2(sumBill),
            totalCashCollected = CalculationEngine.round2(sumCash),
            completedCount = completed,
            pendingCount = pending,
            nagaCount = naga,
            totalMarketDue = CalculationEngine.round2(base.totalMarketDue),
            totalPbsPending = CalculationEngine.round2(base.totalPbsPending),
            isLoading = false,
            allActiveCustomers = activeCustomers,
            availableRoutes = base.routes,
            selectedRouteId = routeFilter,
            routeProgress = progressInfo,
            motivationText = motiv,
            showMotivation = showMotiv,
            loadedCanLiters = loadedCan,
            remainingCanLiters = remainingCan,
            isCanShortageWarning = isShortage,
            tomorrowDemand = base.tomorrowForecast,
            buffaloOpening = bufOpening,
            buffaloDelivered = bufDelivRounded,
            buffaloRemaining = bufRem,
            cowOpening = cowOpening,
            cowDelivered = cowDelivRounded,
            cowRemaining = cowRem,
            rate70Liters = CalculationEngine.round2(r70),
            rate65Liters = CalculationEngine.round2(r65),
            rate60Liters = CalculationEngine.round2(r60),
            rateOtherLiters = CalculationEngine.round2(rOther),
            totalOnlineCollected = CalculationEngine.round2(sumOnline),
            alternateOffCount = altOffCount,
            totalCustomerAdvance = CalculationEngine.round2(base.totalCustomerAdvance),
            skippedCustomerIds = skippedIds,
            isAutoStockCalculated = base.isAutoStock,
            autoStockSampleDays = base.autoStockDays,
            todaySeparateDuePayments = base.todaySeparatePaymentsTotal,
            topPendingDueCustomers = topDue5
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DailyTaskUiState(isLoading = true)
        )

    fun setOpeningInventory(buffalo: Double, cow: Double, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            repository.setSetting("inv_opening_buffalo_$date", "%.2f".format(Locale.US, buffalo))
            repository.setSetting("inv_opening_cow_$date", "%.2f".format(Locale.US, cow))
            val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())
            repository.setSetting("inv_audit_${date}_${System.currentTimeMillis()}", "Set opening: Buffalo=${buffalo}L, Cow=${cow}L at $nowStr")
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun selectRouteFilter(routeId: String) {
        _selectedRouteId.value = routeId
    }

    fun toggleMotivation(show: Boolean) {
        _showMotivation.value = show
    }

    fun recordOneTapPayment(
        customerId: Long,
        amount: Double,
        mode: String = "Cash",
        note: String = "Quick Due Payment",
        onSuccess: (() -> Unit)? = null
    ) {
        val now = System.currentTimeMillis()
        if (now - lastPaymentActionTime < 1500L) return
        lastPaymentActionTime = now

        viewModelScope.launch {
            val id = "pay_ot_${now}_$customerId"
            val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
            val payment = PaymentEntity(
                id = id,
                customerId = customerId,
                date = _selectedDate.value,
                amount = amount,
                paymentMode = mode,
                paymentSubtype = "Quick Payment",
                note = note,
                createdAt = nowStr,
                isVoid = false
            )
            repository.savePayment(payment)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun saveCustomerNote(
        customerId: Long,
        content: String,
        category: String = "General",
        isPinned: Boolean = false,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
            val noteId = "note_${System.currentTimeMillis()}_$customerId"
            val note = CustomerNoteEntity(
                id = noteId,
                customerId = customerId,
                content = content.trim(),
                category = category,
                isPinned = isPinned,
                createdAt = nowStr,
                updatedAt = nowStr
            )
            repository.saveNote(note)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun getNotesForCustomer(customerId: Long): Flow<List<CustomerNoteEntity>> {
        return repository.getNotesForCustomer(customerId)
    }

    fun togglePinCustomerNote(note: CustomerNoteEntity, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
            val updated = note.copy(isPinned = !note.isPinned, updatedAt = nowStr)
            repository.saveNote(updated)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun deleteCustomerNote(noteId: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun updateCustomerRate(customerId: Long, newRate: Double, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val cust = repository.getCustomerByIdDirect(customerId) ?: return@launch
            val updated = cust.copy(ratePerLiter = newRate)
            repository.saveCustomer(updated)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun saveRoute(route: RouteEntity, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveRoute(route)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun deleteRoute(routeId: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteRoute(routeId)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun assignCustomerToRoute(customerId: Long, routeId: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.assignCustomerToRoute(customerId, routeId)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun onDateSelected(newDate: String) {
        _selectedDate.value = newDate
        _quantities.value = emptyMap()
        _cashInputs.value = emptyMap()
        _onlineInputs.value = emptyMap()
        _skippedCustomerIds.value = emptyList()
    }

    fun onPreviousDay() {
        onDateSelected(CalculationEngine.prevDayStr(_selectedDate.value))
    }

    fun onNextDay() {
        onDateSelected(CalculationEngine.nextDayStr(_selectedDate.value))
    }

    fun onSearchQueryChanged(q: String) {
        _searchQuery.value = q
    }

    fun onFilterSelected(f: DailyFilter) {
        _activeFilter.value = f
    }

    fun onQuantityChanged(customerId: Long, text: String) {
        val current = _quantities.value.toMutableMap()
        current[customerId] = text
        _quantities.value = current
    }

    fun adjustMilkDelta(customerId: Long, currentLiters: Double, delta: Double) {
        val nextVal = (currentLiters + delta).coerceAtLeast(0.0)
        onQuantityChanged(customerId, "%.2f".format(Locale.US, nextVal))
    }

    fun onCashChanged(customerId: Long, text: String) {
        val current = _cashInputs.value.toMutableMap()
        current[customerId] = text
        _cashInputs.value = current
    }

    /**
     * Additive Cash helper: tapping ₹50 twice yields ₹100; -₹10 reduces safely down to 0.
     */
    fun addCashDelta(customerId: Long, currentCash: Double, delta: Double) {
        val nextVal = CalculationEngine.round2((currentCash + delta).coerceAtLeast(0.0))
        onCashChanged(customerId, if (nextVal > 0) "%.0f".format(Locale.US, nextVal) else "")
    }

    fun onOnlineCashChanged(customerId: Long, text: String) {
        val current = _onlineInputs.value.toMutableMap()
        current[customerId] = text
        _onlineInputs.value = current
    }

    fun applySplitHalfPayment(customerId: Long, targetAmount: Double) {
        val safeTarget = targetAmount.coerceAtLeast(0.0)
        val cashHalf = CalculationEngine.round2(safeTarget / 2.0)
        val onlineHalf = CalculationEngine.round2(safeTarget - cashHalf)
        onCashChanged(customerId, if (cashHalf > 0) "%.0f".format(Locale.US, cashHalf) else "")
        onOnlineCashChanged(customerId, if (onlineHalf > 0) "%.0f".format(Locale.US, onlineHalf) else "")
    }

    fun applyFullOnlinePayment(customerId: Long, targetAmount: Double) {
        val safeTarget = targetAmount.coerceAtLeast(0.0)
        onCashChanged(customerId, "")
        onOnlineCashChanged(customerId, if (safeTarget > 0) "%.0f".format(Locale.US, safeTarget) else "")
    }

    fun useSuggestedMilk(customerId: Long, suggestedLiters: Double) {
        onQuantityChanged(customerId, "%.2f".format(Locale.US, suggestedLiters))
    }

    fun updatePbsPending(customerId: Long, amount: Double) {
        viewModelScope.launch {
            repository.setPbsPending(customerId, amount)
            _refreshTrigger.value++
        }
    }

    fun requestConfirmSave(item: DailyCustomerCardItem) {
        _pendingConfirmItem.value = item
    }

    fun dismissConfirmDialog() {
        _pendingConfirmItem.value = null
    }

    private suspend fun savePaymentShortfallOrAdvanceNote(
        customerId: Long,
        date: String,
        bill: Double,
        totalPaid: Double
    ) {
        if (totalPaid <= 0.0 || totalPaid == bill) return
        val dateDisplay = CalculationEngine.formatDateDisplay(date)
        val noteText = if (totalPaid < bill) {
            val shortfall = CalculationEngine.round2(bill - totalPaid)
            "💰 भुगतान शेष ($dateDisplay): दूध बिल ₹%.0f में से ₹%.0f प्राप्त। शेष ₹%.0f कल के लिए बाकी।".format(bill, totalPaid, shortfall)
        } else {
            val advance = CalculationEngine.round2(totalPaid - bill)
            "🟢 अग्रिम जमा ($dateDisplay): बिल ₹%.0f पर ₹%.0f प्राप्त (₹%.0f अग्रिम जमा)।".format(bill, totalPaid, advance)
        }
        val noteId = "note_${System.currentTimeMillis()}_$customerId"
        val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
        repository.saveNote(
            CustomerNoteEntity(
                id = noteId,
                customerId = customerId,
                content = noteText,
                category = "Payment",
                isPinned = false, // Keep Runner card pin box clean for true delivery instructions
                createdAt = nowStr,
                updatedAt = nowStr
            )
        )
    }

    private fun clearTransientCustomerState(customerId: Long) {
        _quantities.value = _quantities.value - customerId
        _cashInputs.value = _cashInputs.value - customerId
        _onlineInputs.value = _onlineInputs.value - customerId
        _skippedCustomerIds.value = _skippedCustomerIds.value.filter { it != customerId }
    }

    fun confirmAndSaveTransaction(itemToSave: DailyCustomerCardItem? = null, onSuccess: (() -> Unit)? = null) {
        val item = itemToSave ?: _pendingConfirmItem.value ?: return
        viewModelScope.launch {
            val date = _selectedDate.value
            val liters = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters
            val rate = item.applicableRate
            val bill = CalculationEngine.round2(liters * rate)
            val cash = item.currentCashInput.toDoubleOrNull() ?: 0.0
            val online = item.currentOnlineInput.toDoubleOrNull() ?: 0.0
            val totalPaid = CalculationEngine.round2(cash + online)

            val now = Date()
            val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now)

            val existing = repository.getDeliveryForCustomerAndDate(item.customer.id, date)
            val deliveryId = existing?.id ?: item.delivery?.id ?: "d_${date}_${item.customer.id}"

            val delivery = DeliveryEntity(
                id = deliveryId,
                customerId = item.customer.id,
                date = date,
                deliveryTime = timeStr,
                milkType = item.customer.milkType,
                liters = liters,
                rate = rate,
                totalAmount = bill,
                paidCash = cash,
                paidOnline = online,
                totalPaid = totalPaid,
                status = "delivered",
                note = "Daily Delivery",
                isVoid = false
            )

            repository.saveDelivery(delivery)
            savePaymentShortfallOrAdvanceNote(item.customer.id, date, bill, totalPaid)

            clearTransientCustomerState(item.customer.id)
            _pendingConfirmItem.value = null
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun markNaga(item: DailyCustomerCardItem, reason: String = "", onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val existing = repository.getDeliveryForCustomerAndDate(item.customer.id, date)
            val deliveryId = existing?.id ?: item.delivery?.id ?: "d_${date}_${item.customer.id}"
            val finalNote = if (reason.isNotBlank()) "नागा: $reason" else "Naga (Skipped)"
            val delivery = DeliveryEntity(
                id = deliveryId,
                customerId = item.customer.id,
                date = date,
                deliveryTime = "",
                milkType = item.customer.milkType,
                liters = 0.0,
                rate = item.applicableRate,
                totalAmount = 0.0,
                paidCash = 0.0,
                paidOnline = 0.0,
                totalPaid = 0.0,
                status = "skipped",
                note = finalNote,
                isVoid = false
            )
            repository.saveDelivery(delivery)
            clearTransientCustomerState(item.customer.id)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun markAlternate(item: DailyCustomerCardItem, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val existing = repository.getDeliveryForCustomerAndDate(item.customer.id, date)
            val deliveryId = existing?.id ?: item.delivery?.id ?: "d_${date}_${item.customer.id}"
            val delivery = DeliveryEntity(
                id = deliveryId,
                customerId = item.customer.id,
                date = date,
                deliveryTime = "",
                milkType = item.customer.milkType,
                liters = 0.0,
                rate = item.applicableRate,
                totalAmount = 0.0,
                paidCash = 0.0,
                paidOnline = 0.0,
                totalPaid = 0.0,
                status = "skipped",
                note = "Alternate Day Off",
                isVoid = false
            )
            repository.saveDelivery(delivery)
            clearTransientCustomerState(item.customer.id)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun saveRouteOrder(reorderedCustomers: List<CustomerEntity>, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val updates = reorderedCustomers.mapIndexed { index, cust ->
                Pair(cust.id, index)
            }
            repository.updateCustomerRouteOrders(updates)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun addQuickCustomerAndDeliver(
        name: String,
        liters: Double,
        rate: Double,
        cash: Double,
        phone: String = "",
        milkType: String = "भैंस",
        saveAsRegular: Boolean = false,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val nextId = repository.getNextCustomerId()
            val displayName = name.ifBlank { "नकद ग्राहक #$nextId" }
            val today = _selectedDate.value
            val currentCustomers = repository.getAllActiveCustomersDirect()
            val maxRoute = currentCustomers.maxOfOrNull { it.routeOrder } ?: 0

            val newCustomer = CustomerEntity(
                id = nextId,
                name = displayName,
                phone = phone,
                mohalla = "नकद",
                landmark = if (!saveAsRegular) "नकद/Guest" else "",
                milkType = milkType,
                defaultLiters = liters,
                ratePerLiter = rate,
                billingType = "daily_cash",
                deliveryFrequency = "daily",
                isActive = 1,
                isArchived = 0,
                routeOrder = maxRoute + 1,
                createdAt = today
            )
            repository.saveCustomer(newCustomer)

            val now = Date()
            val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now)
            val bill = CalculationEngine.round2(liters * rate)

            val delivery = DeliveryEntity(
                id = "d_${today}_${nextId}",
                customerId = nextId,
                date = today,
                deliveryTime = timeStr,
                milkType = milkType,
                liters = liters,
                rate = rate,
                totalAmount = bill,
                paidCash = cash,
                paidOnline = 0.0,
                totalPaid = cash,
                status = "delivered",
                note = if (saveAsRegular) "First Regular Delivery" else "Quick Cash Sale",
                isVoid = false
            )
            repository.saveDelivery(delivery)

            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun recordDueSettlement(
        customerId: Long,
        amountToSettle: Double,
        mode: String,
        note: String,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val id = "pay_settle_${System.currentTimeMillis()}_$customerId"
            val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
            val payment = PaymentEntity(
                id = id,
                customerId = customerId,
                date = _selectedDate.value,
                amount = amountToSettle,
                paymentMode = mode,
                paymentSubtype = "Due Settlement",
                note = note.ifBlank { "Due Settlement / Adjustment" },
                createdAt = nowStr,
                isVoid = false
            )
            repository.savePayment(payment)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun recordDueAdjustment(
        customerId: Long,
        currentBalance: Double,
        targetDue: Double,
        mode: String = "Adjustment",
        note: String = "",
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val delta = CalculationEngine.round2(currentBalance - targetDue)
            if (delta != 0.0) {
                val id = "adj_${System.currentTimeMillis()}_$customerId"
                val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
                val adjDate = CalculationEngine.prevDayStr(_selectedDate.value)
                val payment = PaymentEntity(
                    id = id,
                    customerId = customerId,
                    date = adjDate,
                    amount = delta,
                    paymentMode = mode,
                    paymentSubtype = "Settlement",
                    note = note.ifBlank { "Reconciliation: Due ₹${CalculationEngine.formatMoney(currentBalance)} -> ₹${CalculationEngine.formatMoney(targetDue)}" },
                    createdAt = nowStr,
                    isVoid = false
                )
                repository.savePayment(payment)
            }
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun recordAdvanceAdjustment(
        customerId: Long,
        currentAdvance: Double,
        targetAdvance: Double,
        mode: String = "AdvanceAdjustment",
        note: String = "",
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val delta = CalculationEngine.round2(targetAdvance - currentAdvance)
            if (delta != 0.0) {
                val id = "adv_${System.currentTimeMillis()}_$customerId"
                val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())
                val adjDate = CalculationEngine.prevDayStr(_selectedDate.value)
                val payment = PaymentEntity(
                    id = id,
                    customerId = customerId,
                    date = adjDate,
                    amount = delta,
                    paymentMode = mode,
                    paymentSubtype = "Advance",
                    note = note.ifBlank { "Advance Adjusted: ₹${CalculationEngine.formatMoney(currentAdvance)} -> ₹${CalculationEngine.formatMoney(targetAdvance)}" },
                    createdAt = nowStr,
                    isVoid = false
                )
                repository.savePayment(payment)
            }
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun updateCustomerMaster(customer: CustomerEntity, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveCustomer(customer)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun saveDeliveryWithCustomBill(
        item: DailyCustomerCardItem,
        customBill: Double?,
        customCash: Double?,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val liters = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters
            val rate = item.applicableRate
            val calcBill = CalculationEngine.round2(liters * rate)
            val finalBill = customBill ?: calcBill
            val cash = customCash ?: (item.currentCashInput.toDoubleOrNull() ?: 0.0)
            val online = item.currentOnlineInput.toDoubleOrNull() ?: 0.0
            val totalPaid = CalculationEngine.round2(cash + online)

            val now = Date()
            val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now)

            val existing = repository.getDeliveryForCustomerAndDate(item.customer.id, date)
            val deliveryId = existing?.id ?: item.delivery?.id ?: "d_${date}_${item.customer.id}"

            val note = if (customBill != null && customBill != calcBill) {
                "Manual Bill Override: ₹$customBill (Calc: ₹$calcBill)"
            } else "Daily Delivery"

            val delivery = DeliveryEntity(
                id = deliveryId,
                customerId = item.customer.id,
                date = date,
                deliveryTime = timeStr,
                milkType = item.customer.milkType,
                liters = liters,
                rate = rate,
                totalAmount = finalBill,
                paidCash = cash,
                paidOnline = online,
                totalPaid = totalPaid,
                status = "delivered",
                note = note,
                isVoid = false
            )

            repository.saveDelivery(delivery)
            savePaymentShortfallOrAdvanceNote(item.customer.id, date, finalBill, totalPaid)

            clearTransientCustomerState(item.customer.id)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun undoLastDeliveryAction(customerId: Long, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val existing = repository.getDeliveryForCustomerAndDate(customerId, date)
            if (existing != null && !existing.isVoid) {
                repository.voidDelivery(existing.id)
            }
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun updatePbsWithHistory(
        customerId: Long,
        currentAmt: Double,
        newAmt: Double,
        reason: String,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            repository.setPbsPending(customerId, newAmt)
            val existingJson = repository.getSetting("pbs_history_$customerId") ?: "[]"
            val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
            val delta = CalculationEngine.round2(newAmt - currentAmt)
            val newEntry = JsonObject().apply {
                addProperty("timestamp", nowStr)
                addProperty("oldAmount", currentAmt)
                addProperty("newAmount", newAmt)
                addProperty("delta", delta)
                addProperty("reason", reason.ifBlank { "PBS Adjustment" })
            }
            val array = try {
                Gson().fromJson(existingJson, JsonArray::class.java) ?: JsonArray()
            } catch (e: Exception) {
                JsonArray()
            }
            array.add(newEntry)
            repository.setSetting("pbs_history_$customerId", array.toString())
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    suspend fun getPbsHistory(customerId: Long): List<PbsHistoryItem> {
        val rawJson = repository.getSetting("pbs_history_$customerId") ?: return emptyList()
        return try {
            val list = mutableListOf<PbsHistoryItem>()
            val array = Gson().fromJson(rawJson, JsonArray::class.java) ?: return emptyList()
            for (elem in array) {
                if (elem.isJsonObject) {
                    val obj = elem.asJsonObject
                    list.add(
                        PbsHistoryItem(
                            timestamp = obj.get("timestamp")?.asString ?: "",
                            oldAmount = obj.get("oldAmount")?.asDouble ?: 0.0,
                            newAmount = obj.get("newAmount")?.asDouble ?: 0.0,
                            delta = obj.get("delta")?.asDouble ?: 0.0,
                            reason = obj.get("reason")?.asString ?: ""
                        )
                    )
                }
            }
            list.reversed()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun executeAiMunshiCommand(
        cmd: DairyAiMunshiCommand,
        onSuccess: (() -> Unit)? = null,
        onError: ((String) -> Unit)? = null
    ) {
        val cust = cmd.matchedCustomer
        if (cust == null) {
            onError?.invoke("ग्राहक नहीं चुना गया")
            return
        }

        viewModelScope.launch {
            val date = _selectedDate.value
            val now = Date()
            val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now)
            val nowStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(now)

            val cashAmt = cmd.cash ?: 0.0
            val onlineAmt = cmd.onlineCash ?: 0.0
            val totalPaymentAmt = CalculationEngine.round2(cashAmt + onlineAmt)

            if (cmd.isQuickPaymentOnly && totalPaymentAmt > 0) {
                repository.savePayment(
                    PaymentEntity(
                        id = "pay_ai_${System.currentTimeMillis()}_${cust.id}",
                        customerId = cust.id,
                        date = date,
                        amount = totalPaymentAmt,
                        paymentMode = "Cash",
                        paymentSubtype = "AI Munshi Payment",
                        note = "AI Munshi: ${cmd.rawText}",
                        createdAt = nowStr,
                        isVoid = false
                    )
                )
                _refreshTrigger.value++
                onSuccess?.invoke()
                return@launch
            }

            val existing = repository.getDeliveryForCustomerAndDate(cust.id, date)
            val deliveryId = existing?.id ?: "d_${date}_${cust.id}"

            val delivery = if (cmd.isNaga) {
                DeliveryEntity(
                    id = deliveryId,
                    customerId = cust.id,
                    date = date,
                    deliveryTime = "",
                    milkType = cust.milkType,
                    liters = 0.0,
                    rate = if (cust.ratePerLiter > 0) cust.ratePerLiter else 60.0,
                    totalAmount = 0.0,
                    paidCash = totalPaymentAmt,
                    paidOnline = 0.0,
                    totalPaid = totalPaymentAmt,
                    status = "skipped",
                    note = "AI Munshi: Naga (Skipped)",
                    isVoid = false
                )
            } else {
                val liters = cmd.liters ?: cust.defaultLiters
                val rate = if (cust.ratePerLiter > 0) cust.ratePerLiter else 60.0
                val bill = CalculationEngine.round2(liters * rate)
                DeliveryEntity(
                    id = deliveryId,
                    customerId = cust.id,
                    date = date,
                    deliveryTime = timeStr,
                    milkType = cust.milkType,
                    liters = liters,
                    rate = rate,
                    totalAmount = bill,
                    paidCash = totalPaymentAmt,
                    paidOnline = 0.0,
                    totalPaid = totalPaymentAmt,
                    status = "delivered",
                    note = "AI Munshi: ${cmd.rawText}",
                    isVoid = false
                )
            }

            repository.saveDelivery(delivery)
            clearTransientCustomerState(cust.id)
            _refreshTrigger.value++
            onSuccess?.invoke()
        }
    }

    fun generateDailyReportPdf(
        context: Context,
        onResult: (PdfReportGenerator.PdfResult) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val date = _selectedDate.value
                val customers = repository.getAllCustomersDirect()
                val deliveries = repository.getAllDeliveriesDirect()
                val payments = repository.getAllPaymentsDirect()
                val pbsMap = repository.getAllPbsMap()
                val res = PdfReportGenerator.generateDailyReportPdf(context, date, customers, deliveries, payments, pbsMap)
                withContext(Dispatchers.Main) {
                    onResult(res)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(PdfReportGenerator.PdfResult(false, "त्रुटि: ${e.message}"))
                }
            }
        }
    }
}
