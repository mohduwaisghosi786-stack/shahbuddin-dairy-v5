package com.shahbuddindairy.app.ai

import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.data.model.DeliveryEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

data class DemandForecast(
    val totalLiters: Double,
    val buffaloLiters: Double,
    val cowLiters: Double,
    val totalScheduledCustomers: Int,
    val alternateScheduledCount: Int,
    val alternateSkippedCount: Int,
    val explanation: String
)

data class CustomerPaymentRisk(
    val customerId: Long,
    val customerName: String,
    val totalDue: Double,
    val consecutiveUnpaidDays: Int,
    val isHighRisk: Boolean,
    val alertMessage: String
)

data class DayHistoryPoint(
    val date: String,
    val dayLabel: String,
    val liters: Double,
    val isNaga: Boolean,
    val hasRecord: Boolean
)

data class WeeklyCustomerSummary(
    val totalLiters: Double,
    val avgLiters: Double,
    val nagaCount: Int
)

data class AutoOpeningStock(
    val buffaloLiters: Double,
    val cowLiters: Double,
    val sampleDaysCount: Int
)

/**
 * 100% Offline, Deterministic Local AI Analytics & Prediction Suite.
 * Uses thread-safe java.time.LocalDate and pre-indexed customer lists for zero-lag execution.
 */
object DairyAiPredictor {

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val shortDayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.US)

    private fun parseDateSafe(dateStr: String): LocalDate? {
        return try {
            LocalDate.parse(dateStr.take(10), isoFormatter)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Computes automatic morning opening stock from the last 30 days' delivered Buffalo & Cow averages + 2L buffer.
     */
    fun calculate30DayAutoOpeningStock(
        allDeliveries: List<DeliveryEntity>,
        targetDate: String,
        bufferPerTypeLiters: Double = 2.0
    ): AutoOpeningStock {
        val target = parseDateSafe(targetDate) ?: LocalDate.now()
        val windowStartStr = target.minusDays(30).format(isoFormatter)
        val targetStr = target.format(isoFormatter)

        val buffaloByDay = HashMap<String, Double>()
        val cowByDay = HashMap<String, Double>()
        val activeDays = HashSet<String>()

        for (d in allDeliveries) {
            if (d.isVoid || d.status != "delivered" || d.liters <= 0.0) continue
            if (d.date < windowStartStr || d.date >= targetStr) continue
            activeDays.add(d.date)
            if (d.milkType == "गाय" || d.milkType.contains("cow", ignoreCase = true)) {
                cowByDay[d.date] = (cowByDay[d.date] ?: 0.0) + d.liters
            } else {
                buffaloByDay[d.date] = (buffaloByDay[d.date] ?: 0.0) + d.liters
            }
        }

        if (activeDays.isEmpty()) {
            return AutoOpeningStock(buffaloLiters = 75.0, cowLiters = 10.0, sampleDaysCount = 0)
        }

        val dayCount = activeDays.size.toDouble()
        val bufAvg = buffaloByDay.values.sum() / dayCount
        val cowAvg = cowByDay.values.sum() / dayCount

        val bufWithBuffer = if (bufAvg > 0.0) roundToHalfLiter(bufAvg + bufferPerTypeLiters) else 0.0
        val cowWithBuffer = if (cowAvg > 0.0) roundToHalfLiter(cowAvg + bufferPerTypeLiters) else 0.0

        return AutoOpeningStock(
            buffaloLiters = bufWithBuffer,
            cowLiters = cowWithBuffer,
            sampleDaysCount = activeDays.size
        )
    }

    private fun roundToHalfLiter(v: Double): Double {
        return (v * 2.0).roundToInt() / 2.0
    }

    /**
     * Forecasts tomorrow's milk requirements based on customer schedules and alternate-day cycles.
     */
    fun forecastTomorrowDemand(
        customers: List<CustomerEntity>,
        recentDeliveries: List<DeliveryEntity>,
        targetDate: String // YYYY-MM-DD
    ): DemandForecast {
        var totalBuff = 0.0
        var totalCow = 0.0
        var scheduledCusts = 0
        var altScheduled = 0
        var altSkipped = 0

        val targetLocal = parseDateSafe(targetDate)

        for (cust in customers) {
            if (cust.isActive != 1 || cust.isArchived != 0) continue
            val isScheduled = isCustomerScheduledOnDate(cust, targetDate, targetLocal)
            if (isScheduled) {
                scheduledCusts++
                val liters = if (cust.defaultLiters > 0) cust.defaultLiters else 1.0
                if (cust.milkType.contains("गाय", ignoreCase = true) || cust.milkType.contains("cow", ignoreCase = true)) {
                    totalCow += liters
                } else {
                    totalBuff += liters
                }
                if (cust.deliveryFrequency == "alternate") altScheduled++
            } else {
                if (cust.deliveryFrequency == "alternate") altSkipped++
            }
        }

        val total = totalBuff + totalCow
        val explanation = "कल का अनुमानित लोड: %.1fL (भैंस: %.1fL • गाय: %.1fL) • %d ग्राहक (%d अल्टरनेट ऑफ़)"
            .format(Locale.ENGLISH, total, totalBuff, totalCow, scheduledCusts, altSkipped)

        return DemandForecast(
            totalLiters = total,
            buffaloLiters = totalBuff,
            cowLiters = totalCow,
            totalScheduledCustomers = scheduledCusts,
            alternateScheduledCount = altScheduled,
            alternateSkippedCount = altSkipped,
            explanation = explanation
        )
    }

    /**
     * Checks if a customer is scheduled for delivery on the given date based on their frequency and anchor.
     */
    fun isCustomerScheduledOnDate(
        customer: CustomerEntity,
        dateStr: String,
        parsedTargetDate: LocalDate? = null
    ): Boolean {
        if (customer.deliveryFrequency != "alternate") return true
        if (customer.frequencyAnchorDate.isBlank()) return true

        val anchor = parseDateSafe(customer.frequencyAnchorDate) ?: return true
        val target = parsedTargetDate ?: parseDateSafe(dateStr) ?: return true
        val diffDays = ChronoUnit.DAYS.between(anchor, target)
        return (diffDays % 2L) == 0L
    }

    /**
     * Evaluates payment risk across all deliveries (kept for backwards compatibility).
     */
    fun evaluatePaymentRisk(
        customer: CustomerEntity,
        currentDue: Double,
        recentDeliveries: List<DeliveryEntity>
    ): CustomerPaymentRisk? {
        if (currentDue <= 0.0) return null
        val custDeliveries = recentDeliveries.filter { it.customerId == customer.id }
        return evaluatePaymentRiskForCustomer(customer, currentDue, custDeliveries)
    }

    /**
     * O(K log K) fast overload highlighting 5+ day unpaid customers and high-due accounts.
     */
    fun evaluatePaymentRiskForCustomer(
        customer: CustomerEntity,
        currentDue: Double,
        customerDeliveries: List<DeliveryEntity>
    ): CustomerPaymentRisk? {
        if (currentDue <= 0.0) return null

        val custDeliveries = customerDeliveries
            .filter { !it.isVoid && it.status == "delivered" }
            .sortedByDescending { it.date }

        var consecutiveUnpaidDays = 0
        for (deliv in custDeliveries) {
            if (deliv.totalPaid == 0.0) {
                consecutiveUnpaidDays++
            } else {
                break
            }
        }

        val isHighRisk = currentDue >= 1000.0 || consecutiveUnpaidDays >= 5
        if (currentDue < 300.0 && consecutiveUnpaidDays < 3) return null

        val alertMsg = when {
            consecutiveUnpaidDays >= 5 -> "⚠️ $consecutiveUnpaidDays दिन से बकाया (₹%.0f) • तकादा करें".format(Locale.ENGLISH, currentDue)
            isHighRisk -> "⚠️ उधारी अलर्ट: ₹%.0f (%d दिन से बकाया)".format(Locale.ENGLISH, currentDue, consecutiveUnpaidDays)
            else -> "बाकी: ₹%.0f".format(Locale.ENGLISH, currentDue)
        }

        return CustomerPaymentRisk(
            customerId = customer.id,
            customerName = customer.name,
            totalDue = currentDue,
            consecutiveUnpaidDays = consecutiveUnpaidDays,
            isHighRisk = isHighRisk,
            alertMessage = alertMsg
        )
    }

    /**
     * Generates a 7-day delivery consumption history across all deliveries (kept for backwards compatibility).
     */
    fun get7DayHistory(
        customerId: Long,
        endDateStr: String,
        allDeliveries: List<DeliveryEntity>
    ): List<DayHistoryPoint> {
        val custDelivs = allDeliveries.filter { it.customerId == customerId }
        return get7DayHistoryForCustomer(endDateStr, custDelivs)
    }

    /**
     * O(K) fast overload accepting pre-filtered deliveries for a single customer with 3-char English day labels (MON/TUE...).
     */
    fun get7DayHistoryForCustomer(
        endDateStr: String,
        customerDeliveries: List<DeliveryEntity>
    ): List<DayHistoryPoint> {
        val endDate = parseDateSafe(endDateStr) ?: LocalDate.now()
        val delivMap = HashMap<String, DeliveryEntity>(customerDeliveries.size)
        for (d in customerDeliveries) {
            if (!d.isVoid) {
                delivMap[d.date] = d
            }
        }

        val list = ArrayList<DayHistoryPoint>(7)
        for (i in 6 downTo 0) {
            val targetDate = endDate.minusDays(i.toLong())
            val dStr = targetDate.format(isoFormatter)
            val label = targetDate.format(shortDayFormatter).take(3).uppercase(Locale.US)

            val deliv = delivMap[dStr]
            if (deliv != null) {
                list.add(
                    DayHistoryPoint(
                        date = dStr,
                        dayLabel = label,
                        liters = deliv.liters,
                        isNaga = deliv.status == "skipped" || deliv.status == "naga",
                        hasRecord = true
                    )
                )
            } else {
                list.add(
                    DayHistoryPoint(
                        date = dStr,
                        dayLabel = label,
                        liters = 0.0,
                        isNaga = false,
                        hasRecord = false
                    )
                )
            }
        }
        return list
    }

    fun summarize7DayHistory(history: List<DayHistoryPoint>): WeeklyCustomerSummary {
        var total = 0.0
        var deliveredDays = 0
        var nagaDays = 0
        for (p in history) {
            if (p.isNaga) {
                nagaDays++
            } else if (p.hasRecord && p.liters > 0.0) {
                total += p.liters
                deliveredDays++
            }
        }
        val avg = if (deliveredDays > 0) CalculationEngine.round2(total / deliveredDays) else 0.0
        return WeeklyCustomerSummary(
            totalLiters = CalculationEngine.round2(total),
            avgLiters = avg,
            nagaCount = nagaDays
        )
    }

    /**
     * Detects unusual milk quantity entries compared to the customer's baseline/weekly average.
     */
    fun detectMilkQuantityAnomaly(
        customer: CustomerEntity,
        enteredLiters: Double,
        weeklySummary: WeeklyCustomerSummary?
    ): String? {
        if (enteredLiters <= 0.0) return null
        val baseline = when {
            weeklySummary != null && weeklySummary.avgLiters > 0.0 -> weeklySummary.avgLiters
            customer.defaultLiters > 0.0 -> customer.defaultLiters
            else -> return null
        }
        return when {
            enteredLiters >= baseline * 2.0 -> "⚠️ सामान्य (%.1fL) से दोगुनी+ मात्रा — जांच लें".format(Locale.US, baseline)
            enteredLiters <= baseline * 0.4 && baseline >= 1.0 -> "⚠️ सामान्य (%.1fL) से काफी कम मात्रा".format(Locale.US, baseline)
            else -> null
        }
    }

    /**
     * Suggests smart milk quantity if the customer's recent 5-day modal quantity consistently
     * differs from their defaultLiters.
     */
    fun suggestSmartRoutineLiters(
        customer: CustomerEntity,
        customerDeliveries: List<DeliveryEntity>,
        beforeDateStr: String
    ): Double? {
        val recentDelivered = customerDeliveries
            .asSequence()
            .filter { !it.isVoid && it.status == "delivered" && it.liters > 0.0 && it.date < beforeDateStr }
            .sortedByDescending { it.date }
            .take(5)
            .toList()

        if (recentDelivered.size < 2) return null

        val freq = recentDelivered.groupingBy { it.liters }.eachCount()
        val dominant = freq.maxByOrNull { it.value } ?: return null
        if (dominant.value >= 2 && dominant.key != customer.defaultLiters) {
            return dominant.key
        }
        return null
    }

    /**
     * Generates a polite, respectful WhatsApp reminder message string.
     */
    fun generateSoftReminderText(customerName: String, dueAmount: Double): String {
        return "Shahbuddin Dairy: ${customerName} जी, आपके दूध का कुल ₹%.0f का हिसाब बाकी है। सुविधा अनुसार नकद जमा करवा दें। धन्यवाद! — Shahbuddin Dairy"
            .format(Locale.ENGLISH, dueAmount)
    }
}
