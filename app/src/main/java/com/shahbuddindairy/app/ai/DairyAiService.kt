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
    val isFallbackLocal: Boolean = false
)

/**
 * Hybrid AI Service for Shahbuddin Dairy:
 * 1. Runs 0ms deterministic offline NLP (`DairyAiMunshiEngine`) first.
 * 2. When input is ambiguous/low-confidence and Private Tailscale AI (`Qwen2.5-3B`) is enabled,
 *    enhances parsing asynchronously with automatic offline fallback.
 * 3. All monetary math runs deterministically via `CalculationEngine`.
 */
class DairyAiService(context: Context) {

    private val apiClient = PrivateAiApiClient(context)

    fun parseLocalFast(
        input: String,
        customers: List<CustomerEntity>,
        activeCustomer: CustomerEntity? = null
    ): DairyAiMunshiCommand {
        val local = DairyAiMunshiEngine.parseInput(input, customers)
        if (local.matchedCustomer != null || activeCustomer == null) return local
        // If command didn't specify a customer name (e.g. "2.5 liter 100 online" or "चुकता"),
        // bind it to the currently visible Runner customer when an action or value was detected.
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

    /**
     * Hybrid parse: returns fast offline result immediately via callback, then optionally refines
     * via Private Tailscale AI if enabled and local confidence is low.
     */
    suspend fun parseHybridCommand(
        input: String,
        customers: List<CustomerEntity>,
        activeCustomer: CustomerEntity? = null
    ): AiParseResult = withContext(Dispatchers.IO) {
        val trimmed = input.trim()
        val fastCmd = parseLocalFast(trimmed, customers, activeCustomer)

        // Skip remote call for pure runner navigation commands or clear high-confidence offline matches
        if (fastCmd.voiceAction != RunnerVoiceAction.NONE || !apiClient.isAiEnabled) {
            return@withContext AiParseResult.Fallback(
                command = fastCmd,
                reason = if (apiClient.isAiEnabled) "0ms लोकल स्मार्ट AI" else "ऑफ़लाइन मोड"
            )
        }

        if (fastCmd.matchedCustomer != null && fastCmd.confidence >= 0.90f &&
            (fastCmd.liters != null || fastCmd.cash != null || fastCmd.onlineCash != null || fastCmd.isNaga)
        ) {
            return@withContext AiParseResult.Fallback(
                command = fastCmd,
                reason = "0ms लोकल स्मार्ट AI"
            )
        }

        when (val remote = apiClient.parseDairyInstruction(trimmed, customers)) {
            is AiParseResult.Success -> {
                val mergedCustomer = remote.command.matchedCustomer ?: fastCmd.matchedCustomer ?: activeCustomer
                val mergedCmd = remote.command.copy(
                    matchedCustomer = mergedCustomer,
                    liters = remote.command.liters ?: fastCmd.liters,
                    cash = remote.command.cash ?: fastCmd.cash,
                    onlineCash = remote.command.onlineCash ?: fastCmd.onlineCash
                )
                AiParseResult.Success(
                    command = mergedCmd,
                    serverModel = remote.serverModel,
                    rawServerResponse = remote.rawServerResponse
                )
            }
            is AiParseResult.Fallback -> AiParseResult.Fallback(
                command = fastCmd,
                reason = remote.reason
            )
        }
    }

    suspend fun processInstruction(
        input: String,
        customers: List<CustomerEntity>
    ): DairyAiIntentResult = withContext(Dispatchers.IO) {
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

        val result = parseHybridCommand(trimmed, customers)
        val cmd = when (result) {
            is AiParseResult.Success -> result.command
            is AiParseResult.Fallback -> result.command
        }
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
            isFallbackLocal = result is AiParseResult.Fallback
        )
    }
}
