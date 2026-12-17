package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CareerSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val presidentName: String = "President Vance",
    val party: String = "CENTRIST",
    val advisor: String = "ECONOMIST",
    val status: String = "ACTIVE",
    val termNumber: Int = 1,
    val currentWeek: Int = 1,
    val approval: Double = 54.0,
    val treasuryBillions: Double = 120.0,
    val gdpGrowth: Double = 2.4,
    val inflation: Double = 2.6,
    val unemployment: Double = 4.5,
    val stability: Double = 72.0,
    val congressSupport: Double = 56.0,
    val internationalStanding: Double = 68.0,
    val politicalCapital: Int = 40,
    val campaignFunds: Double = 25.0,
    val peakApproval: Double = 54.0,
    val billsSignedCount: Int = 0,
    val billsVetoedCount: Int = 0,
    val crisesResolvedCount: Int = 0,
    val electionsWon: Int = 0,
    val activePolicyIds: List<String> = emptyList(),
    val regionSupport: Map<String, Double> = defaultRegionSupportMap(),
    val budgetRates: Map<String, Double> = defaultBudgetRatesMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "presidentName" to presidentName.trim().take(60).ifEmpty { "President Vance" },
        "party" to sanitizeParty(party),
        "advisor" to sanitizeAdvisor(advisor),
        "status" to "ACTIVE",
        "termNumber" to termNumber.coerceIn(1, 2),
        "currentWeek" to currentWeek.coerceIn(1, 208),
        "approval" to approval.coerceIn(0.0, 100.0),
        "treasuryBillions" to treasuryBillions.coerceIn(-5000.0, 5000.0),
        "gdpGrowth" to gdpGrowth.coerceIn(-15.0, 15.0),
        "inflation" to inflation.coerceIn(-5.0, 25.0),
        "unemployment" to unemployment.coerceIn(1.0, 30.0),
        "stability" to stability.coerceIn(0.0, 100.0),
        "congressSupport" to congressSupport.coerceIn(0.0, 100.0),
        "internationalStanding" to internationalStanding.coerceIn(0.0, 100.0),
        "politicalCapital" to politicalCapital.coerceIn(0, 100),
        "campaignFunds" to campaignFunds.coerceIn(0.0, 500.0),
        "peakApproval" to peakApproval.coerceIn(0.0, 100.0),
        "billsSignedCount" to billsSignedCount.coerceIn(0, 500),
        "billsVetoedCount" to billsVetoedCount.coerceIn(0, 500),
        "crisesResolvedCount" to crisesResolvedCount.coerceIn(0, 500),
        "electionsWon" to electionsWon.coerceIn(0, 2),
        "activePolicyIds" to activePolicyIds.take(30).map { it.take(64) },
        "regionSupport" to normalizeRegionSupport(regionSupport),
        "budgetRates" to normalizeBudgetRates(budgetRates),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toCheckpointUpdateMap(conclude: Boolean = false): Map<String, Any> = buildMap {
        if (conclude) {
            put("status", "CONCLUDED")
        }
        put("termNumber", termNumber.coerceIn(1, 2))
        put("currentWeek", currentWeek.coerceIn(1, 208))
        put("approval", approval.coerceIn(0.0, 100.0))
        put("treasuryBillions", treasuryBillions.coerceIn(-5000.0, 5000.0))
        put("gdpGrowth", gdpGrowth.coerceIn(-15.0, 15.0))
        put("inflation", inflation.coerceIn(-5.0, 25.0))
        put("unemployment", unemployment.coerceIn(1.0, 30.0))
        put("stability", stability.coerceIn(0.0, 100.0))
        put("congressSupport", congressSupport.coerceIn(0.0, 100.0))
        put("internationalStanding", internationalStanding.coerceIn(0.0, 100.0))
        put("politicalCapital", politicalCapital.coerceIn(0, 100))
        put("campaignFunds", campaignFunds.coerceIn(0.0, 500.0))
        put("peakApproval", peakApproval.coerceIn(0.0, 100.0))
        put("billsSignedCount", billsSignedCount.coerceIn(0, 500))
        put("billsVetoedCount", billsVetoedCount.coerceIn(0, 500))
        put("crisesResolvedCount", crisesResolvedCount.coerceIn(0, 500))
        put("electionsWon", electionsWon.coerceIn(0, 2))
        put("activePolicyIds", activePolicyIds.take(30).map { it.take(64) })
        put("regionSupport", normalizeRegionSupport(regionSupport))
        put("budgetRates", normalizeBudgetRates(budgetRates))
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class LegacyRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val presidentName: String = "",
    val party: String = "CENTRIST",
    val termsServed: Int = 1,
    val electionsWon: Int = 0,
    val peakApproval: Double = 50.0,
    val finalApproval: Double = 50.0,
    val finalGdpGrowth: Double = 2.0,
    val finalInflation: Double = 2.5,
    val billsSignedCount: Int = 0,
    val crisesResolvedCount: Int = 0,
    val legacyScore: Int = 500,
    val legacyGrade: String = "B",
    val legacyTitle: String = "The Pragmatist",
    val outcome: String = "Completed Term",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "presidentName" to presidentName.trim().take(60).ifEmpty { "President Vance" },
        "party" to sanitizeParty(party),
        "termsServed" to termsServed.coerceIn(1, 2),
        "electionsWon" to electionsWon.coerceIn(0, 2),
        "peakApproval" to peakApproval.coerceIn(0.0, 100.0),
        "finalApproval" to finalApproval.coerceIn(0.0, 100.0),
        "finalGdpGrowth" to finalGdpGrowth.coerceIn(-15.0, 15.0),
        "finalInflation" to finalInflation.coerceIn(-5.0, 25.0),
        "billsSignedCount" to billsSignedCount.coerceIn(0, 500),
        "crisesResolvedCount" to crisesResolvedCount.coerceIn(0, 500),
        "legacyScore" to legacyScore.coerceIn(0, 1000),
        "legacyGrade" to sanitizeGrade(legacyGrade),
        "legacyTitle" to legacyTitle.trim().take(80).ifEmpty { "Head of State" },
        "outcome" to outcome.trim().take(80).ifEmpty { "Completed Term" },
        "createdAt" to FieldValue.serverTimestamp()
    )
}

fun defaultRegionSupportMap(): Map<String, Double> = mapOf(
    "north_belt" to 51.0,
    "capital_metro" to 56.0,
    "heartland" to 49.0,
    "sunbelt_coast" to 52.0,
    "mountain_west" to 48.0,
    "southern_ports" to 51.0
)

fun defaultBudgetRatesMap(): Map<String, Double> = mapOf(
    "taxRate" to 28.0,
    "defense" to 52.0,
    "healthcare" to 54.0,
    "infrastructure" to 48.0,
    "education" to 50.0,
    "energy" to 46.0
)

fun normalizeRegionSupport(raw: Map<String, Double>): Map<String, Double> = mapOf(
    "north_belt" to (raw["north_belt"] ?: 50.0).coerceIn(0.0, 100.0),
    "capital_metro" to (raw["capital_metro"] ?: 50.0).coerceIn(0.0, 100.0),
    "heartland" to (raw["heartland"] ?: 50.0).coerceIn(0.0, 100.0),
    "sunbelt_coast" to (raw["sunbelt_coast"] ?: 50.0).coerceIn(0.0, 100.0),
    "mountain_west" to (raw["mountain_west"] ?: 50.0).coerceIn(0.0, 100.0),
    "southern_ports" to (raw["southern_ports"] ?: 50.0).coerceIn(0.0, 100.0)
)

fun normalizeBudgetRates(raw: Map<String, Double>): Map<String, Double> = mapOf(
    "taxRate" to (raw["taxRate"] ?: 28.0).coerceIn(10.0, 55.0),
    "defense" to (raw["defense"] ?: 50.0).coerceIn(0.0, 100.0),
    "healthcare" to (raw["healthcare"] ?: 50.0).coerceIn(0.0, 100.0),
    "infrastructure" to (raw["infrastructure"] ?: 50.0).coerceIn(0.0, 100.0),
    "education" to (raw["education"] ?: 50.0).coerceIn(0.0, 100.0),
    "energy" to (raw["energy"] ?: 50.0).coerceIn(0.0, 100.0)
)

private fun sanitizeParty(raw: String): String =
    if (raw in setOf("REFORMIST", "CENTRIST", "CONSERVATIVE")) raw else "CENTRIST"

private fun sanitizeAdvisor(raw: String): String =
    if (raw in setOf("ECONOMIST", "STRATEGIST", "DIPLOMAT")) raw else "ECONOMIST"

private fun sanitizeGrade(raw: String): String =
    if (raw in setOf("S", "A", "B", "C", "D")) raw else "B"
