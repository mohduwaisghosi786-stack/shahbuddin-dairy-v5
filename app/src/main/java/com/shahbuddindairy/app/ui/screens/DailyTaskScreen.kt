package com.shahbuddindairy.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.shahbuddindairy.app.ai.DairyAiMunshiCommand
import com.shahbuddindairy.app.ai.DairyAiService
import com.shahbuddindairy.app.ai.RunnerVoiceAction
import com.shahbuddindairy.app.ai.VoiceFeedbackManager
import com.shahbuddindairy.app.audio.SoundEffectManager
import com.shahbuddindairy.app.audio.SoundEvent
import com.shahbuddindairy.app.data.model.CustomerEntity
import com.shahbuddindairy.app.domain.CalculationEngine
import com.shahbuddindairy.app.gesture.GestureSettingsManager
import com.shahbuddindairy.app.notification.DailyTaskNotificationManager
import com.shahbuddindairy.app.ui.components.EmptyState
import com.shahbuddindairy.app.ui.screens.runner.AdjustAdvanceDialog
import com.shahbuddindairy.app.ui.screens.runner.AiCustomerCleanDialog
import com.shahbuddindairy.app.ui.screens.runner.AiDeliveryNoteDialog
import com.shahbuddindairy.app.ui.screens.runner.CashCustomerDialog
import com.shahbuddindairy.app.ui.screens.runner.CustomerNotesDialog
import com.shahbuddindairy.app.ui.screens.runner.DailyClosingSummaryDialog
import com.shahbuddindairy.app.ui.screens.runner.DailyTaskRunnerCard
import com.shahbuddindairy.app.ui.screens.runner.EditCustomerMasterDialog
import com.shahbuddindairy.app.ui.screens.runner.FaceToFaceReminderDialog
import com.shahbuddindairy.app.ui.screens.runner.NagaReasonDialog
import com.shahbuddindairy.app.ui.screens.runner.OverrideBillDialog
import com.shahbuddindairy.app.ui.screens.runner.PbsManagerDialog
import com.shahbuddindairy.app.ui.screens.runner.QuickDuePaymentDialog
import com.shahbuddindairy.app.ui.screens.runner.ReconcileDueDialog
import com.shahbuddindairy.app.ui.screens.runner.Runner3DWheelScrubber
import com.shahbuddindairy.app.ui.screens.runner.RunnerFilterAndVoiceBar
import com.shahbuddindairy.app.ui.screens.runner.RunnerGuidelineDialog
import com.shahbuddindairy.app.ui.screens.runner.RunnerInventoryAndForecastStrip
import com.shahbuddindairy.app.ui.screens.runner.RunnerMonthCalendarDialog
import com.shahbuddindairy.app.ui.screens.runner.RunnerMoreMenuDialog
import com.shahbuddindairy.app.ui.screens.runner.RunnerReceiptShareDialog
import com.shahbuddindairy.app.ui.screens.runner.RunnerScrubberHudCard
import com.shahbuddindairy.app.ui.screens.runner.RunnerTopHeader
import com.shahbuddindairy.app.ui.screens.runner.SmartMilkInventoryDialog
import com.shahbuddindairy.app.whatsapp.WhatsAppReportManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DailyTaskScreen(
    viewModel: DailyTaskViewModel,
    onNavigateToCustomerKhata: (Long) -> Unit,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val autoNextEnabled by viewModel.autoNextEnabled.collectAsState()
    val savedRunnerCustomerId by viewModel.activeRunnerCustomerId.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val coroutineScope = rememberCoroutineScope()

    // Immersive Fullscreen Mode: hide system status bar in Runner Mode, restore on exit
    val activity = context as? Activity
    DisposableEffect(Unit) {
        val window = activity?.window
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.statusBars())
        }
        onDispose {
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.show(WindowInsetsCompat.Type.statusBars())
            }
        }
    }

    var activeCustomerId by remember { mutableStateOf<Long?>(null) }
    var showSearchBar by remember { mutableStateOf(false) }
    var showCashCustomerDialog by remember { mutableStateOf(false) }
    var showDateCalendarDialog by remember { mutableStateOf(false) }
    var customerForNotes by remember { mutableStateOf<Pair<Long, String>?>(null) }
    var showInventoryDialog by remember { mutableStateOf(false) }
    var showDailyClosingDialog by remember { mutableStateOf(false) }

    LaunchedEffect(savedRunnerCustomerId) {
        if (savedRunnerCustomerId != null && activeCustomerId == null) {
            activeCustomerId = savedRunnerCustomerId
        }
    }

    var runnerMoreCustomerItem by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var quickDuePaymentCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var runnerReceiptCustomerItem by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var editingDueCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var editingAdvanceCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var editingMasterCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var overridingBillCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var pbsManagerCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var showAiMunshiDialog by remember { mutableStateOf(false) }
    var customRateDialogCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var deliveredAnimCustomer by remember { mutableStateOf<String?>(null) }
    var aiDeliveryNoteCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var aiCustomerCleanCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var faceToFaceReminderCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }

    var showGuidelineDialog by remember { mutableStateOf(false) }
    var showNagaReasonCustomer by remember { mutableStateOf<DailyCustomerCardItem?>(null) }
    var scrubbingCustomerItem by remember { mutableStateOf<DailyCustomerCardItem?>(null) }

    var voiceFeedbackBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(deliveredAnimCustomer) {
        if (deliveredAnimCustomer != null) {
            delay(900)
            deliveredAnimCustomer = null
        }
    }

    LaunchedEffect(voiceFeedbackBanner) {
        if (voiceFeedbackBanner != null) {
            delay(4000)
            voiceFeedbackBanner = null
        }
    }

    LaunchedEffect(uiState.selectedDate, uiState.completedCount) {
        DailyTaskNotificationManager.updateNotification(context)
    }

    // Live clock formatted only every 15s (thread-safe per tick)
    var currentTimeStr by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
        while (true) {
            currentTimeStr = timeFmt.format(Date())
            delay(15000)
        }
    }

    val voiceManager = remember { VoiceFeedbackManager.getInstance(context) }
    val hybridAiService = remember { DairyAiService(context) }

    val cards = uiState.customerCards
    val currentItem = remember(cards, activeCustomerId) {
        cards.find { it.customer.id == activeCustomerId } ?: cards.firstOrNull()
    }
    val currentIndex = remember(cards, currentItem) {
        if (currentItem != null) cards.indexOf(currentItem).coerceAtLeast(0) else 0
    }
    LaunchedEffect(currentItem?.customer?.id) {
        if (currentItem != null && activeCustomerId != currentItem.customer.id) {
            activeCustomerId = currentItem.customer.id
        }
    }

    fun advanceAfterAction(fromCustomerId: Long, skipCompleted: Boolean = true) {
        if (!autoNextEnabled && skipCompleted) return
        val nextId = viewModel.findSmartNextCustomerId(fromCustomerId, cards, skipCompleted = skipCompleted)
        if (nextId != null) {
            activeCustomerId = nextId
            viewModel.setActiveRunnerCustomerId(nextId)
        }
    }

    fun applyVoiceCommand(cmd: DairyAiMunshiCommand) {
        when (cmd.voiceAction) {
            RunnerVoiceAction.NEXT_CUSTOMER -> {
                val target = currentItem?.customer?.id?.let { viewModel.findSmartNextCustomerId(it, cards, skipCompleted = false) }
                if (target != null) {
                    activeCustomerId = target
                    viewModel.setActiveRunnerCustomerId(target)
                    voiceFeedbackBanner = "➡️ अगला ग्राहक खोला गया"
                }
                return
            }
            RunnerVoiceAction.PREV_CUSTOMER -> {
                val target = currentItem?.customer?.id?.let { viewModel.findPrevCustomerId(it, cards) }
                if (target != null) {
                    activeCustomerId = target
                    viewModel.setActiveRunnerCustomerId(target)
                    voiceFeedbackBanner = "⬅️ पिछला ग्राहक खोला गया"
                }
                return
            }
            RunnerVoiceAction.SKIP_LATER -> {
                val cur = currentItem ?: return
                viewModel.skipCustomerForLater(cur.customer.id)
                voiceManager.speakSkip(cur.customer.name)
                advanceAfterAction(cur.customer.id, skipCompleted = false)
                voiceFeedbackBanner = "⏰ ${cur.customer.name} को बाद के लिए छोड़ा"
                return
            }
            RunnerVoiceAction.PAY_FULL -> {
                val cur = currentItem ?: return
                val bill = CalculationEngine.round2((cur.currentMilkInput.toDoubleOrNull() ?: cur.customer.defaultLiters) * cur.applicableRate)
                val pbs = if (cur.prevDue > 0) cur.prevDue else 0.0
                val adv = if (cur.prevDue < 0) -cur.prevDue else 0.0
                val payable = (bill + pbs - adv).coerceAtLeast(0.0)
                viewModel.onOnlineCashChanged(cur.customer.id, "")
                viewModel.onCashChanged(cur.customer.id, "%.0f".format(Locale.US, payable))
                voiceFeedbackBanner = "⚡ चुकता ₹%.0f नकद में भरा गया".format(payable)
                return
            }
            RunnerVoiceAction.MARK_DELIVERED -> {
                val cur = cmd.matchedCustomer?.let { c -> cards.find { it.customer.id == c.id } } ?: currentItem ?: return
                val liters = cmd.liters ?: cur.currentMilkInput.toDoubleOrNull() ?: cur.customer.defaultLiters
                val billAmt = CalculationEngine.round2(liters * cur.applicableRate)
                deliveredAnimCustomer = cur.customer.name
                voiceManager.speakDelivery(cur.customer.name, liters, billAmt)
                viewModel.executeAiMunshiCommand(cmd.copy(matchedCustomer = cur.customer, liters = liters)) {
                    advanceAfterAction(cur.customer.id, skipCompleted = true)
                }
                voiceFeedbackBanner = "✅ ${cur.customer.name}: ${liters}L डिलीवर सेव"
                return
            }
            RunnerVoiceAction.MARK_NAGA -> {
                val cur = cmd.matchedCustomer?.let { c -> cards.find { it.customer.id == c.id } } ?: currentItem ?: return
                voiceManager.speakNaga(cur.customer.name)
                viewModel.markNaga(cur, reason = "वॉयस कमांड नागा") {
                    advanceAfterAction(cur.customer.id, skipCompleted = true)
                }
                voiceFeedbackBanner = "❌ ${cur.customer.name}: नागा दर्ज"
                return
            }
            RunnerVoiceAction.NONE -> Unit
        }

        val targetCust = cmd.matchedCustomer ?: currentItem?.customer
        if (targetCust == null) {
            voiceFeedbackBanner = "कमांड समझ नहीं आया: \"${cmd.rawText}\""
            return
        }

        // If user targeted active customer without explicit save word, update fields or execute if full command
        if (cmd.matchedCustomer == null && currentItem != null && !cmd.isNaga && !cmd.isQuickPaymentOnly) {
            cmd.liters?.let { viewModel.onQuantityChanged(targetCust.id, "%.2f".format(Locale.US, it)) }
            cmd.cash?.let { viewModel.onCashChanged(targetCust.id, "%.0f".format(Locale.US, it)) }
            voiceFeedbackBanner = "✨ ${targetCust.name}: ${cmd.explanationHindi.replace('\n', ' ')}"
        } else {
            viewModel.executeAiMunshiCommand(cmd.copy(matchedCustomer = targetCust), onSuccess = {
                activeCustomerId = targetCust.id
                viewModel.setActiveRunnerCustomerId(targetCust.id)
                voiceFeedbackBanner = "✅ ${cmd.explanationHindi.replace('\n', ' ')}"
            }, onError = { err ->
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
            })
        }
    }

    val inlineVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val fastCmd = hybridAiService.parseLocalFast(spoken, uiState.allActiveCustomers, currentItem?.customer)
                applyVoiceCommand(fastCmd)
            }
        }
    }

    fun startInlineVoiceRunner() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            showAiMunshiDialog = true
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "बोलें: '2.5 लीटर', '100 नकद', 'चुकता', 'अगला', या 'रमेश 2 लीटर'")
        }
        try {
            inlineVoiceLauncher.launch(intent)
        } catch (_: Exception) {
            showAiMunshiDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE2E8F0))
    ) {
        RunnerTopHeader(
            selectedDate = uiState.selectedDate,
            currentTimeStr = currentTimeStr,
            onNavigateBack = onNavigateBack,
            onPrevDay = { viewModel.onPreviousDay() },
            onNextDay = { viewModel.onNextDay() },
            onOpenDateCalendar = { showDateCalendarDialog = true },
            onJumpToToday = { viewModel.onDateSelected(CalculationEngine.todayStr()) },
            onOpenAiMunshi = { showAiMunshiDialog = true },
            onOpenCashCustomer = { showCashCustomerDialog = true },
            onOpenGuideline = { showGuidelineDialog = true }
        )

        RunnerInventoryAndForecastStrip(
            uiState = uiState,
            onOpenInventory = { showInventoryDialog = true },
            onOpenClosingSummary = { showDailyClosingDialog = true }
        )

        RunnerFilterAndVoiceBar(
            uiState = uiState,
            currentIndex = currentIndex,
            cardsSize = cards.size,
            canPrev = currentIndex > 0,
            canNext = currentIndex < cards.size - 1,
            autoNextEnabled = autoNextEnabled,
            showSearchBar = showSearchBar,
            voiceFeedbackBanner = voiceFeedbackBanner,
            onPrevClick = {
                if (currentIndex > 0) {
                    val prevId = cards[currentIndex - 1].customer.id
                    activeCustomerId = prevId
                    viewModel.setActiveRunnerCustomerId(prevId)
                }
            },
            onNextClick = {
                if (currentIndex < cards.size - 1) {
                    val nextId = cards[currentIndex + 1].customer.id
                    activeCustomerId = nextId
                    viewModel.setActiveRunnerCustomerId(nextId)
                }
            },
            onToggleAutoNext = { viewModel.setAutoNextEnabled(!autoNextEnabled) },
            onToggleSearch = { showSearchBar = !showSearchBar },
            onSearchChanged = { viewModel.onSearchQueryChanged(it) },
            onFilterSelected = { viewModel.onFilterSelected(it) },
            onRouteSelected = { viewModel.selectRouteFilter(it) },
            onInlineMicClick = { startInlineVoiceRunner() },
            onOpenAiMunshiDialog = { showAiMunshiDialog = true }
        )

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colorScheme.primary)
            }
        } else if (cards.isEmpty()) {
            EmptyState(
                title = "कोई ग्राहक नहीं मिला",
                message = "फ़िल्टर या खोज बदलें — आज के लिए कोई मेल खाता ग्राहक नहीं है।"
            )
        } else if (currentItem != null) {
            val pagerState = rememberPagerState(
                initialPage = currentIndex.coerceIn(0, (cards.size - 1).coerceAtLeast(0)),
                pageCount = { cards.size }
            )

            // Sync pager -> activeCustomerId when user swipes
            LaunchedEffect(pagerState.settledPage, cards) {
                val settledIdx = pagerState.settledPage
                if (settledIdx in cards.indices) {
                    val settledId = cards[settledIdx].customer.id
                    if (activeCustomerId != settledId) {
                        activeCustomerId = settledId
                        viewModel.setActiveRunnerCustomerId(settledId)
                    }
                }
            }

            // Sync activeCustomerId -> pager when changed via Next/Prev/Scrubber/AutoNext
            LaunchedEffect(currentIndex, cards.size) {
                if (cards.isNotEmpty() && currentIndex in cards.indices && pagerState.currentPage != currentIndex) {
                    val distance = kotlin.math.abs(pagerState.currentPage - currentIndex)
                    if (distance <= 2) {
                        pagerState.animateScrollToPage(currentIndex)
                    } else {
                        pagerState.scrollToPage(currentIndex)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    HorizontalPager(
                        state = pagerState,
                        beyondBoundsPageCount = 1,
                        key = { idx -> cards.getOrNull(idx)?.customer?.id ?: idx },
                        modifier = Modifier.fillMaxSize()
                    ) { pageIndex ->
                        val pageItem = cards.getOrNull(pageIndex) ?: return@HorizontalPager
                        DailyTaskRunnerCard(
                            item = pageItem,
                            selectedDate = uiState.selectedDate,
                            currentIndex = pageIndex,
                            totalCount = cards.size,
                                onPrev = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (pageIndex > 0) {
                                        val prevId = cards[pageIndex - 1].customer.id
                                        activeCustomerId = prevId
                                        viewModel.setActiveRunnerCustomerId(prevId)
                                    }
                                },
                                onNext = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val nextId = viewModel.findSmartNextCustomerId(pageItem.customer.id, cards, skipCompleted = false)
                                    if (nextId != null) {
                                        activeCustomerId = nextId
                                        viewModel.setActiveRunnerCustomerId(nextId)
                                    }
                                },
                                onTrackerDateSelected = { targetDate ->
                                    viewModel.onDateSelected(targetDate)
                                },
                                onQuantityChanged = { q -> viewModel.onQuantityChanged(pageItem.customer.id, q) },
                                onCashChanged = { c -> viewModel.onCashChanged(pageItem.customer.id, c) },
                                onAddCashDelta = { curCash, delta -> viewModel.addCashDelta(pageItem.customer.id, curCash, delta) },
                                onUseSuggestedMilk = { suggestedLiters ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.useSuggestedMilk(pageItem.customer.id, suggestedLiters)
                                },
                                onSaveClicked = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    deliveredAnimCustomer = pageItem.customer.name
                                    val milkLiters = pageItem.currentMilkInput.toDoubleOrNull() ?: pageItem.customer.defaultLiters
                                    val billAmt = CalculationEngine.round2(milkLiters * pageItem.applicableRate)
                                    voiceManager.speakDelivery(pageItem.customer.name, milkLiters, billAmt)
                                    viewModel.confirmAndSaveTransaction(pageItem) {
                                        advanceAfterAction(pageItem.customer.id, skipCompleted = true)
                                    }
                                },
                                onRateSelected = { r ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.updateCustomerRate(pageItem.customer.id, r)
                                },
                                onCustomRateClicked = { customRateDialogCustomer = pageItem },
                                onNagaClicked = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (pageItem.isNaga) {
                                        viewModel.undoLastDeliveryAction(pageItem.customer.id)
                                    } else {
                                        showNagaReasonCustomer = pageItem
                                    }
                                },
                                onSkipClicked = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    voiceManager.speakSkip(pageItem.customer.name)
                                    viewModel.skipCustomerForLater(pageItem.customer.id)
                                    advanceAfterAction(pageItem.customer.id, skipCompleted = false)
                                },
                                onWhatsAppReceiptClicked = {
                                    val lit = pageItem.currentMilkInput.toDoubleOrNull() ?: pageItem.customer.defaultLiters
                                    val rate = pageItem.applicableRate
                                    val bill = CalculationEngine.round2(lit * rate)
                                    val cash = pageItem.currentCashInput.toDoubleOrNull() ?: 0.0
                                    val pbs = if (pageItem.prevDue > 0) pageItem.prevDue else 0.0
                                    val adv = if (pageItem.prevDue < 0) -pageItem.prevDue else 0.0
                                    val netDue = CalculationEngine.round2((bill + pbs) - (cash + adv))
                                    WhatsAppReportManager.sendDeliveryReceipt(
                                        context = context,
                                        customerPhone = pageItem.customer.phone,
                                        customerName = pageItem.customer.name,
                                        dateStr = CalculationEngine.formatDateDisplay(uiState.selectedDate),
                                        liters = lit,
                                        milkType = pageItem.customer.milkType,
                                        rate = rate,
                                        todayBill = bill,
                                        cashPaid = cash,
                                        totalRemainingDue = netDue,
                                        onlinePaid = 0.0
                                    )
                                },
                                onAlternateClicked = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.markAlternate(pageItem) {
                                        advanceAfterAction(pageItem.customer.id, skipCompleted = true)
                                    }
                                },
                                onUndoClicked = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.undoLastDeliveryAction(pageItem.customer.id)
                                },
                                onKhataClicked = { onNavigateToCustomerKhata(pageItem.customer.id) },
                                onPbsEditClicked = { pbsManagerCustomer = pageItem },
                                onCallClicked = {
                                    if (pageItem.customer.phone.isNotBlank()) {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${pageItem.customer.phone}")))
                                    }
                                },
                                onNotesClicked = { customerForNotes = Pair(pageItem.customer.id, pageItem.customer.name) },
                                onQuickDuePaymentClicked = { quickDuePaymentCustomer = pageItem },
                                onEditCustomerClicked = { cust -> editingMasterCustomer = cust },
                                onBillEditClicked = { overridingBillCustomer = pageItem },
                                onDueEditClicked = { editingDueCustomer = pageItem },
                                onAdvanceEditClicked = { editingAdvanceCustomer = pageItem },
                                onMoreClicked = { runnerMoreCustomerItem = pageItem },
                                onAiNoteClicked = { aiDeliveryNoteCustomer = pageItem },
                                onPoliteReminderClicked = { faceToFaceReminderCustomer = pageItem }
                            )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = deliveredAnimCustomer != null,
                        enter = scaleIn(initialScale = 0.8f) + fadeIn(),
                        exit = scaleOut(targetScale = 0.9f) + fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF15803D),
                            shadowElevation = 12.dp,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("DELIVERED ✓", fontWeight = FontWeight.Black, fontSize = 17.sp, color = Color.White)
                                    Text(deliveredAnimCustomer ?: "", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.95f))
                                }
                            }
                        }
                    }
                }

                Runner3DWheelScrubber(
                    cards = cards,
                    currentItemId = currentItem.customer.id,
                    onSelectCustomer = { cId ->
                        activeCustomerId = cId
                        viewModel.setActiveRunnerCustomerId(cId)
                    },
                    onScrubbingCustomerChanged = { item -> scrubbingCustomerItem = item }
                )
            }
        }
    }

    // DIALOGS & OVERLAYS
    showNagaReasonCustomer?.let { nagaItem ->
        NagaReasonDialog(
            item = nagaItem,
            onSelectReason = { reason ->
                val reasonVoice = if (reason.isNotBlank()) " नागा: $reason" else " नागा"
                voiceManager.speakNaga("${nagaItem.customer.name}$reasonVoice")
                viewModel.markNaga(nagaItem, reason = reason) {
                    advanceAfterAction(nagaItem.customer.id, skipCompleted = true)
                }
                showNagaReasonCustomer = null
            },
            onDismiss = { showNagaReasonCustomer = null }
        )
    }

    if (showCashCustomerDialog) {
        CashCustomerDialog(
            onDismiss = { showCashCustomerDialog = false },
            onSaveAndDeliver = { name, milkType, liters, rate, cash ->
                viewModel.addQuickCustomerAndDeliver(
                    name = name,
                    milkType = milkType,
                    liters = liters,
                    rate = rate,
                    cash = cash,
                    saveAsRegular = false
                ) { showCashCustomerDialog = false }
            }
        )
    }

    customRateDialogCustomer?.let { custItem ->
        var tempRateText by remember { mutableStateOf(custItem.applicableRate.toString()) }
        AlertDialog(
            onDismissRequest = { customRateDialogCustomer = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Customer Rate (दर)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text("${custItem.customer.name} के लिए नया rate (₹/L) सेट करें:", fontSize = 13.sp)
                    OutlinedTextField(
                        value = tempRateText,
                        onValueChange = { tempRateText = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = colorScheme.primary) },
                        suffix = { Text("/L", fontWeight = FontWeight.Bold, color = colorScheme.primary) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val r = tempRateText.toDoubleOrNull()
                        if (r != null && r > 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.updateCustomerRate(custItem.customer.id, r)
                        }
                        customRateDialogCustomer = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("SAVE RATE", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { customRateDialogCustomer = null }) { Text("CANCEL") } }
        )
    }

    editingMasterCustomer?.let { cust ->
        EditCustomerMasterDialog(
            customer = cust,
            onDismiss = { editingMasterCustomer = null },
            onSave = { updated -> viewModel.updateCustomerMaster(updated) { editingMasterCustomer = null } }
        )
    }

    editingDueCustomer?.let { item ->
        ReconcileDueDialog(
            item = item,
            onDismiss = { editingDueCustomer = null },
            onConfirm = { targetDue, note ->
                val baseBal = if (item.prevDue > 0) item.prevDue else 0.0
                viewModel.recordDueAdjustment(item.customer.id, baseBal, targetDue, note = note) { editingDueCustomer = null }
            }
        )
    }

    editingAdvanceCustomer?.let { item ->
        AdjustAdvanceDialog(
            item = item,
            onDismiss = { editingAdvanceCustomer = null },
            onConfirm = { targetAdvance, note ->
                val curAdv = if (item.prevDue < 0) -item.prevDue else 0.0
                viewModel.recordAdvanceAdjustment(item.customer.id, curAdv, targetAdvance, note = note) { editingAdvanceCustomer = null }
            }
        )
    }

    overridingBillCustomer?.let { item ->
        OverrideBillDialog(
            item = item,
            onDismiss = { overridingBillCustomer = null },
            onConfirm = { customBill, customCash ->
                viewModel.saveDeliveryWithCustomBill(item, customBill, customCash) { overridingBillCustomer = null }
            }
        )
    }

    pbsManagerCustomer?.let { item ->
        PbsManagerDialog(item = item, viewModel = viewModel, onDismiss = { pbsManagerCustomer = null })
    }

    runnerMoreCustomerItem?.let { item ->
        RunnerMoreMenuDialog(
            item = item,
            onDismiss = { runnerMoreCustomerItem = null },
            onOpenKhata = { onNavigateToCustomerKhata(item.customer.id) },
            onQuickDuePayment = { quickDuePaymentCustomer = item },
            onOpenReceipt = { runnerReceiptCustomerItem = item },
            onOpenNotes = { customerForNotes = Pair(item.customer.id, item.customer.name) },
            onOpenWhatsApp = {
                val lit = item.currentMilkInput.toDoubleOrNull() ?: item.customer.defaultLiters
                val cash = item.currentCashInput.toDoubleOrNull() ?: 0.0
                WhatsAppReportManager.sendDeliveryReceipt(
                    context = context,
                    customerPhone = item.customer.phone,
                    customerName = item.customer.name,
                    dateStr = CalculationEngine.formatDateDisplay(uiState.selectedDate),
                    liters = lit,
                    milkType = item.customer.milkType,
                    rate = item.applicableRate,
                    todayBill = item.todayBill,
                    cashPaid = cash,
                    totalRemainingDue = item.remainingDue,
                    onlinePaid = 0.0
                )
            },
            onEditMaster = { editingMasterCustomer = item.customer },
            onAiCleanName = { aiCustomerCleanCustomer = item },
            onAiDeliveryNote = { aiDeliveryNoteCustomer = item }
        )
    }

    quickDuePaymentCustomer?.let { item ->
        QuickDuePaymentDialog(
            item = item,
            onDismiss = { quickDuePaymentCustomer = null },
            onConfirmPayment = { amount, note ->
                viewModel.recordOneTapPayment(
                    customerId = item.customer.id,
                    amount = amount,
                    mode = "Cash",
                    note = note
                ) {
                    quickDuePaymentCustomer = null
                    Toast.makeText(context, "₹%.0f बकाया जमा दर्ज ✓".format(amount), Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    aiDeliveryNoteCustomer?.let { item ->
        AiDeliveryNoteDialog(
            item = item,
            onDismiss = { aiDeliveryNoteCustomer = null },
            onSaveNote = { content ->
                viewModel.saveCustomerNote(item.customer.id, content, isPinned = true) { aiDeliveryNoteCustomer = null }
            }
        )
    }

    aiCustomerCleanCustomer?.let { item ->
        AiCustomerCleanDialog(
            item = item,
            onDismiss = { aiCustomerCleanCustomer = null },
            onSave = { cName, cMohalla, finalLandmark ->
                viewModel.updateCustomerMaster(item.customer.copy(name = cName, mohalla = cMohalla, landmark = finalLandmark)) {
                    aiCustomerCleanCustomer = null
                }
            }
        )
    }

    faceToFaceReminderCustomer?.let { item ->
        FaceToFaceReminderDialog(item = item, voiceManager = voiceManager, onDismiss = { faceToFaceReminderCustomer = null })
    }

    runnerReceiptCustomerItem?.let { item ->
        RunnerReceiptShareDialog(
            item = item,
            selectedDate = uiState.selectedDate,
            upiId = "",
            dairyPhone = "9897259461",
            onDismiss = { runnerReceiptCustomerItem = null }
        )
    }

    if (showAiMunshiDialog) {
        AiMunshiDialog(
            customers = uiState.allActiveCustomers,
            onDismiss = { showAiMunshiDialog = false },
            onExecuteCommand = { cmd ->
                viewModel.executeAiMunshiCommand(
                    cmd = cmd,
                    onSuccess = { showAiMunshiDialog = false },
                    onError = { err -> Toast.makeText(context, err, Toast.LENGTH_SHORT).show() }
                )
            }
        )
    }

    if (showDateCalendarDialog) {
        RunnerMonthCalendarDialog(
            selectedDate = uiState.selectedDate,
            onDateSelected = { newDate ->
                viewModel.onDateSelected(newDate)
            },
            onDismiss = { showDateCalendarDialog = false }
        )
    }

    customerForNotes?.let { (cId, cName) ->
        CustomerNotesDialog(customerId = cId, customerName = cName, viewModel = viewModel, onDismiss = { customerForNotes = null })
    }

    if (showGuidelineDialog) {
        RunnerGuidelineDialog(onDismiss = { showGuidelineDialog = false })
    }

    if (showInventoryDialog) {
        SmartMilkInventoryDialog(
            uiState = uiState,
            onDismiss = { showInventoryDialog = false },
            onSaveOpening = { buffalo, cow ->
                viewModel.setOpeningInventory(buffalo, cow) { showInventoryDialog = false }
            }
        )
    }

    if (showDailyClosingDialog) {
        DailyClosingSummaryDialog(
            uiState = uiState,
            onDismiss = { showDailyClosingDialog = false },
            onShareWhatsApp = {
                WhatsAppReportManager.sendNightlyClosingSummary(
                    context = context,
                    dateStr = CalculationEngine.formatDateDisplay(uiState.selectedDate),
                    totalMilkLiters = uiState.totalMilk,
                    totalCashCollected = CalculationEngine.round2(uiState.totalCashCollected + uiState.todaySeparateDuePayments),
                    completedDeliveries = uiState.completedCount,
                    totalCustomers = uiState.allActiveCustomers.size,
                    nagaCount = uiState.nagaCount,
                    alternateOffCount = uiState.alternateOffCount,
                    totalOnlineCollected = uiState.totalOnlineCollected,
                    totalBilled = uiState.totalBill,
                    totalMarketDue = uiState.totalMarketDue,
                    totalAdvance = uiState.totalCustomerAdvance
                )
            },
            onSharePdf = {
                viewModel.generateDailyReportPdf(context) { pdfRes ->
                    if (pdfRes.success && pdfRes.uri != null) {
                        WhatsAppReportManager.sharePdfViaWhatsApp(
                            context = context,
                            pdfUri = pdfRes.uri,
                            caption = "🥛 शाहबुद्दीन डेयरी — दैनिक रिपोर्ट (${CalculationEngine.formatDateDisplay(uiState.selectedDate)})"
                        )
                    } else {
                        Toast.makeText(context, pdfRes.message, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onCallCustomer = { dueItem ->
                if (dueItem.customer.phone.isNotBlank()) {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${dueItem.customer.phone}")))
                } else {
                    Toast.makeText(context, "फ़ोन नंबर सेव नहीं है", Toast.LENGTH_SHORT).show()
                }
            },
            onWhatsAppCustomer = { dueItem ->
                WhatsAppReportManager.sendGentleDueReminder(
                    context = context,
                    customerPhone = dueItem.customer.phone,
                    customerName = dueItem.customer.name,
                    dueAmount = dueItem.remainingDue,
                    upiId = null
                )
            }
        )
    }

    scrubbingCustomerItem?.let { scrubItem ->
        RunnerScrubberHudCard(scrubItem = scrubItem)
    }
}
