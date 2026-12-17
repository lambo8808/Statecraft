package com.example.simulation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ExecutiveVoiceSpeaker
import com.example.ai.GeminiStoryEngine
import com.example.ai.StoryTurnEntry
import com.example.ai.forceRefreshAppCheckToken
import com.example.data.CareerRepository
import com.example.data.CareerSnapshot
import com.example.data.LegacyRecord
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class PresidencyViewModel(
    private val repository: CareerRepository,
    private val currentUserId: String,
    private val storyEngine: GeminiStoryEngine = GeminiStoryEngine(),
    private val voiceSpeaker: ExecutiveVoiceSpeaker? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(SimulationUiState())
    val uiState: StateFlow<SimulationUiState> = _uiState.asStateFlow()

    private val fallbackSpeakingFlow = MutableStateFlow(false)
    private val fallbackVoiceEnabledFlow = MutableStateFlow(true)
    val isAssistantSpeaking: StateFlow<Boolean> = voiceSpeaker?.isSpeaking ?: fallbackSpeakingFlow.asStateFlow()
    val isVoiceEnabled: StateFlow<Boolean> = voiceSpeaker?.voiceEnabled ?: fallbackVoiceEnabledFlow.asStateFlow()

    val savedCareers: StateFlow<CloudUiState<List<CareerSnapshot>>> = repository
        .observeCareers(currentUserId)
        .map<List<CareerSnapshot>, CloudUiState<List<CareerSnapshot>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing saved careers", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Unable to sync cloud careers"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    val legacyRecords: StateFlow<CloudUiState<List<LegacyRecord>>> = repository
        .observeLegacyRecords(currentUserId)
        .map<List<LegacyRecord>, CloudUiState<List<LegacyRecord>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing legacy records", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Unable to load Hall of Fame"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    private var tickerJob: Job? = null
    private var stampJob: Job? = null
    private var electionRevealJob: Job? = null
    private var storyJob: Job? = null

    fun startNewAdministration(
        presidentName: String,
        party: PoliticalParty,
        advisor: ChiefAdvisor
    ) {
        stopAllLoops()
        val cleanName = presidentName.trim().take(48).ifEmpty { "Elena Vance" }
        val standing = if (advisor == ChiefAdvisor.DIPLOMAT) 78.0 else 68.0
        val initialRegions = SimulationContent.initialRegions(party)
        val initialBudget = BudgetState(taxRate = party.baseTax)
        val initialBills = SimulationContent.billCatalog.take(4)

        val freshState = SimulationUiState(
            initialized = true,
            careerId = null,
            presidentName = cleanName,
            party = party,
            advisor = advisor,
            termNumber = 1,
            currentWeek = 1,
            speed = SimSpeed.NORMAL_1X,
            approval = party.startingApproval,
            peakApproval = party.startingApproval,
            treasuryBillions = 120.0,
            gdpGrowth = 2.4,
            inflation = 2.6,
            unemployment = 4.5,
            stability = 72.0,
            congressSupport = party.startingCongress,
            internationalStanding = standing,
            politicalCapital = 45,
            campaignFunds = 28.0,
            budget = initialBudget,
            pendingBills = initialBills,
            regions = initialRegions,
            selectedRegionId = initialRegions.first().id,
            gazette = listOf(
                GazetteHeadline(
                    id = "inauguration_1",
                    outlet = "THE AURELIAN HERALD",
                    weekLabel = "WK 1",
                    headline = "President $cleanName takes Oath of Office; ${party.displayName} unveils 100-day agenda."
                ),
                GazetteHeadline(
                    id = "bills_inbox_1",
                    outlet = "CAPITOL WIRE",
                    weekLabel = "WK 1",
                    headline = "Four priority bills await your Presidential Seal on the Resolute Desk."
                )
            ),
            telemetryHistory = listOf(TelemetryPoint(1, party.startingApproval, 2.4, 2.6))
        )

        _uiState.value = freshState.copy(
            currentSpeakerName = advisor.fullName,
            currentSpeakerRole = "${advisor.roleTitle.uppercase()} • INTERCOM"
        )
        startTickerLoop(SimSpeed.NORMAL_1X)
        viewModelScope.launch {
            delay(650L)
            if (_uiState.value.initialized && _uiState.value.storyLog.isEmpty() && !_uiState.value.aiThinking) {
                requestStoryBriefing(
                    recentTriggerEvent = "President $cleanName (${party.displayName}) has just taken the Oath of Office and stepped behind the Resolute Desk on Day 1. Greet the President aloud over the desk intercom, introduce an immediate realistic political situation unfolding in the Republic of Aurelia, and give 3 tailored roleplay directives."
                )
            }
        }

        // Create initial cloud career slot immediately
        viewModelScope.launch {
            _uiState.update { it.copy(savingToCloud = true) }
            val result = repository.createCareer(toCareerSnapshot(freshState))
            result.onSuccess { newId ->
                _uiState.update {
                    it.copy(
                        careerId = newId,
                        savingToCloud = false,
                        cloudSyncMessage = "Administration synced to cloud"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        savingToCloud = false,
                        errorBanner = "Offline session active (cloud sync failed: ${err.localizedMessage ?: "error"})"
                    )
                }
            }
        }
    }

    fun resumeCareer(snapshot: CareerSnapshot) {
        stopAllLoops()
        val party = PoliticalParty.entries.firstOrNull { it.name == snapshot.party } ?: PoliticalParty.CENTRIST
        val advisor = ChiefAdvisor.entries.firstOrNull { it.name == snapshot.advisor } ?: ChiefAdvisor.ECONOMIST
        val baseRegions = SimulationContent.initialRegions(party).map { region ->
            region.copy(incumbentSupport = snapshot.regionSupport[region.id] ?: region.incumbentSupport)
        }
        val enacted = snapshot.activePolicyIds.toSet()
        val pending = SimulationContent.billCatalog.filterNot { it.id in enacted }.take(4)

        val resumed = SimulationUiState(
            initialized = true,
            careerId = snapshot.id,
            presidentName = snapshot.presidentName,
            party = party,
            advisor = advisor,
            termNumber = snapshot.termNumber,
            currentWeek = snapshot.currentWeek,
            speed = SimSpeed.PAUSED,
            approval = snapshot.approval,
            peakApproval = snapshot.peakApproval,
            treasuryBillions = snapshot.treasuryBillions,
            gdpGrowth = snapshot.gdpGrowth,
            inflation = snapshot.inflation,
            unemployment = snapshot.unemployment,
            stability = snapshot.stability,
            congressSupport = snapshot.congressSupport,
            internationalStanding = snapshot.internationalStanding,
            politicalCapital = snapshot.politicalCapital,
            campaignFunds = snapshot.campaignFunds,
            billsSignedCount = snapshot.billsSignedCount,
            billsVetoedCount = snapshot.billsVetoedCount,
            crisesResolvedCount = snapshot.crisesResolvedCount,
            electionsWon = snapshot.electionsWon,
            budget = BudgetState.fromMap(snapshot.budgetRates),
            pendingBills = pending,
            enactedPolicyIds = enacted,
            regions = baseRegions,
            selectedRegionId = baseRegions.first().id,
            gazette = listOf(
                GazetteHeadline(
                    id = "resumed_${snapshot.currentWeek}",
                    outlet = "EXECUTIVE ARCHIVE",
                    weekLabel = "WK ${snapshot.currentWeek}",
                    headline = "Resumed President ${snapshot.presidentName}'s Term ${snapshot.termNumber} from cloud vault."
                )
            ),
            telemetryHistory = listOf(
                TelemetryPoint(snapshot.currentWeek, snapshot.approval, snapshot.gdpGrowth, snapshot.inflation)
            )
        )
        _uiState.value = resumed.copy(
            currentSpeakerName = advisor.fullName,
            currentSpeakerRole = "${advisor.roleTitle.uppercase()} • INTERCOM"
        )
        viewModelScope.launch {
            delay(650L)
            if (_uiState.value.initialized && _uiState.value.storyLog.isEmpty() && !_uiState.value.aiThinking) {
                requestStoryBriefing(
                    recentTriggerEvent = "President ${snapshot.presidentName} returned to the Resolute Desk in Term ${snapshot.termNumber}, Week ${snapshot.currentWeek}. Deliver a spoken status briefing reflecting current approval, inflation, treasury, and polling, and open the next compelling story chapter."
                )
            }
        }
    }

    fun setSpeed(speed: SimSpeed) {
        _uiState.update { it.copy(speed = speed) }
        if (speed == SimSpeed.PAUSED) {
            tickerJob?.cancel()
            tickerJob = null
        } else {
            startTickerLoop(speed)
        }
    }

    private fun startTickerLoop(speed: SimSpeed) {
        tickerJob?.cancel()
        if (speed == SimSpeed.PAUSED) return
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(speed.tickIntervalMs)
                val current = _uiState.value
                if (!current.initialized || current.speed == SimSpeed.PAUSED) break
                // Auto-pause while player is inside Debate, Election Night, or Live Intercom briefing
                if (current.activeOverlay == DeskToolOverlay.DEBATE_STAGE ||
                    current.activeOverlay == DeskToolOverlay.ELECTION_NIGHT ||
                    current.activeOverlay == DeskToolOverlay.INTERCOM_DIRECTOR
                ) {
                    continue
                }
                val next = SimulationEngine.tickWeek(current)
                _uiState.value = next
                if (next.activeOverlay == DeskToolOverlay.ELECTION_NIGHT && next.electionNight != null) {
                    startElectionNightReveal()
                    break
                }
            }
        }
    }

    fun openOverlay(overlay: DeskToolOverlay) {
        _uiState.update { current ->
            // Pause real-time clock automatically when picking up hotline, intercom, or entering debate
            val shouldPause = overlay == DeskToolOverlay.HOTLINE_PHONE ||
                overlay == DeskToolOverlay.DEBATE_STAGE ||
                overlay == DeskToolOverlay.INTERCOM_DIRECTOR
            if (shouldPause) {
                tickerJob?.cancel()
                tickerJob = null
            }
            current.copy(
                activeOverlay = overlay,
                speed = if (shouldPause) SimSpeed.PAUSED else current.speed
            )
        }
        val state = _uiState.value
        if (overlay == DeskToolOverlay.INTERCOM_DIRECTOR &&
            state.currentSpokenBriefing.isBlank() &&
            !state.aiThinking
        ) {
            requestStoryBriefing()
        }
    }

    fun closeOverlay() {
        _uiState.update {
            if (it.activeOverlay == DeskToolOverlay.ELECTION_NIGHT || it.activeOverlay == DeskToolOverlay.DEBATE_STAGE) {
                it
            } else {
                it.copy(activeOverlay = DeskToolOverlay.NONE)
            }
        }
    }

    fun stampCurrentBill(sign: Boolean) {
        val current = _uiState.value
        val bill = current.currentDeskBill ?: return
        if (current.stampState != StampAnimationState.IDLE) return

        if (sign && current.politicalCapital < bill.capitalCost) {
            _uiState.update {
                it.copy(errorBanner = "Need ${bill.capitalCost} Political Capital to sign ${bill.billCode} (you have ${current.politicalCapital}).")
            }
            return
        }

        stampJob?.cancel()
        stampJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    stampState = if (sign) StampAnimationState.STAMPING_SIGN else StampAnimationState.STAMPING_VETO,
                    lastStampedBillTitle = bill.title,
                    errorBanner = null
                )
            }
            delay(260L)
            _uiState.update {
                it.copy(
                    stampState = if (sign) StampAnimationState.STAMPED_SIGN else StampAnimationState.STAMPED_VETO
                )
            }
            delay(460L)
            val updated = if (sign) {
                SimulationEngine.applyBillSign(_uiState.value, bill)
            } else {
                SimulationEngine.applyBillVeto(_uiState.value, bill)
            }
            _uiState.value = updated.copy(stampState = StampAnimationState.IDLE)
            saveCheckpointSilently()
            if (!_uiState.value.aiThinking) {
                val verb = if (sign) "SIGNED INTO LAW" else "VETOED"
                requestStoryBriefing(
                    recentTriggerEvent = "President ${updated.presidentName} just physically stamped $verb on ${bill.billCode} (${bill.title}). React aloud in character to how Congress, markets, and voters respond, and advance the ongoing storyline around this decision."
                )
            }
        }
    }

    fun draftBillToDesk(bill: PolicyBill) {
        _uiState.update { current ->
            if (bill.id in current.enactedPolicyIds) return@update current
            val reordered = listOf(bill) + current.pendingBills.filterNot { it.id == bill.id }
            current.copy(
                pendingBills = reordered,
                activeOverlay = DeskToolOverlay.NONE,
                cloudSyncMessage = "${bill.billCode} placed on your blotter for stamping"
            )
        }
    }

    fun resolveCrisis(option: CrisisOption) {
        val current = _uiState.value
        if (current.politicalCapital < option.capitalCost) {
            _uiState.update {
                it.copy(errorBanner = "Requires ${option.capitalCost} Political Capital (have ${current.politicalCapital}).")
            }
            return
        }
        val updated = SimulationEngine.applyCrisisChoice(current, option)
        _uiState.value = updated
        saveCheckpointSilently()
    }

    fun updateBudget(transform: (BudgetState) -> BudgetState) {
        _uiState.update { current ->
            val updatedBudget = transform(current.budget)
            current.copy(budget = updatedBudget)
        }
    }

    fun selectRegion(regionId: String) {
        _uiState.update { it.copy(selectedRegionId = regionId) }
    }

    fun runCampaignAction(regionId: String, action: CampaignActionType) {
        val current = _uiState.value
        if (action != CampaignActionType.FUNDRAISER && current.campaignFunds < action.costMillions) {
            _uiState.update {
                it.copy(errorBanner = "Need $${action.costMillions.toInt()}M campaign funds for ${action.label}. Hold a Donor Gala first.")
            }
            return
        }
        if (current.politicalCapital < action.capitalCost) {
            _uiState.update {
                it.copy(errorBanner = "Need ${action.capitalCost} Political Capital for ${action.label}.")
            }
            return
        }
        _uiState.value = SimulationEngine.applyCampaignAction(current, regionId, action)
        saveCheckpointSilently()
    }

    fun answerDebateRound(choice: DebateChoice) {
        _uiState.update { current ->
            val nextRegions = current.regions.map { region ->
                val delta = choice.nationalSwing * 0.65 +
                    if (region.id == choice.targetRegionId) choice.regionalSwing else 0.0
                region.copy(incumbentSupport = (region.incumbentSupport + delta).coerceIn(20.0, 85.0))
            }
            val nextApproval = (current.approval + choice.nationalSwing * 0.7).coerceIn(5.0, 96.0)
            val nextRound = current.currentDebateRoundIndex + 1
            val debateFinished = nextRound >= current.debateQuestions.size
            current.copy(
                approval = nextApproval,
                peakApproval = maxOf(current.peakApproval, nextApproval),
                regions = nextRegions,
                currentDebateRoundIndex = if (debateFinished) 0 else nextRound,
                lastDebateFeedback = choice.factCheckNote,
                activeOverlay = if (debateFinished) DeskToolOverlay.NONE else DeskToolOverlay.DEBATE_STAGE,
                gazette = SimulationEngine.prependHeadline(
                    current.gazette,
                    GazetteHeadline(
                        id = "debate_r${current.currentDebateRoundIndex}_${current.currentWeek}",
                        outlet = "SNAP POLL",
                        weekLabel = "WK ${current.currentWeek}",
                        headline = "Debate Round ${current.currentDebateRoundIndex + 1}: ${choice.factCheckNote}"
                    )
                )
            )
        }
    }

    private fun startElectionNightReveal() {
        electionRevealJob?.cancel()
        electionRevealJob = viewModelScope.launch {
            val totalRegions = _uiState.value.electionNight?.regionResults?.size ?: return@launch
            for (step in 1..totalRegions) {
                delay(750L)
                _uiState.update { current ->
                    val night = current.electionNight ?: return@update current
                    val revealed = night.regionResults.take(step)
                    val incEv = revealed.filter { it.second }.sumOf { it.first.electoralVotes }
                    val chalEv = revealed.filterNot { it.second }.sumOf { it.first.electoralVotes }
                    current.copy(
                        electionNight = night.copy(
                            revealedCount = step,
                            incumbentEv = incEv,
                            challengerEv = chalEv,
                            finished = step == totalRegions,
                            wonElection = incEv >= 136
                        )
                    )
                }
            }
        }
    }

    fun finalizeElectionOutcome() {
        val current = _uiState.value
        val night = current.electionNight ?: return
        if (night.wonElection && current.termNumber == 1) {
            // Re-elected! Launch Term 2
            val newTermState = current.copy(
                termNumber = 2,
                currentWeek = 1,
                electionsWon = current.electionsWon + 1,
                politicalCapital = (current.politicalCapital + 25).coerceAtMost(100),
                approval = (current.approval + 6.0).coerceAtMost(90.0),
                congressSupport = (current.congressSupport + 5.0).coerceAtMost(90.0),
                debateTriggeredForTerm = false,
                currentDebateRoundIndex = 0,
                lastDebateFeedback = null,
                electionNight = null,
                activeOverlay = DeskToolOverlay.NONE,
                speed = SimSpeed.NORMAL_1X,
                gazette = SimulationEngine.prependHeadline(
                    current.gazette,
                    GazetteHeadline(
                        id = "reelected_term2",
                        outlet = "THE AURELIAN HERALD",
                        weekLabel = "TERM 2",
                        headline = "LANDSLIDE MANDATE: President ${current.presidentName} wins ${night.incumbentEv} EV for Second Term!",
                        isUrgent = true
                    )
                )
            )
            _uiState.value = newTermState
            startTickerLoop(SimSpeed.NORMAL_1X)
            saveCheckpointSilently()
        } else {
            // Term-limited after 2 terms OR defeated in election -> Archive LegacyRecord!
            val totalWins = if (night.wonElection) current.electionsWon + 1 else current.electionsWon
            val outcomeLabel = when {
                night.wonElection && current.termNumber >= 2 -> "Re-Elected & Term-Limited Statesperson (${night.incumbentEv} EV)"
                else -> "Conceded Election (${night.incumbentEv}–${night.challengerEv} EV)"
            }
            val legacy = SimulationEngine.buildLegacyRecord(currentUserId, current, outcomeLabel, totalWins)
            viewModelScope.launch {
                _uiState.update { it.copy(savingToCloud = true) }
                current.careerId?.let { id ->
                    repository.saveCheckpoint(id, toCareerSnapshot(current), conclude = true)
                }
                repository.archiveLegacy(legacy)
                _uiState.update {
                    it.copy(
                        savingToCloud = false,
                        electionNight = null,
                        activeOverlay = DeskToolOverlay.CAREER_ARCHIVE,
                        concludedSummaryTitle = "${legacy.legacyGrade}-Tier • ${legacy.legacyTitle} (${legacy.legacyScore} pts)",
                        cloudSyncMessage = "Presidential Legacy archived in Hall of Fame"
                    )
                }
            }
        }
    }

    fun manualCloudSave() {
        val current = _uiState.value
        if (!current.initialized) return
        viewModelScope.launch {
            _uiState.update { it.copy(savingToCloud = true, errorBanner = null) }
            val existingId = current.careerId
            val result = if (existingId != null) {
                repository.saveCheckpoint(existingId, toCareerSnapshot(current))
            } else {
                repository.createCareer(toCareerSnapshot(current)).map { newId ->
                    _uiState.update { it.copy(careerId = newId) }
                }
            }
            result.onSuccess {
                _uiState.update {
                    it.copy(savingToCloud = false, cloudSyncMessage = "Saved to cloud (${current.dateDisplay})")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        savingToCloud = false,
                        errorBanner = "Cloud save failed: ${err.localizedMessage ?: "check connection"}"
                    )
                }
            }
        }
    }

    fun deleteSavedCareer(careerId: String) {
        viewModelScope.launch {
            repository.deleteCareer(careerId).onSuccess {
                _uiState.update { current ->
                    if (current.careerId == careerId) current.copy(careerId = null) else current
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorBanner = "Delete failed: ${err.localizedMessage}") }
            }
        }
    }

    fun deleteLegacyRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteLegacy(recordId).onFailure { err ->
                _uiState.update { it.copy(errorBanner = "Delete failed: ${err.localizedMessage}") }
            }
        }
    }

    fun returnToInauguration() {
        stopAllLoops()
        _uiState.value = SimulationUiState(initialized = false)
    }

    fun clearNotices() {
        _uiState.update { it.copy(cloudSyncMessage = null, errorBanner = null) }
    }

    private fun saveCheckpointSilently() {
        val current = _uiState.value
        val id = current.careerId ?: return
        viewModelScope.launch {
            repository.saveCheckpoint(id, toCareerSnapshot(current))
        }
    }

    private fun toCareerSnapshot(state: SimulationUiState): CareerSnapshot = CareerSnapshot(
        id = state.careerId ?: "",
        userId = currentUserId,
        presidentName = state.presidentName,
        party = state.party.name,
        advisor = state.advisor.name,
        status = "ACTIVE",
        termNumber = state.termNumber,
        currentWeek = state.currentWeek,
        approval = state.approval,
        treasuryBillions = state.treasuryBillions,
        gdpGrowth = state.gdpGrowth,
        inflation = state.inflation,
        unemployment = state.unemployment,
        stability = state.stability,
        congressSupport = state.congressSupport,
        internationalStanding = state.internationalStanding,
        politicalCapital = state.politicalCapital,
        campaignFunds = state.campaignFunds,
        peakApproval = state.peakApproval,
        billsSignedCount = state.billsSignedCount,
        billsVetoedCount = state.billsVetoedCount,
        crisesResolvedCount = state.crisesResolvedCount,
        electionsWon = state.electionsWon,
        activePolicyIds = state.enactedPolicyIds.toList(),
        regionSupport = state.regions.associate { it.id to it.incumbentSupport },
        budgetRates = state.budget.toMap()
    )

    fun submitRoleplayDirective(directive: String) {
        val cleaned = directive.trim()
        if (cleaned.isEmpty() || _uiState.value.aiThinking) return
        val hasCrisis = _uiState.value.activeCrisis != null
        requestStoryBriefing(
            playerDirective = cleaned,
            resolveActiveCrisis = hasCrisis
        )
    }

    fun consultIntercomOnCrisis() {
        val crisis = _uiState.value.activeCrisis
        openOverlay(DeskToolOverlay.INTERCOM_DIRECTOR)
        if (crisis != null && !_uiState.value.aiThinking) {
            requestStoryBriefing(
                recentTriggerEvent = "URGENT RED HOTLINE CRISIS: ${crisis.title} (${crisis.department}, Caller: ${crisis.callerName}) — ${crisis.transcript}. Brief the President immediately on the intercom and propose 3 bold, custom roleplay maneuvers (the President can also issue any custom order to resolve it)."
            )
        }
    }

    fun retryLastStoryBriefing() {
        val current = _uiState.value
        if (current.aiThinking) return
        val needsTokenRefresh = current.aiError?.contains("App Check", ignoreCase = true) == true ||
            current.aiError?.contains("403", ignoreCase = true) == true
        requestStoryBriefing(
            playerDirective = current.lastStoryDirectiveDraft,
            recentTriggerEvent = current.lastStoryTriggerEvent,
            resolveActiveCrisis = current.activeCrisis != null && !current.lastStoryDirectiveDraft.isNullOrBlank(),
            forceRefreshToken = needsTokenRefresh
        )
    }

    fun requestStoryBriefing(
        playerDirective: String? = null,
        recentTriggerEvent: String? = null,
        resolveActiveCrisis: Boolean = false,
        forceRefreshToken: Boolean = false
    ) {
        val snapshot = _uiState.value
        if (!snapshot.initialized) return

        storyJob?.cancel()
        voiceSpeaker?.stop()
        _uiState.update {
            it.copy(
                aiThinking = true,
                aiError = null,
                lastStoryDirectiveDraft = playerDirective,
                lastStoryTriggerEvent = recentTriggerEvent
            )
        }

        storyJob = viewModelScope.launch {
            try {
                if (forceRefreshToken) {
                    forceRefreshAppCheckToken()
                }
                val result = storyEngine.advanceStoryline(
                    state = snapshot,
                    playerDirective = playerDirective,
                    recentTriggerEvent = recentTriggerEvent
                )
                _uiState.update { current ->
                    val nextApproval = (current.approval + result.approvalDelta).coerceIn(5.0, 96.0)
                    val nextTreasury = (current.treasuryBillions + result.treasuryDelta).coerceIn(-600.0, 900.0)
                    val nextGdp = (current.gdpGrowth + result.gdpDelta).coerceIn(-4.5, 8.5)
                    val nextInflation = (current.inflation + result.inflationDelta).coerceIn(0.4, 14.0)
                    val nextStability = (current.stability + result.stabilityDelta).coerceIn(10.0, 99.0)
                    val nextCongress = (current.congressSupport + result.congressDelta).coerceIn(10.0, 96.0)
                    val nextStanding = (current.internationalStanding + result.standingDelta).coerceIn(10.0, 99.0)
                    val nextFunds = (current.campaignFunds + result.campaignFundsDelta).coerceIn(0.0, 180.0)

                    val updatedRegions = current.regions.map { region ->
                        val swing = if (region.id == result.targetRegionId) {
                            result.targetRegionSwing
                        } else {
                            result.approvalDelta * 0.25
                        }
                        region.copy(incumbentSupport = (region.incumbentSupport + swing).coerceIn(20.0, 86.0))
                    }

                    val updatedBills = if (result.generatedBill != null &&
                        current.pendingBills.none { it.title.equals(result.generatedBill.title, ignoreCase = true) }
                    ) {
                        listOf(result.generatedBill) + current.pendingBills
                    } else {
                        current.pendingBills
                    }

                    val nextChronicle = if (result.storySummaryUpdate.isNotBlank()) {
                        (current.storyChronicle + "WK ${current.currentWeek}: ${result.storySummaryUpdate}").takeLast(24)
                    } else {
                        current.storyChronicle
                    }

                    val turnEntry = StoryTurnEntry(
                        id = "turn_${current.currentWeek}_${System.currentTimeMillis() % 100000}",
                        weekLabel = "WK ${current.currentWeek}",
                        playerOrder = playerDirective,
                        speakerName = result.speakerName,
                        speakerRole = result.speakerRole,
                        chapterTitle = result.chapterTitle,
                        spokenBriefing = result.spokenBriefing,
                        pressHeadline = result.pressHeadline
                    )

                    val resolvedCrisis = resolveActiveCrisis && current.activeCrisis != null
                    val nextGazette = SimulationEngine.prependHeadline(
                        current.gazette,
                        GazetteHeadline(
                            id = "story_${current.currentWeek}_${System.currentTimeMillis() % 10000}",
                            outlet = "WEST WING WIRE",
                            weekLabel = "WK ${current.currentWeek}",
                            headline = result.pressHeadline,
                            isUrgent = result.generatedBill != null
                        )
                    )

                    current.copy(
                        approval = nextApproval,
                        peakApproval = maxOf(current.peakApproval, nextApproval),
                        treasuryBillions = nextTreasury,
                        gdpGrowth = nextGdp,
                        inflation = nextInflation,
                        stability = nextStability,
                        congressSupport = nextCongress,
                        internationalStanding = nextStanding,
                        campaignFunds = nextFunds,
                        regions = updatedRegions,
                        pendingBills = updatedBills,
                        activeCrisis = if (resolvedCrisis) null else current.activeCrisis,
                        crisesResolvedCount = if (resolvedCrisis) current.crisesResolvedCount + 1 else current.crisesResolvedCount,
                        gazette = nextGazette,
                        storyChapterTitle = result.chapterTitle,
                        storyChronicle = nextChronicle,
                        storyLog = (current.storyLog + turnEntry).takeLast(20),
                        currentSpeakerName = result.speakerName,
                        currentSpeakerRole = result.speakerRole,
                        currentSpokenBriefing = result.spokenBriefing,
                        dynamicDirectives = result.suggestedDirectives,
                        aiThinking = false,
                        aiError = null,
                        cloudSyncMessage = if (result.generatedBill != null) {
                            "New story bill drafted to desk: ${result.generatedBill.billCode}"
                        } else {
                            current.cloudSyncMessage
                        }
                    )
                }
                if (result.spokenBriefing.isNotBlank()) {
                    voiceSpeaker?.speak(result.spokenBriefing)
                }
                saveCheckpointSilently()
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Intercom story request timed out", e)
                _uiState.update {
                    it.copy(
                        aiThinking = false,
                        aiError = "Briefing desk timed out. Tap Retry to reconnect the intercom."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Intercom story request failed", e)
                _uiState.update {
                    it.copy(
                        aiThinking = false,
                        aiError = "Intercom error: ${e.localizedMessage ?: "Unable to reach Chief of Staff. Tap Retry."}"
                    )
                }
            }
        }
    }

    fun toggleVoiceEnabled() {
        val current = isVoiceEnabled.value
        voiceSpeaker?.setVoiceEnabled(!current)
    }

    fun replayCurrentBriefing() {
        val text = _uiState.value.currentSpokenBriefing
        if (text.isNotBlank()) {
            if (!isVoiceEnabled.value) {
                voiceSpeaker?.setVoiceEnabled(true)
            }
            voiceSpeaker?.speak(text)
        }
    }

    fun stopSpeaking() {
        voiceSpeaker?.stop()
    }

    private fun stopAllLoops() {
        tickerJob?.cancel()
        tickerJob = null
        stampJob?.cancel()
        stampJob = null
        electionRevealJob?.cancel()
        electionRevealJob = null
        storyJob?.cancel()
        storyJob = null
        voiceSpeaker?.stop()
    }

    override fun onCleared() {
        super.onCleared()
        stopAllLoops()
        voiceSpeaker?.shutdown()
    }

    private companion object {
        const val TAG = "PresidencyVM"
    }
}
