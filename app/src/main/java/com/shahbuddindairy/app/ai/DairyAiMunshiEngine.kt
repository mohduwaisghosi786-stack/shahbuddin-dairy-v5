package com.shahbuddindairy.app.ai

import com.shahbuddindairy.app.data.model.CustomerEntity
import java.util.Locale
import kotlin.math.max

/**
 * Hands-free Runner navigation and quick action intents parsed from voice/text.
 */
enum class RunnerVoiceAction {
    NONE,
    NEXT_CUSTOMER,
    PREV_CUSTOMER,
    MARK_NAGA,
    MARK_DELIVERED,
    PAY_FULL,
    SKIP_LATER
}

/**
 * Parsed intent representing an offline dairy transaction command spoken or typed in Hindi/Hinglish.
 */
data class DairyAiMunshiCommand(
    val matchedCustomer: CustomerEntity? = null,
    val customerNameQuery: String = "",
    val confidence: Float = 0f,
    val liters: Double? = null,
    val cash: Double? = null,
    val onlineCash: Double? = null,
    val isNaga: Boolean = false,
    val isQuickPaymentOnly: Boolean = false,
    val voiceAction: RunnerVoiceAction = RunnerVoiceAction.NONE,
    val rawText: String = "",
    val explanationHindi: String = ""
)

data class TomorrowDemandPrediction(
    val totalLitersNeeded: Double,
    val buffaloLiters: Double,
    val cowLiters: Double,
    val scheduledCustomerCount: Int,
    val alternateOffCount: Int,
    val suggestedLoadWithBuffer: Double,
    val hindiSummary: String
)

/**
 * 100% Offline, Zero-Cost, Deterministic Dairy AI Munshi NLP Engine.
 * Runs locally on Android device without internet or paid APIs.
 * Supports compound Hindi fractions (सवा दो, साढ़े तीन, पौने चार), split online/cash,
 * and hands-free Runner navigation commands.
 */
object DairyAiMunshiEngine {

    private val baseHindiNumbers = listOf(
        "das" to 10.0, "dass" to 10.0, "दस" to 10.0,
        "nau" to 9.0, "नौ" to 9.0,
        "aath" to 8.0, "ath" to 8.0, "आठ" to 8.0,
        "saat" to 7.0, "sat" to 7.0, "सात" to 7.0,
        "chhah" to 6.0, "chhe" to 6.0, "छह" to 6.0,
        "paanch" to 5.0, "panch" to 5.0, "पांच" to 5.0, "पाँच" to 5.0,
        "chaar" to 4.0, "char" to 4.0, "चार" to 4.0,
        "teen" to 3.0, "tin" to 3.0, "तीन" to 3.0,
        "do" to 2.0, "doh" to 2.0, "दो" to 2.0,
        "ekk" to 1.0, "ek" to 1.0, "एक" to 1.0
    )

    private val compoundHindiQuantities = listOf(
        // Exact standalone fractions
        "dedh" to 1.5, "derh" to 1.5, "deedh" to 1.5, "डेढ़" to 1.5,
        "dhai" to 2.5, "dhaai" to 2.5, "ढाई" to 2.5,
        "pauna" to 0.75, "paune ek" to 0.75, "पौना" to 0.75, "पौने एक" to 0.75,
        "aadha" to 0.5, "adha" to 0.5, "adhaa" to 0.5, "आधा" to 0.5,
        "pao" to 0.25, "paav" to 0.25, "पाव" to 0.25,
        // Compound "साढ़े X" (X + 0.5)
        "sadhe do" to 2.5, "saadhe do" to 2.5, "साढ़े दो" to 2.5,
        "sadhe teen" to 3.5, "saadhe teen" to 3.5, "साढ़े तीन" to 3.5,
        "sadhe char" to 4.5, "saadhe char" to 4.5, "sadhe chaar" to 4.5, "साढ़े चार" to 4.5,
        "sadhe paanch" to 5.5, "saadhe paanch" to 5.5, "sadhe panch" to 5.5, "साढ़े पांच" to 5.5, "साढ़े पाँच" to 5.5,
        "sadhe chhe" to 6.5, "saadhe chhe" to 6.5, "साढ़े छह" to 6.5,
        "sadhe saat" to 7.5, "saadhe saat" to 7.5, "साढ़े सात" to 7.5,
        "sadhe aath" to 8.5, "saadhe aath" to 8.5, "साढ़े आठ" to 8.5,
        // Compound "सवा X" (X + 0.25)
        "sawa do" to 2.25, "sawaa do" to 2.25, "सवा दो" to 2.25,
        "sawa teen" to 3.25, "sawaa teen" to 3.25, "सवा तीन" to 3.25,
        "sawa char" to 4.25, "sawa chaar" to 4.25, "सवा चार" to 4.25,
        "sawa paanch" to 5.25, "sawa panch" to 5.25, "सवा पांच" to 5.25,
        "sawa ek" to 1.25, "सवा एक" to 1.25, "sawa" to 1.25, "sawaa" to 1.25, "सवा" to 1.25,
        // Compound "पौने X" (X - 0.25)
        "paune do" to 1.75, "पौने दो" to 1.75,
        "paune teen" to 2.75, "पौने तीन" to 2.75,
        "paune char" to 3.75, "paune chaar" to 3.75, "पौने चार" to 3.75,
        "paune paanch" to 4.75, "paune panch" to 4.75, "पौने पांच" to 4.75,
        "paune" to 0.75, "पौने" to 0.75
    ).sortedByDescending { it.first.length }

    fun parseInput(
        input: String,
        customers: List<CustomerEntity>
    ): DairyAiMunshiCommand {
        val clean = input.trim()
        if (clean.isBlank()) {
            return DairyAiMunshiCommand(rawText = input, explanationHindi = "कृपया कुछ बोलें या लिखें।")
        }

        val lower = clean.lowercase(Locale.ROOT)
            .replace("₹", " ")
            .replace("rs.", " ")
            .replace("rs", " ")
            .replace("rupaye", " rupaye ")
            .replace("rupayee", " rupaye ")
            .replace("rupay", " rupaye ")
            .replace("रुपये", " rupaye ")
            .replace("रूपये", " rupaye ")
            .replace("लीटर", " liter ")
            .replace("लिटर", " liter ")
            .replace("किलो", " liter ")
            .replace("kilo", " liter ")
            .replace("litre", " liter ")
            .replace("litres", " liter ")
            .replace("liters", " liter ")
            .replace("ltr", " liter ")

        // 0. Detect Hands-Free Runner Navigation / Quick Actions
        val voiceAction = detectRunnerVoiceAction(lower)

        val isNaga = voiceAction == RunnerVoiceAction.MARK_NAGA ||
            lower.contains("naga") || lower.contains("नागा") ||
            lower.contains("chhutti") || lower.contains("छुट्टी") ||
            lower.contains("nahi diya") || lower.contains("नहीं दिया") ||
            lower.contains("band") || lower.contains("बंद")

        // 1. Detect Liters
        var detectedLiters: Double? = null
        if (!isNaga) {
            // Check ml quantities first (e.g., "250 ml", "500ml", "750 ml")
            val mlMatch = Regex("""(\d{3})\s*(?:ml|एमएल)""").find(lower)
            if (mlMatch != null) {
                val mlVal = mlMatch.groupValues[1].toDoubleOrNull()
                if (mlVal != null && mlVal in 50.0..950.0) {
                    detectedLiters = mlVal / 1000.0
                }
            }

            // Check explicit numeric liters e.g. "2.5 liter", "2 liter" or small standalone numbers
            if (detectedLiters == null) {
                val literRegex = Regex("""(\d+(?:\.\d+)?)\s*(?:liter|l\b)?""")
                val matches = literRegex.findAll(lower).toList()

                for (m in matches) {
                    val strVal = m.groupValues[1]
                    val v = strVal.toDoubleOrNull() ?: continue
                    val hasLiterUnit = m.value.contains("liter") || m.value.trimEnd().endsWith("l")
                    val subBefore = lower.substring(0, m.range.first).trimEnd()
                    val subAfter = lower.substring(m.range.last + 1).trimStart()
                    val looksLikeMoney = subBefore.endsWith("rupaye") || subBefore.endsWith("rs") ||
                        subBefore.endsWith("#") || subBefore.endsWith("number") ||
                        subAfter.startsWith("rupaye") || subAfter.startsWith("jama") ||
                        subAfter.startsWith("online") || subAfter.startsWith("upi")
                    if (!looksLikeMoney && (hasLiterUnit || v <= 20.0)) {
                        detectedLiters = v
                        break
                    }
                }
            }

            // Check compound Hindi phrases (longest match first, e.g. "साढ़े तीन" before "तीन")
            if (detectedLiters == null) {
                for ((phrase, frac) in compoundHindiQuantities) {
                    if (lower.contains(phrase)) {
                        detectedLiters = frac
                        break
                    }
                }
            }

            // Fallback to basic Hindi number words ("एक", "दो", "तीन"...) if followed by liter or standalone
            if (detectedLiters == null) {
                for ((word, num) in baseHindiNumbers) {
                    if (Regex("""(?<!\p{L})${Regex.escape(word)}(?!\p{L})""").containsMatchIn(lower)) {
                        detectedLiters = num
                        break
                    }
                }
            }
        }

        // 2. Detect Online/UPI Payment vs Cash Payment
        var detectedOnline: Double? = null
        val onlineRegex = Regex("""(?:online|upi|gpay|phonepe|paytm|ऑनलाइन|यूपीआई)\s*(?:rupaye)?\s*(\d+)|(\d+)\s*(?:rupaye)?\s*(?:online|upi|gpay|phonepe|paytm|ऑनलाइन|यूपीआई)""")
        val onlineMatch = onlineRegex.find(lower)
        if (onlineMatch != null) {
            val numStr = onlineMatch.groupValues[1].ifEmpty { onlineMatch.groupValues[2] }
            detectedOnline = numStr.toDoubleOrNull()
        }

        var detectedCash: Double? = null
        val cashRegex = Regex("""(?:rupaye|rupay|rs|jama|diye|diya|de\s*diye|nakad|cash|जमा|नकद|दिए)\s*(\d+)|(\d+)\s*(?:rupaye|rupay|rs|jama|diye|diya|nakad|cash|जमा|नकद|दिए)""")
        val cashMatch = cashRegex.find(lower)
        if (cashMatch != null) {
            val numStr = cashMatch.groupValues[1].ifEmpty { cashMatch.groupValues[2] }
            val candidate = numStr.toDoubleOrNull()
            if (candidate != null && candidate != detectedOnline) {
                detectedCash = candidate
            }
        } else if (detectedOnline == null) {
            // Fallback: look for large numbers typically > 20 as cash amount
            val allNumbers = Regex("""\b\d+\b""").findAll(lower).mapNotNull { it.value.toDoubleOrNull() }.toList()
            for (n in allNumbers) {
                if (n > 20.0 && n != detectedLiters) {
                    detectedCash = n
                    break
                }
            }
        }

        val isPaymentOnly = detectedLiters == null && (detectedCash != null || detectedOnline != null) && !isNaga && voiceAction == RunnerVoiceAction.NONE

        // 3. Match Customer Name with Fuzzy Matching (including #id)
        val (matchedCust, score, queryName) = matchCustomer(clean, customers)

        // 4. Construct Explanation
        val explanation = buildString {
            if (voiceAction != RunnerVoiceAction.NONE && matchedCust == null && detectedLiters == null && detectedCash == null && detectedOnline == null) {
                append(
                    when (voiceAction) {
                        RunnerVoiceAction.NEXT_CUSTOMER -> "➡️ अगला ग्राहक खोलें"
                        RunnerVoiceAction.PREV_CUSTOMER -> "⬅️ पिछला ग्राहक खोलें"
                        RunnerVoiceAction.PAY_FULL -> "⚡ पूरा हिसाब नकद भरें (चुकता)"
                        RunnerVoiceAction.SKIP_LATER -> "⏰ बाद के लिए छोड़ें"
                        RunnerVoiceAction.MARK_DELIVERED -> "✅ वर्तमान ग्राहक को डिलीवर सेव करें"
                        RunnerVoiceAction.MARK_NAGA -> "❌ वर्तमान ग्राहक को नागा दर्ज करें"
                        RunnerVoiceAction.NONE -> ""
                    }
                )
            } else {
                if (matchedCust != null) {
                    append("ग्राहक: ${matchedCust.name}")
                    if (matchedCust.mohalla.isNotBlank()) append(" (${matchedCust.mohalla})")
                    append("\n")
                } else if (queryName.isNotBlank()) {
                    append("ग्राहक: '$queryName' नहीं मिला\n")
                }

                if (isNaga) {
                    append("स्थिति: आज नागा (0L)\n")
                } else if (detectedLiters != null) {
                    append("दूध: $detectedLiters L\n")
                }

                if (detectedCash != null) {
                    append("नकद जमा: ₹%,d\n".format(Locale.ENGLISH, detectedCash.toLong()))
                }
                if (detectedOnline != null) {
                    append("ऑनलाइन/UPI: ₹%,d\n".format(Locale.ENGLISH, detectedOnline.toLong()))
                }
            }
        }.trim()

        val finalConfidence = when {
            matchedCust != null -> score
            voiceAction != RunnerVoiceAction.NONE -> 0.90f
            detectedLiters != null || detectedCash != null || detectedOnline != null -> 0.65f
            else -> 0.25f
        }

        return DairyAiMunshiCommand(
            matchedCustomer = matchedCust,
            customerNameQuery = queryName,
            confidence = finalConfidence,
            liters = detectedLiters,
            cash = detectedCash,
            onlineCash = detectedOnline,
            isNaga = isNaga,
            isQuickPaymentOnly = isPaymentOnly,
            voiceAction = voiceAction,
            rawText = clean,
            explanationHindi = explanation
        )
    }

    private fun detectRunnerVoiceAction(lower: String): RunnerVoiceAction {
        return when {
            lower.contains("agla") || lower.contains("अगला") || lower.contains("next") || lower.contains("नेक्स्ट") ->
                RunnerVoiceAction.NEXT_CUSTOMER
            lower.contains("pichhla") || lower.contains("पिछला") || lower.contains("prev") || lower.contains("previous") ->
                RunnerVoiceAction.PREV_CUSTOMER
            lower.contains("chukta") || lower.contains("चुकता") || lower.contains("poora jama") || lower.contains("पूरा जमा") ->
                RunnerVoiceAction.PAY_FULL
            lower.contains("baad mein") || lower.contains("बाद में") || lower.contains("skip") ->
                RunnerVoiceAction.SKIP_LATER
            lower.contains("deliver") || lower.contains("डिलीवर") || lower.contains("save karo") || lower.contains("सेव करो") ->
                RunnerVoiceAction.MARK_DELIVERED
            lower == "naga" || lower == "नागा" || lower.contains("नागा करो") || lower.contains("naga karo") ->
                RunnerVoiceAction.MARK_NAGA
            else -> RunnerVoiceAction.NONE
        }
    }

    private fun matchCustomer(
        input: String,
        customers: List<CustomerEntity>
    ): Triple<CustomerEntity?, Float, String> {
        if (customers.isEmpty()) return Triple(null, 0f, "")

        // Explicit #id match (e.g. "#12" or "number 12")
        val idMatch = Regex("""(?:#|number\s+|नंबर\s+)(\d+)""").find(input.lowercase(Locale.ROOT))
        if (idMatch != null) {
            val idVal = idMatch.groupValues[1].toLongOrNull()
            if (idVal != null) {
                customers.firstOrNull { it.id == idVal }?.let {
                    return Triple(it, 0.98f, "#$idVal")
                }
            }
        }

        val clean = input.lowercase(Locale.ROOT)
            .replace(Regex("""\b(ko|ka|ki|ne|se|liter|l|ltr|ml|rupaye|rs|cash|online|upi|jama|naga|diye|diya|aaj|aadha|dedh|dhai|ek|do|teen|char|paanch|sawa|sadhe|paune)\b"""), " ")
            .replace(Regex("""[^a-zA-Z0-9\u0900-\u097F\s]"""), " ")
            .trim()

        val tokens = clean.split(Regex("""\s+""")).filter { it.length >= 2 }

        var bestMatch: CustomerEntity? = null
        var highestScore = 0f
        var bestToken = ""

        for (cust in customers) {
            val cName = cust.name.lowercase(Locale.ROOT)

            // Direct full name substring
            if (cName.isNotBlank() && clean.contains(cName)) {
                val score = 0.95f
                if (score > highestScore) {
                    highestScore = score
                    bestMatch = cust
                    bestToken = cust.name
                }
            }

            // Token matching
            for (token in tokens) {
                if (cName.contains(token) || token.contains(cName)) {
                    val score = 0.85f
                    if (score > highestScore) {
                        highestScore = score
                        bestMatch = cust
                        bestToken = token
                    }
                }

                // Check phonetic / similarity distance
                val sim = similarity(token, cName)
                if (sim > 0.65f && sim > highestScore) {
                    highestScore = sim
                    bestMatch = cust
                    bestToken = token
                }
            }
        }

        return Triple(bestMatch, highestScore, bestToken)
    }

    private fun similarity(s1: String, s2: String): Float {
        if (s1 == s2) return 1.0f
        val maxLen = max(s1.length, s2.length)
        if (maxLen == 0) return 1.0f
        val dist = levenshtein(s1, s2)
        return 1.0f - (dist.toFloat() / maxLen.toFloat())
    }

    private fun levenshtein(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j

        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[s1.length][s2.length]
    }

    /**
     * V9.2: Offline AI Demand Predictor for next morning.
     */
    fun predictTomorrowDemand(
        customers: List<CustomerEntity>,
        todayDateStr: String
    ): TomorrowDemandPrediction {
        val tomorrowDateStr = com.shahbuddindairy.app.domain.CalculationEngine.nextDayStr(todayDateStr)

        var buffaloLiters = 0.0
        var cowLiters = 0.0
        var scheduledCount = 0
        var alternateCount = 0

        for (c in customers) {
            if (c.isArchived != 0 || c.isActive != 1) continue
            val isOff = com.shahbuddindairy.app.domain.CalculationEngine.isOffDay(c, tomorrowDateStr)
            if (isOff) {
                alternateCount++
            } else {
                scheduledCount++
                val qty = if (c.defaultLiters > 0) c.defaultLiters else 1.0
                if (c.milkType == "गाय") {
                    cowLiters += qty
                } else {
                    buffaloLiters += qty
                }
            }
        }

        val total = buffaloLiters + cowLiters
        val buffer = (total * 0.05).coerceAtLeast(1.5)
        val loadSuggested = (total + buffer)

        val summary = "कल सुबह का AI अनुमान: कुल %.1fL दूध लोड करें (भैंस: %.1fL, गाय: %.1fL)। %d ग्राहक शेड्यूल, %d अल्टरनेट अवकाश।".format(
            loadSuggested, buffaloLiters, cowLiters, scheduledCount, alternateCount
        )

        return TomorrowDemandPrediction(
            totalLitersNeeded = com.shahbuddindairy.app.domain.CalculationEngine.round2(total),
            buffaloLiters = com.shahbuddindairy.app.domain.CalculationEngine.round2(buffaloLiters),
            cowLiters = com.shahbuddindairy.app.domain.CalculationEngine.round2(cowLiters),
            scheduledCustomerCount = scheduledCount,
            alternateOffCount = alternateCount,
            suggestedLoadWithBuffer = com.shahbuddindairy.app.domain.CalculationEngine.round2(loadSuggested),
            hindiSummary = summary
        )
    }
}
