package com.example.simulation

enum class PoliticalParty(
    val displayName: String,
    val tagline: String,
    val startingCongress: Double,
    val startingApproval: Double,
    val baseTax: Double
) {
    REFORMIST(
        displayName = "Reformist Alliance",
        tagline = "Public investment, clean energy transition, and labor protections.",
        startingCongress = 54.0,
        startingApproval = 55.0,
        baseTax = 31.0
    ),
    CENTRIST(
        displayName = "Civic Center Coalition",
        tagline = "Bipartisan dealmaking, fiscal equilibrium, and institutional trust.",
        startingCongress = 61.0,
        startingApproval = 54.0,
        baseTax = 28.0
    ),
    CONSERVATIVE(
        displayName = "Liberty & Enterprise",
        tagline = "Pro-growth deregulation, lean taxes, and hard deterrence.",
        startingCongress = 55.0,
        startingApproval = 53.0,
        baseTax = 24.0
    )
}

enum class ChiefAdvisor(
    val fullName: String,
    val roleTitle: String,
    val bonusSummary: String
) {
    ECONOMIST(
        fullName = "Dr. Marcus Sterling",
        roleTitle = "Treasury & Macro Strategist",
        bonusSummary = "+0.3% baseline GDP resilience & softer inflation shocks"
    ),
    STRATEGIST(
        fullName = "Claire Moreau",
        roleTitle = "Chief Political Whip",
        bonusSummary = "+2 Political Capital/mo & +15% campaign rally impact"
    ),
    DIPLOMAT(
        fullName = "Amb. Kenji Sato",
        roleTitle = "National Security Advisor",
        bonusSummary = "+10 International Standing & calmer crisis stability hits"
    )
}

enum class SimSpeed(val label: String, val tickIntervalMs: Long) {
    PAUSED("PAUSE", 0L),
    NORMAL_1X("1×", 1650L),
    FAST_2X("2×", 850L),
    TURBO_4X("4×", 420L)
}

enum class PolicyDomain(val label: String) {
    ECONOMY("Economy"),
    HEALTHCARE("Healthcare"),
    ENERGY("Energy"),
    DEFENSE("Defense"),
    EDUCATION("Education"),
    JUSTICE("Justice")
}

enum class DeskToolOverlay {
    NONE,
    HOTLINE_PHONE,
    INTERCOM_DIRECTOR,
    BUDGET_LEDGER,
    ELECTORAL_MAP,
    CAREER_ARCHIVE,
    DEBATE_STAGE,
    ELECTION_NIGHT
}

enum class StampAnimationState {
    IDLE,
    STAMPING_SIGN,
    STAMPED_SIGN,
    STAMPING_VETO,
    STAMPED_VETO
}

data class PolicyBill(
    val id: String,
    val billCode: String,
    val title: String,
    val domain: PolicyDomain,
    val sponsor: String,
    val summary: String,
    val senateVotesFor: Int,
    val capitalCost: Int,
    val immediateTreasury: Double,
    val monthlyTreasuryDelta: Double,
    val gdpDelta: Double,
    val inflationDelta: Double,
    val approvalDelta: Double,
    val stabilityDelta: Double,
    val congressDelta: Double,
    val regionalBoosts: Map<String, Double>
)

data class CrisisOption(
    val id: String,
    val label: String,
    val doctrine: String,
    val capitalCost: Int,
    val approvalDelta: Double,
    val treasuryDelta: Double,
    val gdpDelta: Double,
    val inflationDelta: Double,
    val stabilityDelta: Double,
    val congressDelta: Double,
    val standingDelta: Double,
    val outcomeHeadline: String
)

data class HotlineCrisis(
    val id: String,
    val callerName: String,
    val department: String,
    val urgencyCode: String,
    val title: String,
    val transcript: String,
    val options: List<CrisisOption>
)

data class ElectoralRegion(
    val id: String,
    val name: String,
    val shortCode: String,
    val electoralVotes: Int,
    val topIssue: String,
    val demographicProfile: String,
    val incumbentSupport: Double,
    val challengerName: String = "Sen. Julian Thorne"
) {
    val margin: Double get() = (incumbentSupport - (100.0 - incumbentSupport))
    val isIncumbentLeading: Boolean get() = incumbentSupport >= 50.0
    val isSwingRegion: Boolean get() = incumbentSupport in 46.5..53.5
}

enum class CampaignActionType(
    val label: String,
    val costMillions: Double,
    val capitalCost: Int,
    val supportBoost: Double,
    val description: String
) {
    AD_BLITZ(
        label = "Broadcast Ad Blitz",
        costMillions = 6.0,
        capitalCost = 0,
        supportBoost = 3.2,
        description = "Saturate regional television & digital feeds with economic record spots."
    ),
    TOWN_HALL(
        label = "Town Hall Rally",
        costMillions = 3.0,
        capitalCost = 4,
        supportBoost = 4.4,
        description = "Personal presidential appearance tackling local voter concerns head-on."
    ),
    POLICY_ADDRESS(
        label = "Executive Policy Speech",
        costMillions = 2.0,
        capitalCost = 6,
        supportBoost = 3.6,
        description = "Deliver a keynote tailored to the region's #1 issue and bolster turnout."
    ),
    FUNDRAISER(
        label = "Donor Gala",
        costMillions = 0.0,
        capitalCost = 5,
        supportBoost = -0.6,
        description = "Raise +$14M for the campaign war chest at minor populist scrutiny."
    )
}

data class DebateChoice(
    val label: String,
    val stance: String,
    val nationalSwing: Double,
    val targetRegionId: String,
    val regionalSwing: Double,
    val factCheckNote: String
)

data class DebateQuestion(
    val roundNumber: Int,
    val moderator: String,
    val prompt: String,
    val choices: List<DebateChoice>
)

data class GazetteHeadline(
    val id: String,
    val outlet: String,
    val weekLabel: String,
    val headline: String,
    val isUrgent: Boolean = false
)

data class TelemetryPoint(
    val week: Int,
    val approval: Double,
    val gdpGrowth: Double,
    val inflation: Double
)

data class ElectionNightState(
    val revealedCount: Int = 0,
    val incumbentEv: Int = 0,
    val challengerEv: Int = 0,
    val regionResults: List<Pair<ElectoralRegion, Boolean>> = emptyList(),
    val finished: Boolean = false,
    val wonElection: Boolean = false
)

data class BudgetState(
    val taxRate: Double = 28.0,
    val defense: Double = 52.0,
    val healthcare: Double = 54.0,
    val infrastructure: Double = 48.0,
    val education: Double = 50.0,
    val energy: Double = 46.0
) {
    fun toMap(): Map<String, Double> = mapOf(
        "taxRate" to taxRate,
        "defense" to defense,
        "healthcare" to healthcare,
        "infrastructure" to infrastructure,
        "education" to education,
        "energy" to energy
    )

    companion object {
        fun fromMap(map: Map<String, Double>): BudgetState = BudgetState(
            taxRate = (map["taxRate"] ?: 28.0).coerceIn(10.0, 55.0),
            defense = (map["defense"] ?: 52.0).coerceIn(0.0, 100.0),
            healthcare = (map["healthcare"] ?: 54.0).coerceIn(0.0, 100.0),
            infrastructure = (map["infrastructure"] ?: 48.0).coerceIn(0.0, 100.0),
            education = (map["education"] ?: 50.0).coerceIn(0.0, 100.0),
            energy = (map["energy"] ?: 46.0).coerceIn(0.0, 100.0)
        )
    }
}

data class FiscalProjection(
    val monthlyRevenue: Double,
    val monthlyExpenditure: Double,
    val monthlyBalance: Double
)

data class SimulationUiState(
    val initialized: Boolean = false,
    val careerId: String? = null,
    val presidentName: String = "Elena Vance",
    val party: PoliticalParty = PoliticalParty.CENTRIST,
    val advisor: ChiefAdvisor = ChiefAdvisor.ECONOMIST,
    val termNumber: Int = 1,
    val currentWeek: Int = 1,
    val speed: SimSpeed = SimSpeed.PAUSED,
    val approval: Double = 54.0,
    val treasuryBillions: Double = 120.0,
    val gdpGrowth: Double = 2.4,
    val inflation: Double = 2.6,
    val unemployment: Double = 4.5,
    val stability: Double = 72.0,
    val congressSupport: Double = 58.0,
    val internationalStanding: Double = 68.0,
    val politicalCapital: Int = 42,
    val campaignFunds: Double = 28.0,
    val peakApproval: Double = 54.0,
    val billsSignedCount: Int = 0,
    val billsVetoedCount: Int = 0,
    val crisesResolvedCount: Int = 0,
    val electionsWon: Int = 0,
    val budget: BudgetState = BudgetState(),
    val pendingBills: List<PolicyBill> = emptyList(),
    val enactedPolicyIds: Set<String> = emptySet(),
    val activeCrisis: HotlineCrisis? = null,
    val seenCrisisIds: Set<String> = emptySet(),
    val regions: List<ElectoralRegion> = emptyList(),
    val selectedRegionId: String = "north_belt",
    val gazette: List<GazetteHeadline> = emptyList(),
    val telemetryHistory: List<TelemetryPoint> = emptyList(),
    val activeOverlay: DeskToolOverlay = DeskToolOverlay.NONE,
    val stampState: StampAnimationState = StampAnimationState.IDLE,
    val lastStampedBillTitle: String = "",
    val debateTriggeredForTerm: Boolean = false,
    val currentDebateRoundIndex: Int = 0,
    val debateQuestions: List<DebateQuestion> = emptyList(),
    val lastDebateFeedback: String? = null,
    val electionNight: ElectionNightState? = null,
    val cloudSyncMessage: String? = null,
    val savingToCloud: Boolean = false,
    val errorBanner: String? = null,
    val concludedSummaryTitle: String? = null,
    val storyChapterTitle: String = "Inauguration Briefing",
    val storyChronicle: List<String> = emptyList(),
    val storyLog: List<com.example.ai.StoryTurnEntry> = emptyList(),
    val currentSpeakerName: String = "",
    val currentSpeakerRole: String = "CHIEF OF STAFF • INTERCOM",
    val currentSpokenBriefing: String = "",
    val dynamicDirectives: List<com.example.ai.StoryDirectiveOption> = emptyList(),
    val aiThinking: Boolean = false,
    val aiError: String? = null,
    val lastStoryDirectiveDraft: String? = null,
    val lastStoryTriggerEvent: String? = null
) {
    val yearInTerm: Int get() = ((currentWeek - 1) / 52) + 1
    val weekOfYear: Int get() = ((currentWeek - 1) % 52) + 1
    val weeksUntilElection: Int get() = (208 - currentWeek).coerceAtLeast(0)
    val projectedIncumbentEv: Int get() = regions.filter { it.isIncumbentLeading }.sumOf { it.electoralVotes }
    val currentDeskBill: PolicyBill? get() = pendingBills.firstOrNull()
    val dateDisplay: String
        get() {
            val months = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
            val monthIndex = (((weekOfYear - 1) * 12) / 52).coerceIn(0, 11)
            val day = (((weekOfYear - 1) % 4) * 7 + 4).coerceIn(1, 28)
            val calYear = 2027 + (termNumber - 1) * 4 + (yearInTerm - 1)
            return "${months[monthIndex]} $day, $calYear"
        }
}
