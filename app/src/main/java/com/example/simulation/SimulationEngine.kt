package com.example.simulation

import com.example.data.LegacyRecord
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object SimulationEngine {

    fun calculateFiscalProjection(
        budget: BudgetState,
        gdpGrowth: Double,
        activePolicyIds: Set<String>
    ): FiscalProjection {
        val activePolicies = SimulationContent.billCatalog.filter { it.id in activePolicyIds }
        val policyMonthlyNet = activePolicies.sumOf { it.monthlyTreasuryDelta }

        // Laffer-style realistic tax yield: optimal revenue efficiency peaks around ~38%
        val effectiveRate = budget.taxRate
        val lafferEfficiency = 1.0 - max(0.0, (effectiveRate - 34.0) * 0.012)
        val gdpScale = (1.0 + gdpGrowth * 0.035).coerceIn(0.75, 1.35)
        val monthlyRevenue = (effectiveRate * 1.18 * lafferEfficiency * gdpScale) + max(0.0, policyMonthlyNet)

        val spendingUnits = budget.defense * 0.14 +
            budget.healthcare * 0.17 +
            budget.infrastructure * 0.11 +
            budget.education * 0.11 +
            budget.energy * 0.09
        val monthlyExpenditure = spendingUnits + abs(min(0.0, policyMonthlyNet))

        return FiscalProjection(
            monthlyRevenue = monthlyRevenue,
            monthlyExpenditure = monthlyExpenditure,
            monthlyBalance = monthlyRevenue - monthlyExpenditure
        )
    }

    fun tickWeek(state: SimulationUiState): SimulationUiState {
        if (state.currentWeek >= 208) return state

        val nextWeek = state.currentWeek + 1
        val projection = calculateFiscalProjection(state.budget, state.gdpGrowth, state.enactedPolicyIds)
        val weeklyBalance = projection.monthlyBalance / 4.0

        // Debt service drag if treasury goes deeply negative
        val debtServiceWeekly = if (state.treasuryBillions < 0.0) {
            (state.treasuryBillions * 0.0018)
        } else {
            0.0
        }
        val nextTreasury = (state.treasuryBillions + weeklyBalance + debtServiceWeekly).coerceIn(-5000.0, 5000.0)

        // Realistic macroeconomic coupling
        val advisorGdpBoost = if (state.advisor == ChiefAdvisor.ECONOMIST) 0.03 else 0.0
        val taxDrag = (28.0 - state.budget.taxRate) * 0.012
        val investmentLift = ((state.budget.infrastructure - 45.0) + (state.budget.education - 45.0)) * 0.0025
        val inflationDrag = max(0.0, state.inflation - 3.5) * 0.025
        val stabilityFactor = (state.stability - 60.0) * 0.002
        val targetGdp = (2.1 + taxDrag * 5.0 + investmentLift * 8.0 + stabilityFactor * 5.0 - inflationDrag * 3.0 + advisorGdpBoost * 8.0)
            .coerceIn(-4.5, 6.5)
        val nextGdp = (state.gdpGrowth + (targetGdp - state.gdpGrowth) * 0.08).coerceIn(-12.0, 12.0)

        // Phillips curve + fiscal deficit inflation pressure
        val deficitPressure = if (projection.monthlyBalance < -4.0) abs(projection.monthlyBalance + 4.0) * 0.04 else -0.02
        val overheatPressure = max(0.0, nextGdp - 3.2) * 0.14
        val energyRelief = (state.budget.energy - 45.0) * 0.006
        val advisorInflRelief = if (state.advisor == ChiefAdvisor.ECONOMIST) 0.08 else 0.0
        val targetInflation = (2.3 + deficitPressure + overheatPressure - energyRelief - advisorInflRelief).coerceIn(0.6, 12.5)
        val nextInflation = (state.inflation + (targetInflation - state.inflation) * 0.07).coerceIn(-2.0, 20.0)

        // Okun's Law unemployment response
        val targetUnemployment = (5.2 - (nextGdp - 1.5) * 0.45).coerceIn(2.6, 14.0)
        val nextUnemployment = (state.unemployment + (targetUnemployment - state.unemployment) * 0.08).coerceIn(2.0, 25.0)

        // Stability & Congress drift
        val healthcareStability = (state.budget.healthcare - 48.0) * 0.008
        val defenseStability = (state.budget.defense - 48.0) * 0.005
        val inflationUnrest = max(0.0, nextInflation - 4.0) * 0.08
        val nextStability = (state.stability + healthcareStability + defenseStability - inflationUnrest).coerceIn(10.0, 100.0)

        // Approval follows real pocketbook economy + stability
        val economicMood = (nextGdp - 1.8) * 0.11 - max(0.0, nextInflation - 2.9) * 0.14 - max(0.0, nextUnemployment - 4.8) * 0.10
        val nextApproval = (state.approval + economicMood + (nextStability - 65.0) * 0.008).coerceIn(8.0, 95.0)
        val nextPeakApproval = max(state.peakApproval, nextApproval)

        val congressDrift = (nextApproval - 50.0) * 0.015
        val nextCongress = (state.congressSupport + congressDrift).coerceIn(15.0, 92.0)

        // Political capital regeneration every 2 weeks
        val capitalGain = if (nextWeek % 2 == 0) {
            val baseGain = if (state.advisor == ChiefAdvisor.STRATEGIST) 3 else 2
            if (nextApproval >= 55.0) baseGain + 1 else baseGain
        } else 0
        val nextCapital = (state.politicalCapital + capitalGain).coerceIn(0, 100)

        // Regional polling shifts gradually with national approval & economic mood
        val nextRegions = state.regions.map { region ->
            val regionalEconomicDrift = when (region.id) {
                "north_belt" -> (nextGdp - 2.0) * 0.09 - (nextUnemployment - 4.5) * 0.08
                "heartland" -> -max(0.0, nextInflation - 2.8) * 0.12 + (28.0 - state.budget.taxRate) * 0.015
                "sunbelt_coast" -> (nextGdp - 2.0) * 0.11 + (state.budget.energy - 45.0) * 0.008
                "capital_metro" -> (state.budget.education - 48.0) * 0.01 + (state.stability - 65.0) * 0.01
                "mountain_west" -> (28.0 - state.budget.taxRate) * 0.02 + (state.budget.defense - 48.0) * 0.008
                else -> (state.budget.healthcare - 48.0) * 0.012 + (nextGdp - 2.0) * 0.07
            }
            val anchorPull = (nextApproval - region.incumbentSupport) * 0.02
            region.copy(
                incumbentSupport = (region.incumbentSupport + regionalEconomicDrift + anchorPull).coerceIn(22.0, 82.0)
            )
        }

        // Replenish pending bill stack on the desk periodically if fewer than 3 bills waiting
        val existingBillIds = state.enactedPolicyIds + state.pendingBills.map { it.id }.toSet()
        val updatedBills = if (state.pendingBills.size < 3 && nextWeek % 6 == 0) {
            val nextBill = SimulationContent.billCatalog.firstOrNull { it.id !in existingBillIds }
            if (nextBill != null) state.pendingBills + nextBill else state.pendingBills
        } else {
            state.pendingBills
        }

        // Trigger a realistic breaking hotline crisis periodically (never overlap an active crisis or debate)
        var nextCrisis = state.activeCrisis
        var nextSeenCrises = state.seenCrisisIds
        var nextGazette = state.gazette
        val shouldSpawnCrisis = nextCrisis == null &&
            nextWeek in listOf(10, 28, 48, 70, 94, 118, 144, 170) &&
            nextWeek < 194

        if (shouldSpawnCrisis) {
            val candidate = SimulationContent.crisisCatalog.firstOrNull { it.id !in nextSeenCrises }
                ?: SimulationContent.crisisCatalog[(nextWeek / 10) % SimulationContent.crisisCatalog.size]
            nextCrisis = candidate
            nextSeenCrises = nextSeenCrises + candidate.id
            nextGazette = prependHeadline(
                nextGazette,
                GazetteHeadline(
                    id = "crisis_${nextWeek}_${candidate.id}",
                    outlet = "FLASH WIRE",
                    weekLabel = "WK $nextWeek",
                    headline = "HOTLINE RINGING: ${candidate.title} (${candidate.department})",
                    isUrgent = true
                )
            )
        } else if (nextWeek % 13 == 0) {
            val economicHeadline = when {
                nextInflation > 4.2 -> "Consumer prices accelerate to ${String.format("%.1f", nextInflation)}% as households feel squeeze."
                nextGdp > 3.2 -> "Aurelian GDP surges ${String.format("%.1f", nextGdp)}% YoY on strong capital investment."
                nextTreasury < -150.0 -> "Treasury deficit widens; Senate Finance demands fiscal discipline."
                nextApproval > 60.0 -> "Presidential approval climbs to ${nextApproval.roundToInt()}% ahead of legislative push."
                else -> "Quarterly economic bulletin: GDP ${String.format("%.1f", nextGdp)}%, Unemployment ${String.format("%.1f", nextUnemployment)}%."
            }
            nextGazette = prependHeadline(
                nextGazette,
                GazetteHeadline(
                    id = "econ_$nextWeek",
                    outlet = "FINANCIAL DISPATCH",
                    weekLabel = "WK $nextWeek",
                    headline = economicHeadline
                )
            )
        }

        // Telemetry point every 4 weeks
        val nextTelemetry = if (nextWeek % 4 == 0 || state.telemetryHistory.isEmpty()) {
            (state.telemetryHistory + TelemetryPoint(nextWeek, nextApproval, nextGdp, nextInflation)).takeLast(52)
        } else {
            state.telemetryHistory
        }

        // Check for Live Presidential Debate at Week 196 and Election Day at Week 208
        var nextOverlay = state.activeOverlay
        var nextSpeed = state.speed
        var debateTriggered = state.debateTriggeredForTerm
        var debateQuestions = state.debateQuestions
        var electionNight = state.electionNight

        if (nextWeek == 196 && !debateTriggered) {
            debateTriggered = true
            val tempState = state.copy(
                currentWeek = nextWeek,
                approval = nextApproval,
                gdpGrowth = nextGdp,
                inflation = nextInflation
            )
            debateQuestions = SimulationContent.buildDynamicDebate(tempState)
            nextOverlay = DeskToolOverlay.DEBATE_STAGE
            nextSpeed = SimSpeed.PAUSED
            nextGazette = prependHeadline(
                nextGazette,
                GazetteHeadline(
                    id = "debate_$nextWeek",
                    outlet = "NATIONAL BROADCAST",
                    weekLabel = "WK $nextWeek",
                    headline = "LIVE TONIGHT: Presidential Debate with Challenger Sen. Julian Thorne!",
                    isUrgent = true
                )
            )
        } else if (nextWeek == 208) {
            nextSpeed = SimSpeed.PAUSED
            nextOverlay = DeskToolOverlay.ELECTION_NIGHT
            val results = nextRegions.map { region ->
                val won = region.incumbentSupport >= 50.0
                region to won
            }
            electionNight = ElectionNightState(
                revealedCount = 0,
                incumbentEv = 0,
                challengerEv = 0,
                regionResults = results,
                finished = false,
                wonElection = results.filter { it.second }.sumOf { it.first.electoralVotes } >= 136
            )
        }

        return state.copy(
            currentWeek = nextWeek,
            speed = nextSpeed,
            approval = nextApproval,
            peakApproval = nextPeakApproval,
            treasuryBillions = nextTreasury,
            gdpGrowth = nextGdp,
            inflation = nextInflation,
            unemployment = nextUnemployment,
            stability = nextStability,
            congressSupport = nextCongress,
            politicalCapital = nextCapital,
            pendingBills = updatedBills,
            activeCrisis = nextCrisis,
            seenCrisisIds = nextSeenCrises,
            regions = nextRegions,
            gazette = nextGazette,
            telemetryHistory = nextTelemetry,
            activeOverlay = nextOverlay,
            debateTriggeredForTerm = debateTriggered,
            debateQuestions = debateQuestions,
            electionNight = electionNight
        )
    }

    fun applyBillSign(state: SimulationUiState, bill: PolicyBill): SimulationUiState {
        val nextCapital = (state.politicalCapital - bill.capitalCost).coerceAtLeast(0)
        val nextApproval = (state.approval + bill.approvalDelta).coerceIn(5.0, 96.0)
        val nextRegions = state.regions.map { region ->
            val boost = bill.regionalBoosts[region.id] ?: (bill.approvalDelta * 0.3)
            region.copy(incumbentSupport = (region.incumbentSupport + boost).coerceIn(20.0, 85.0))
        }
        return state.copy(
            politicalCapital = nextCapital,
            treasuryBillions = (state.treasuryBillions + bill.immediateTreasury).coerceIn(-5000.0, 5000.0),
            gdpGrowth = (state.gdpGrowth + bill.gdpDelta).coerceIn(-12.0, 12.0),
            inflation = (state.inflation + bill.inflationDelta).coerceIn(-2.0, 20.0),
            approval = nextApproval,
            peakApproval = max(state.peakApproval, nextApproval),
            stability = (state.stability + bill.stabilityDelta).coerceIn(5.0, 100.0),
            congressSupport = (state.congressSupport + bill.congressDelta).coerceIn(10.0, 95.0),
            billsSignedCount = state.billsSignedCount + 1,
            enactedPolicyIds = state.enactedPolicyIds + bill.id,
            pendingBills = state.pendingBills.filterNot { it.id == bill.id },
            regions = nextRegions,
            gazette = prependHeadline(
                state.gazette,
                GazetteHeadline(
                    id = "sign_${state.currentWeek}_${bill.id}",
                    outlet = "THE AURELIAN HERALD",
                    weekLabel = "WK ${state.currentWeek}",
                    headline = "SIGNED INTO LAW: ${bill.billCode} ${bill.title} receives Presidential Seal."
                )
            )
        )
    }

    fun applyBillVeto(state: SimulationUiState, bill: PolicyBill): SimulationUiState {
        val congressHit = if (bill.senateVotesFor >= 62) -3.5 else -1.5
        val fiscalBonus = if (bill.immediateTreasury < 0.0) 1.2 else -1.0
        val nextApproval = (state.approval + fiscalBonus - bill.approvalDelta * 0.25).coerceIn(5.0, 96.0)
        return state.copy(
            approval = nextApproval,
            congressSupport = (state.congressSupport + congressHit).coerceIn(10.0, 95.0),
            politicalCapital = (state.politicalCapital + 3).coerceAtMost(100),
            billsVetoedCount = state.billsVetoedCount + 1,
            pendingBills = state.pendingBills.filterNot { it.id == bill.id },
            gazette = prependHeadline(
                state.gazette,
                GazetteHeadline(
                    id = "veto_${state.currentWeek}_${bill.id}",
                    outlet = "CAPITOL WIRE",
                    weekLabel = "WK ${state.currentWeek}",
                    headline = "PRESIDENTIAL VETO: ${bill.billCode} ${bill.title} returned to Congress unsigned."
                )
            )
        )
    }

    fun applyCrisisChoice(state: SimulationUiState, option: CrisisOption): SimulationUiState {
        val stabilityDampener = if (state.advisor == ChiefAdvisor.DIPLOMAT && option.stabilityDelta < 0) 0.7 else 1.0
        val nextApproval = (state.approval + option.approvalDelta).coerceIn(5.0, 96.0)
        val nextRegions = state.regions.map { region ->
            region.copy(incumbentSupport = (region.incumbentSupport + option.approvalDelta * 0.65).coerceIn(20.0, 85.0))
        }
        return state.copy(
            politicalCapital = (state.politicalCapital - option.capitalCost).coerceAtLeast(0),
            approval = nextApproval,
            peakApproval = max(state.peakApproval, nextApproval),
            treasuryBillions = (state.treasuryBillions + option.treasuryDelta).coerceIn(-5000.0, 5000.0),
            gdpGrowth = (state.gdpGrowth + option.gdpDelta).coerceIn(-12.0, 12.0),
            inflation = (state.inflation + option.inflationDelta).coerceIn(-2.0, 20.0),
            stability = (state.stability + option.stabilityDelta * stabilityDampener).coerceIn(5.0, 100.0),
            congressSupport = (state.congressSupport + option.congressDelta).coerceIn(10.0, 95.0),
            internationalStanding = (state.internationalStanding + option.standingDelta).coerceIn(5.0, 100.0),
            crisesResolvedCount = state.crisesResolvedCount + 1,
            activeCrisis = null,
            activeOverlay = DeskToolOverlay.NONE,
            regions = nextRegions,
            gazette = prependHeadline(
                state.gazette,
                GazetteHeadline(
                    id = "resolved_${state.currentWeek}_${option.id}",
                    outlet = "WAR ROOM DISPATCH",
                    weekLabel = "WK ${state.currentWeek}",
                    headline = option.outcomeHeadline
                )
            )
        )
    }

    fun applyCampaignAction(
        state: SimulationUiState,
        regionId: String,
        action: CampaignActionType
    ): SimulationUiState {
        val strategistMult = if (state.advisor == ChiefAdvisor.STRATEGIST) 1.18 else 1.0
        val nextFunds = if (action == CampaignActionType.FUNDRAISER) {
            (state.campaignFunds + 14.0).coerceAtMost(500.0)
        } else {
            (state.campaignFunds - action.costMillions).coerceAtLeast(0.0)
        }
        val nextCapital = (state.politicalCapital - action.capitalCost).coerceAtLeast(0)
        val targetRegion = state.regions.firstOrNull { it.id == regionId }
        val nextRegions = state.regions.map { region ->
            if (region.id == regionId) {
                val boost = action.supportBoost * strategistMult
                region.copy(incumbentSupport = (region.incumbentSupport + boost).coerceIn(20.0, 85.0))
            } else {
                region
            }
        }
        val headline = if (action == CampaignActionType.FUNDRAISER) {
            "Campaign Gala in ${targetRegion?.name ?: "Capital"} adds +$14M to reelection war chest."
        } else {
            "Presidential ${action.label} surges turnout momentum in ${targetRegion?.name ?: "swing region"}."
        }
        return state.copy(
            campaignFunds = nextFunds,
            politicalCapital = nextCapital,
            regions = nextRegions,
            gazette = prependHeadline(
                state.gazette,
                GazetteHeadline(
                    id = "camp_${state.currentWeek}_${regionId}_${action.name}",
                    outlet = "CAMPAIGN TRAIL",
                    weekLabel = "WK ${state.currentWeek}",
                    headline = headline
                )
            )
        )
    }

    fun buildLegacyRecord(
        userId: String,
        state: SimulationUiState,
        outcome: String,
        electionsWonTotal: Int
    ): LegacyRecord {
        val approvalPts = (state.approval * 3.8 + state.peakApproval * 1.4).roundToInt()
        val economyPts = ((state.gdpGrowth + 3.0) * 32.0 - max(0.0, state.inflation - 2.5) * 18.0).roundToInt()
        val deliveryPts = state.billsSignedCount * 14 + state.crisesResolvedCount * 16 + electionsWonTotal * 120
        val stabilityPts = (state.stability * 1.5).roundToInt()
        val score = (approvalPts + economyPts + deliveryPts + stabilityPts).coerceIn(120, 995)

        val (grade, title) = when {
            score >= 860 -> "S" to "Architect of the Golden Era"
            score >= 740 -> "A" to "Master of Statecraft"
            score >= 610 -> "B" to "Steadfast Reformer"
            score >= 470 -> "C" to "Pragmatic Survivor"
            else -> "D" to "Turbulent Caretaker"
        }

        return LegacyRecord(
            userId = userId,
            presidentName = state.presidentName,
            party = state.party.name,
            termsServed = state.termNumber.coerceIn(1, 2),
            electionsWon = electionsWonTotal.coerceIn(0, 2),
            peakApproval = state.peakApproval,
            finalApproval = state.approval,
            finalGdpGrowth = state.gdpGrowth,
            finalInflation = state.inflation,
            billsSignedCount = state.billsSignedCount,
            crisesResolvedCount = state.crisesResolvedCount,
            legacyScore = score,
            legacyGrade = grade,
            legacyTitle = title,
            outcome = outcome
        )
    }

    fun prependHeadline(list: List<GazetteHeadline>, item: GazetteHeadline): List<GazetteHeadline> =
        (listOf(item) + list).take(24)
}
