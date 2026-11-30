package com.shahbuddindairy.app.ai

import android.content.Context
import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Standard Supported AI Intents for Shahbuddin Dairy.
 */
enum class AiIntent {
    ADD_MILK_ENTRY,
    RECORD_PAYMENT,
    GET_DUE_REPORT,
    LIST_UNPAID_CUSTOMERS,
    FIX_CUSTOMER_NAME,
    SET_REMINDER,
    AMBIGUOUS_NEED_CLARIFICATION
}

/**
 * Structured AI Intent Result validated against the local SQLite database.
 */
data class DairyAiIntentResult(
    val intent: AiIntent,
    val matchedCustomer: CustomerEntity? = null,
    val matchedCustomerId: Long? = null,
    val customerNameRaw: String = "",
    val quantityLiters: Double? = null,
    val ratePerLiter: Double? = null,
    val calculatedBill: Double? = null,
    val paymentAmount: Double? = null,
    val onlineAmount: Double? = null,
    val isNaga: Boolean = false,
    val timePeriod: String = "today",
    val requiresUserConfirmation: Boolean = true,
    val hindiReplyPreview: String = "",
    val clarificationQuestion: String? = null,
    val confidence: Float = 0.5f,
    val isFallbackLocal: Boolean = true
)

/**
 * 100% In-House, Zero-Network, Zero-Latency Offline AI Service for Shahbuddin Dairy.
 * Uses DairyAiMunshiEngine for Hindi/Hinglish voice/text parsing and CalculationEngine for deterministic math.
 */
class DairyAiService(@Suppress("UNUSED_PARAMETER") context: Context) {

    fun parseLocalFast(
        input: String,
        customers: List<CustomerEntity>,
        activeCustomer: CustomerEntity? = null
    ): DairyAiMunshiCommand {
        val local = DairyAiMunshiEngine.parseInput(input, customers)
        if (local.matchedCustomer != null || activeCustomer == null) return local
        val hasPayload = local.isNaga || local.liters != null || local.cash != null ||
            local.onlineCash != null || local.voiceAction != RunnerVoiceAction.NONE
        return if (hasPayload && local.customerNameQuery.isBlank()) {
            local.copy(
                matchedCustomer = activeCustomer,
                confidence = local.confidence.coerceAtLeast(0.85f)
            )
        } else {
            local
        }
    }

    suspend fun parseHybridCommand(
        input: String,
        customers: List<CustomerEntity>,
        activeCustomer: CustomerEntity? = null
    ): AiParseResult = withContext(Dispatchers.Default) {
        val fastCmd = parseLocalFast(input.trim(), customers, activeCustomer)
        AiParseResult.Fallback(
            command = fastCmd,
            reason = "100% ऑफ़लाइन स्मार्ट मुंशी"
        )
    }

    suspend fun processInstruction(
        input: String,
        customers: List<CustomerEntity>
    ): DairyAiIntentResult = withContext(Dispatchers.Default) {
        val trimmed = input.trim()
        if (trimmed.isBlank()) {
            return@withContext DairyAiIntentResult(
                intent = AiIntent.AMBIGUOUS_NEED_CLARIFICATION,
                customerNameRaw = "",
                requiresUserConfirmation = false,
                hindiReplyPreview = "कृपया कुछ बोलें या लिखें।",
                clarificationQuestion = "कृपया अपनी बात बताएं।"
            )
        }

        val cmd = parseLocalFast(trimmed, customers)
        val customer = cmd.matchedCustomer
        val rate = customer?.ratePerLiter ?: 60.0
        val bill = if (cmd.isNaga) 0.0 else if (cmd.liters != null) CalculationEngine.round2(cmd.liters * rate) else null

        val intent = when {
            cmd.isQuickPaymentOnly -> AiIntent.RECORD_PAYMENT
            cmd.isNaga -> AiIntent.ADD_MILK_ENTRY
            cmd.liters != null -> AiIntent.ADD_MILK_ENTRY
            else -> AiIntent.AMBIGUOUS_NEED_CLARIFICATION
        }

        DairyAiIntentResult(
            intent = intent,
            matchedCustomer = customer,
            matchedCustomerId = customer?.id,
            customerNameRaw = cmd.customerNameQuery,
            quantityLiters = if (cmd.isNaga) 0.0 else cmd.liters,
            ratePerLiter = rate,
            calculatedBill = bill,
            paymentAmount = cmd.cash,
            onlineAmount = cmd.onlineCash,
            isNaga = cmd.isNaga,
            timePeriod = "today",
            requiresUserConfirmation = true,
            hindiReplyPreview = cmd.explanationHindi,
            clarificationQuestion = if (customer == null && cmd.customerNameQuery.isNotBlank()) "ग्राहक की पुष्टि करें" else null,
            confidence = cmd.confidence,
            isFallbackLocal = true
        )
    }
}
