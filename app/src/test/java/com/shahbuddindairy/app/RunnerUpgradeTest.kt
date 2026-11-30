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
}
