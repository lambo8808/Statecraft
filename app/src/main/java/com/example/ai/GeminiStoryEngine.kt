package com.example.ai

import android.util.Log
import com.example.simulation.PolicyBill
import com.example.simulation.PolicyDomain
import com.example.simulation.SimulationUiState
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiStoryEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class StoryDirectiveOption(
    val label: String,
    val directivePrompt: String,
    val riskTag: String
)

data class StoryTurnEntry(
    val id: String,
    val weekLabel: String,
    val playerOrder: String?,
    val speakerName: String,
    val speakerRole: String,
    val chapterTitle: String,
    val spokenBriefing: String,
    val pressHeadline: String
)

data class StoryTurnResult(
    val speakerName: String,
    val speakerRole: String,
    val chapterTitle: String,
    val spokenBriefing: String,
    val storySummaryUpdate: String,
    val pressHeadline: String,
    val approvalDelta: Double,
    val treasuryDelta: Double,
    val gdpDelta: Double,
    val inflationDelta: Double,
    val stabilityDelta: Double,
    val congressDelta: Double,
    val standingDelta: Double,
    val campaignFundsDelta: Double,
    val targetRegionId: String,
    val targetRegionSwing: Double,
    val suggestedDirectives: List<StoryDirectiveOption>,
    val generatedBill: PolicyBill?
)

class GeminiStoryEngine {

    private val systemPrompt = content {
        text(
            """
            You are the living Political Director & Chief of Staff inside STATECRAFT, a realistic modern presidential simulator set in the fictional Republic of Aurelia (6 regions: capital_metro, north_belt, heartland, sunbelt_coast, mountain_west, southern_ports; 270 electoral votes).
            ROLEPLAY RULES:
            - Speak directly to the President in crisp, realistic, grounded West Wing / Situation Room dialogue (2-4 vivid spoken sentences with zero markdown formatting so it sounds natural when spoken aloud via Text-to-Speech).
            - Build a continuous, realistic, evolving storyline around EVERY decision the President takes — including custom freeform directives, stamped or vetoed bills, fiscal policy, inflation/GDP shifts, and the approaching election against Sen. Julian Thorne.
            - Never repeat canned scenarios. Create genuine political intrigue, cabinet pushback, market reactions, union negotiations, foreign diplomacy, and regional consequences.
            - Always propose 3 distinct, creative, situational next moves in `suggestedDirectives` tailored to THIS exact moment in the ongoing story (not generic templates), while knowing the President can also give any custom order.
            - When the storyline naturally leads to legislation or a major policy package, populate `optionalNewBill` so a physical bill is placed on the President's leather desk blotter to stamp SIGNED or VETOED!
            - Keep all numeric deltas realistic and proportional to the action taken. Keep PG-13 grounded civic realism.
            """.trimIndent()
        )
    }

    private val storyTurnSchema = Schema.obj(
        properties = mapOf(
            "speakerName" to Schema.string(description = "Name of the advisor, minister, general, or envoy speaking on the desk intercom"),
            "speakerRole" to Schema.string(description = "Short uppercase office label, e.g. CHIEF OF STAFF • INTERCOM"),
            "chapterTitle" to Schema.string(description = "Short dramatic chapter title for this unfolding storyline beat"),
            "spokenBriefing" to Schema.string(description = "2-4 natural spoken sentences addressed directly to the President, plain prose with no markdown"),
            "storySummaryUpdate" to Schema.string(description = "One concise chronicle sentence recording this story development in ongoing memory"),
            "pressHeadline" to Schema.string(description = "Breaking headline for The Aurelian Herald reacting to this development"),
            "approvalDelta" to Schema.double(description = "Approval change between -8.0 and 8.0"),
            "treasuryDelta" to Schema.double(description = "Treasury change in billions between -45.0 and 45.0"),
            "gdpDelta" to Schema.double(description = "GDP growth change between -1.2 and 1.2"),
            "inflationDelta" to Schema.double(description = "Inflation change between -1.2 and 1.2"),
            "stabilityDelta" to Schema.double(description = "Stability change between -8.0 and 8.0"),
            "congressDelta" to Schema.double(description = "Congress support change between -8.0 and 8.0"),
            "standingDelta" to Schema.double(description = "International standing change between -8.0 and 8.0"),
            "campaignFundsDelta" to Schema.double(description = "Campaign war chest change in millions between -15.0 and 20.0"),
            "targetRegionId" to Schema.enumeration(
                values = listOf("capital_metro", "north_belt", "heartland", "sunbelt_coast", "mountain_west", "southern_ports"),
                description = "Primary Aurelian region affected by this story turn"
            ),
            "targetRegionSwing" to Schema.double(description = "Polling shift in targetRegionId between -6.0 and 6.0"),
            "suggestedDirectives" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Short 3-6 word strategic action title"),
                        "directivePrompt" to Schema.string(description = "Concrete 1-sentence presidential order to execute if tapped"),
                        "riskTag" to Schema.string(description = "Short 2-4 word strategic trade-off tag, e.g. Bold • Fiscal Risk")
                    )
                ),
                description = "Exactly 3 dynamic situational options tailored to this exact storyline"
            ),
            "optionalNewBill" to Schema.obj(
                properties = mapOf(
                    "billCode" to Schema.string(description = "Bill code like H.R. 912 or S. 441"),
                    "title" to Schema.string(description = "Realistic legislative bill title"),
                    "domain" to Schema.enumeration(
                        values = listOf("ECONOMY", "HEALTHCARE", "ENERGY", "DEFENSE", "EDUCATION", "JUSTICE"),
                        description = "Policy domain"
                    ),
                    "sponsor" to Schema.string(description = "Congressional sponsor name & committee"),
                    "summary" to Schema.string(description = "1-2 sentence bill summary for the parchment sheet on the desk"),
                    "senateVotesFor" to Schema.integer(description = "Projected Senate votes in favor (42 to 76)"),
                    "capitalCost" to Schema.integer(description = "Political capital cost (5 to 14)"),
                    "immediateTreasury" to Schema.double(description = "Immediate treasury impact in billions (-30.0 to 30.0)"),
                    "gdpDelta" to Schema.double(description = "GDP impact (-0.6 to 0.8)"),
                    "inflationDelta" to Schema.double(description = "Inflation impact (-0.6 to 0.6)"),
                    "approvalDelta" to Schema.double(description = "Approval impact (-3.0 to 5.0)")
                ),
                description = "Optional newly drafted Congressional bill placed on the President's desk blotter when the story calls for legislation",
                nullable = true
            )
        ),
        optionalProperties = listOf("optionalNewBill")
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = storyTurnSchema
        maxOutputTokens = 8192
        temperature = 0.85f
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL; LOW gives crisp latency & high narrative quality
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary gemini-4-hydrogen timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary gemini-4-hydrogen transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun advanceStoryline(
        state: SimulationUiState,
        playerDirective: String?,
        recentTriggerEvent: String?
    ): StoryTurnResult {
        val storyMemory = state.storyChronicle.takeLast(8).joinToString("\n") { "- $it" }
            .ifBlank { "- Newly inaugurated administration; first week behind the Resolute Desk." }
        val regionalSummary = state.regions.joinToString(", ") {
            "${it.id}=${String.format("%.1f", it.incumbentSupport)}% (${it.electoralVotes}EV)"
        }
        val activeBillInfo = state.currentDeskBill?.let { "${it.billCode} ${it.title}" } ?: "None"
        val activeCrisisInfo = state.activeCrisis?.let { "${it.title} (${it.department})" } ?: "None"

        val prompt = buildString {
            appendLine("=== LIVE STATE OF THE REPUBLIC OF AURELIA ===")
            appendLine("President: ${state.presidentName} (${state.party.displayName})")
            appendLine("Chief Advisor: ${state.advisor.fullName} (${state.advisor.roleTitle})")
            appendLine("Calendar: ${state.dateDisplay} | Term ${state.termNumber}, Week ${state.currentWeek}/208 (${state.weeksUntilElection} weeks to Election Day)")
            appendLine("National Indicators: Approval=${String.format("%.1f", state.approval)}%, Treasury=$${String.format("%.1f", state.treasuryBillions)}B, GDP=${String.format("%.2f", state.gdpGrowth)}%, Inflation=${String.format("%.2f", state.inflation)}%, Unemployment=${String.format("%.1f", state.unemployment)}%, Stability=${String.format("%.0f", state.stability)}%, Congress=${String.format("%.0f", state.congressSupport)}%, Standing=${String.format("%.0f", state.internationalStanding)}%, PoliticalCapital=${state.politicalCapital}, WarChest=$${String.format("%.0f", state.campaignFunds)}M")
            appendLine("Projected Electoral Votes: ${state.projectedIncumbentEv}/270 (136 to win) | Regions: $regionalSummary")
            appendLine("Current Bill on Blotter: $activeBillInfo | Bills Signed: ${state.billsSignedCount} | Vetoed: ${state.billsVetoedCount}")
            appendLine("Active Hotline Crisis: $activeCrisisInfo")
            appendLine()
            appendLine("=== ONGOING STORYLINE CHRONICLE ===")
            appendLine(storyMemory)
            appendLine()
            if (!recentTriggerEvent.isNullOrBlank()) {
                appendLine("=== RECENT DESK ACTION ===")
                appendLine(recentTriggerEvent)
                appendLine()
            }
            if (!playerDirective.isNullOrBlank()) {
                appendLine("=== PRESIDENT'S DIRECT ORDER ===")
                appendLine("\"$playerDirective\"")
                appendLine("Roleplay the immediate realistic consequences of this exact order on the nation, Congress, markets, allies, and the ongoing storyline, then advance to the next dramatic beat with 3 fresh situational directives.")
            } else {
                appendLine("=== REQUEST ===")
                appendLine("Speak directly to the President over the desk intercom as ${state.advisor.fullName} (or patch in a key minister/envoy). Advance the ongoing narrative arc organically based on current indicators and recent events, and offer 3 fresh roleplay directives (plus a custom bill on the desk blotter if legislation fits this chapter).")
            }
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty story response.")
        }

        return parseStoryTurnJson(jsonText, state.currentWeek)
    }

    private fun parseStoryTurnJson(rawJson: String, currentWeek: Int): StoryTurnResult {
        val obj = JSONObject(rawJson)

        val directivesArray = obj.optJSONArray("suggestedDirectives")
        val directives = buildList {
            if (directivesArray != null) {
                for (i in 0 until directivesArray.length()) {
                    val item = directivesArray.optJSONObject(i) ?: continue
                    val label = item.optString("label").trim()
                    val prompt = item.optString("directivePrompt").trim()
                    val risk = item.optString("riskTag").trim()
                    if (label.isNotBlank() && prompt.isNotBlank()) {
                        add(
                            StoryDirectiveOption(
                                label = label,
                                directivePrompt = prompt,
                                riskTag = risk.ifBlank { "Executive Option" }
                            )
                        )
                    }
                }
            }
        }.take(3)

        val billJson = obj.optJSONObject("optionalNewBill")
        val generatedBill = if (billJson != null && billJson.optString("title").isNotBlank()) {
            val domainStr = billJson.optString("domain", "ECONOMY").uppercase()
            val domain = PolicyDomain.entries.firstOrNull { it.name == domainStr } ?: PolicyDomain.ECONOMY
            val regionId = obj.optString("targetRegionId", "capital_metro")
            val approvalImpact = billJson.safeDouble("approvalDelta", 2.0).coerceIn(-3.0, 5.0)
            val immediateTreas = billJson.safeDouble("immediateTreasury", -10.0).coerceIn(-30.0, 30.0)
            PolicyBill(
                id = "ai_bill_${currentWeek}_${System.currentTimeMillis() % 10000}",
                billCode = billJson.optString("billCode", "H.R. ${900 + currentWeek}").take(16),
                title = billJson.optString("title").take(80),
                domain = domain,
                sponsor = billJson.optString("sponsor", "Bipartisan Working Group").take(50),
                summary = billJson.optString("summary", "Drafted in direct response to executive policy developments.").take(240),
                senateVotesFor = billJson.optInt("senateVotesFor", 56).coerceIn(42, 76),
                capitalCost = billJson.optInt("capitalCost", 8).coerceIn(4, 14),
                immediateTreasury = immediateTreas,
                monthlyTreasuryDelta = (immediateTreas / 18.0).coerceIn(-2.0, 2.0),
                gdpDelta = billJson.safeDouble("gdpDelta", 0.25).coerceIn(-0.6, 0.8),
                inflationDelta = billJson.safeDouble("inflationDelta", -0.1).coerceIn(-0.6, 0.6),
                approvalDelta = approvalImpact,
                stabilityDelta = 1.8,
                congressDelta = 1.5,
                regionalBoosts = mapOf(regionId to (approvalImpact * 0.9).coerceIn(-3.5, 4.5))
            )
        } else {
            null
        }

        val validRegions = setOf("capital_metro", "north_belt", "heartland", "sunbelt_coast", "mountain_west", "southern_ports")
        val targetRegion = obj.optString("targetRegionId", "capital_metro").let {
            if (it in validRegions) it else "capital_metro"
        }

        return StoryTurnResult(
            speakerName = obj.optString("speakerName", "Chief of Staff").ifBlank { "Chief of Staff" },
            speakerRole = obj.optString("speakerRole", "WEST WING INTERCOM").ifBlank { "WEST WING INTERCOM" },
            chapterTitle = obj.optString("chapterTitle", "Executive Briefing").ifBlank { "Executive Briefing" },
            spokenBriefing = obj.optString("spokenBriefing", "").trim(),
            storySummaryUpdate = obj.optString("storySummaryUpdate", "").trim(),
            pressHeadline = obj.optString("pressHeadline", "West Wing convenes emergency policy briefing.").trim(),
            approvalDelta = obj.safeDouble("approvalDelta", 0.0).coerceIn(-8.0, 8.0),
            treasuryDelta = obj.safeDouble("treasuryDelta", 0.0).coerceIn(-45.0, 45.0),
            gdpDelta = obj.safeDouble("gdpDelta", 0.0).coerceIn(-1.2, 1.2),
            inflationDelta = obj.safeDouble("inflationDelta", 0.0).coerceIn(-1.2, 1.2),
            stabilityDelta = obj.safeDouble("stabilityDelta", 0.0).coerceIn(-8.0, 8.0),
            congressDelta = obj.safeDouble("congressDelta", 0.0).coerceIn(-8.0, 8.0),
            standingDelta = obj.safeDouble("standingDelta", 0.0).coerceIn(-8.0, 8.0),
            campaignFundsDelta = obj.safeDouble("campaignFundsDelta", 0.0).coerceIn(-15.0, 20.0),
            targetRegionId = targetRegion,
            targetRegionSwing = obj.safeDouble("targetRegionSwing", 0.0).coerceIn(-6.0, 6.0),
            suggestedDirectives = directives,
            generatedBill = generatedBill
        )
    }

    private fun JSONObject.safeDouble(key: String, fallback: Double): Double {
        val raw = optDouble(key, fallback)
        return if (raw.isNaN() || raw.isInfinite()) fallback else raw
    }
}
