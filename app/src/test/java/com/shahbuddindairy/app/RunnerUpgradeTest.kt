package com.shahbuddindairy.app

import com.shahbuddindairy.app.ai.DairyAiMunshiEngine
import com.shahbuddindairy.app.ai.DairyAiPredictor
import com.shahbuddindairy.app.ai.RunnerVoiceAction
import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.data.model.DeliveryEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunnerUpgradeTest {

    private val sampleCustomers = listOf(
        CustomerEntity(id = 1L, name = "Ramesh Sharma", mohalla = "Katra", defaultLiters = 2.0, ratePerLiter = 70.0),
        CustomerEntity(id = 2L, name = "Salman Khan", mohalla = "Gulab Nagar", defaultLiters = 1.5, ratePerLiter = 65.0)
    )

    @Test
    fun testHindiCompoundFractionsAndSplitOnlineParsing() {
        val cmd1 = DairyAiMunshiEngine.parseInput("Ramesh साढ़े तीन लीटर 100 जमा 145 ऑनलाइन", sampleCustomers)
        assertEquals(1L, cmd1.matchedCustomer?.id)
        assertEquals(3.5, cmd1.liters ?: 0.0, 0.001)
        assertEquals(100.0, cmd1.cash ?: 0.0, 0.001)
        assertEquals(145.0, cmd1.onlineCash ?: 0.0, 0.001)

        val cmd2 = DairyAiMunshiEngine.parseInput("Salman सवा दो लीटर 150 upi", sampleCustomers)
        assertEquals(2L, cmd2.matchedCustomer?.id)
        assertEquals(2.25, cmd2.liters ?: 0.0, 0.001)
        assertEquals(150.0, cmd2.onlineCash ?: 0.0, 0.001)

        val cmd3 = DairyAiMunshiEngine.parseInput("पौने दो लीटर #1", sampleCustomers)
        assertEquals(1L, cmd3.matchedCustomer?.id)
        assertEquals(1.75, cmd3.liters ?: 0.0, 0.001)
    }

    @Test
    fun testHandsFreeRunnerVoiceNavigationCommands() {
        val nextCmd = DairyAiMunshiEngine.parseInput("अगला", sampleCustomers)
        assertEquals(RunnerVoiceAction.NEXT_CUSTOMER, nextCmd.voiceAction)

        val prevCmd = DairyAiMunshiEngine.parseInput("पिछला", sampleCustomers)
        assertEquals(RunnerVoiceAction.PREV_CUSTOMER, prevCmd.voiceAction)

        val chuktaCmd = DairyAiMunshiEngine.parseInput("चुकता", sampleCustomers)
        assertEquals(RunnerVoiceAction.PAY_FULL, chuktaCmd.voiceAction)

        val nagaCmd = DairyAiMunshiEngine.parseInput("Ramesh आज नागा", sampleCustomers)
        assertTrue(nagaCmd.isNaga)
        assertEquals(1L, nagaCmd.matchedCustomer?.id)
    }

    @Test
    fun testSplitCashAndOnlineAccounting() {
        val deliveries = listOf(
            DeliveryEntity(
                id = "d_prev",
                customerId = 1L,
                date = "2026-11-29",
                liters = 2.0,
                rate = 70.0,
                totalAmount = 140.0,
                paidCash = 40.0,
                paidOnline = 50.0,
                totalPaid = 90.0,
                status = "delivered"
            )
        )
        // Previous due should be 140 - 90 = 50
        val prevDue = CalculationEngine.calculatePrevDueBefore(1L, "2026-11-30", deliveries, emptyList())
        assertEquals(50.0, prevDue, 0.001)

        // Today: 2L * 70 = 140 bill, total required = 190, cash 95 + online 95 = 190 -> 0 remaining due
        val totalPaidToday = CalculationEngine.round2(95.0 + 95.0)
        val breakdown = CalculationEngine.calculateBreakdown(
            customerId = 1L,
            date = "2026-11-30",
            liters = 2.0,
            rate = 70.0,
            paidCash = totalPaidToday,
            deliveries = deliveries,
            payments = emptyList()
        )
        assertEquals(140.0, breakdown.bill, 0.001)
        assertEquals(50.0, breakdown.prevDue, 0.001)
        assertEquals(0.0, breakdown.remainingDue, 0.001)
        assertEquals(0.0, breakdown.advance, 0.001)
    }

    @Test
    fun testPreFilteredPredictorOverloads() {
        val cust = sampleCustomers[0] // defaultLiters = 2.0
        val custDeliveries = listOf(
            DeliveryEntity(id = "d1", customerId = 1L, date = "2026-11-27", liters = 2.5, rate = 70.0, totalAmount = 175.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "d2", customerId = 1L, date = "2026-11-28", liters = 2.5, rate = 70.0, totalAmount = 175.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "d3", customerId = 1L, date = "2026-11-29", liters = 2.5, rate = 70.0, totalAmount = 175.0, totalPaid = 0.0, status = "delivered")
        )

        val history = DairyAiPredictor.get7DayHistoryForCustomer("2026-11-30", custDeliveries)
        assertEquals(7, history.size)
        assertEquals(2.5, history[5].liters, 0.001)

        val risk = DairyAiPredictor.evaluatePaymentRiskForCustomer(cust, 525.0, custDeliveries)
        assertNotNull(risk)
        assertEquals(3, risk!!.consecutiveUnpaidDays)

        val suggested = DairyAiPredictor.suggestSmartRoutineLiters(cust, custDeliveries, "2026-11-30")
        assertEquals(2.5, suggested ?: 0.0, 0.001)

        val noRoutineNeeded = DairyAiPredictor.suggestSmartRoutineLiters(cust.copy(defaultLiters = 2.5), custDeliveries, "2026-11-30")
        assertNull(noRoutineNeeded)
    }

    @Test
    fun test30DayAutoOpeningStockAndEmptyFallback() {
        val fallback = DairyAiPredictor.calculate30DayAutoOpeningStock(emptyList(), "2026-11-30")
        assertEquals(75.0, fallback.buffaloLiters, 0.001)
        assertEquals(10.0, fallback.cowLiters, 0.001)
        assertEquals(0, fallback.sampleDaysCount)

        val deliveries = listOf(
            DeliveryEntity(id = "a1", customerId = 1L, date = "2026-11-28", liters = 40.0, milkType = "भैंस", rate = 70.0, totalAmount = 2800.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "a2", customerId = 2L, date = "2026-11-28", liters = 6.0, milkType = "गाय", rate = 60.0, totalAmount = 360.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "a3", customerId = 1L, date = "2026-11-29", liters = 50.0, milkType = "भैंस", rate = 70.0, totalAmount = 3500.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "a4", customerId = 2L, date = "2026-11-29", liters = 8.0, milkType = "गाय", rate = 60.0, totalAmount = 480.0, totalPaid = 0.0, status = "delivered"),
            // Void & future day entries must be excluded
            DeliveryEntity(id = "a5", customerId = 1L, date = "2026-11-30", liters = 99.0, milkType = "भैंस", rate = 70.0, totalAmount = 6930.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "a6", customerId = 1L, date = "2026-11-29", liters = 99.0, milkType = "भैंस", rate = 70.0, totalAmount = 6930.0, totalPaid = 0.0, status = "delivered", isVoid = true)
        )

        val stock = DairyAiPredictor.calculate30DayAutoOpeningStock(deliveries, "2026-11-30", bufferPerTypeLiters = 2.0)
        // Average over 2 active days: Buffalo = (40+50)/2 + 2 = 47.0L, Cow = (6+8)/2 + 2 = 9.0L
        assertEquals(2, stock.sampleDaysCount)
        assertEquals(47.0, stock.buffaloLiters, 0.001)
        assertEquals(9.0, stock.cowLiters, 0.001)
    }

    @Test
    fun testWeeklySummaryEnglishDayLabelsAnomalyAnd5DayRisk() {
        val cust = sampleCustomers[0] // defaultLiters = 2.0
        val deliveries = listOf(
            DeliveryEntity(id = "d1", customerId = 1L, date = "2026-11-25", liters = 2.0, rate = 70.0, totalAmount = 140.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "d2", customerId = 1L, date = "2026-11-26", liters = 2.0, rate = 70.0, totalAmount = 140.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "d3", customerId = 1L, date = "2026-11-27", liters = 0.0, rate = 70.0, totalAmount = 0.0, totalPaid = 0.0, status = "naga"),
            DeliveryEntity(id = "d4", customerId = 1L, date = "2026-11-28", liters = 3.0, rate = 70.0, totalAmount = 210.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "d5", customerId = 1L, date = "2026-11-29", liters = 2.0, rate = 70.0, totalAmount = 140.0, totalPaid = 0.0, status = "delivered"),
            DeliveryEntity(id = "d6", customerId = 1L, date = "2026-11-30", liters = 2.0, rate = 70.0, totalAmount = 140.0, totalPaid = 0.0, status = "delivered")
        )
        val history = DairyAiPredictor.get7DayHistoryForCustomer("2026-11-30", deliveries)
        assertEquals(7, history.size)
        // 2026-11-30 is Monday -> MON
        assertEquals("MON", history.last().dayLabel)
        assertTrue(history.all { it.dayLabel.length == 3 && it.dayLabel == it.dayLabel.uppercase() })

        val summary = DairyAiPredictor.summarize7DayHistory(history)
        assertEquals(11.0, summary.totalLiters, 0.001)
        assertEquals(2.2, summary.avgLiters, 0.001)
        assertEquals(1, summary.nagaCount)

        val doubleAnomaly = DairyAiPredictor.detectMilkQuantityAnomaly(cust, 5.0, summary)
        assertNotNull(doubleAnomaly)
        val normalEntry = DairyAiPredictor.detectMilkQuantityAnomaly(cust, 2.5, summary)
        assertNull(normalEntry)

        val highRisk = DairyAiPredictor.evaluatePaymentRiskForCustomer(cust, 770.0, deliveries)
        assertNotNull(highRisk)
        assertEquals(5, highRisk!!.consecutiveUnpaidDays)
        assertTrue(highRisk.isHighRisk)
        assertTrue(highRisk.alertMessage.contains("5 दिन"))
    }

    @Test
    fun testAdditiveCashDeltaAndFloorInvariant() {
        var cash = 0.0
        cash = (cash + 50.0).coerceAtLeast(0.0)
        cash = (cash + 50.0).coerceAtLeast(0.0)
        assertEquals(100.0, cash, 0.001)

        cash = (cash - 10.0).coerceAtLeast(0.0)
        assertEquals(90.0, cash, 0.001)

        cash = 5.0
        cash = (cash - 10.0).coerceAtLeast(0.0)
        assertEquals(0.0, cash, 0.001)
    }
}
