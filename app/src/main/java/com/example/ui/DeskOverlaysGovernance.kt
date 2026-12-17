package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.simulation.BudgetState
import com.example.simulation.CrisisOption
import com.example.simulation.FiscalProjection
import com.example.simulation.HotlineCrisis
import com.example.simulation.PolicyBill
import com.example.simulation.SimulationContent
import com.example.simulation.SimulationUiState
import com.example.ui.theme.StatecraftThemeTokens
import kotlin.math.roundToInt

@Composable
fun HotlineCallOverlay(
    crisis: HotlineCrisis?,
    politicalCapital: Int,
    onSelectOption: (CrisisOption) -> Unit,
    onConsultIntercom: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val ext = StatecraftThemeTokens.extended
    val wave = if (crisis != null) {
        val infinite = rememberInfiniteTransition(label = "voice_wave")
        val animated by infinite.animateFloat(
            initialValue = 0.25f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
            label = "wave_amp"
        )
        animated
    } else {
        0.5f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDE060C14))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                2.dp,
                if (crisis != null) ext.hotlineRed else MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = (if (crisis != null) ext.hotlineRed else ext.emerald).copy(alpha = 0.2f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneInTalk,
                                    contentDescription = "Secure Hotline",
                                    tint = if (crisis != null) ext.hotlineRed else ext.emerald
                                )
                            }
                        }
                        Column {
                            Text(
                                text = crisis?.urgencyCode ?: "SECURE LINE • STANDBY",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (crisis != null) ext.hotlineRed else ext.emerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = crisis?.department ?: "Executive Communications",
                                style = MaterialTheme.typography.titleMedium,
                                color = ext.parchment
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_hotline_button")) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Return to desk",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (crisis == null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "All Encrypted Channels Quiet",
                                style = MaterialTheme.typography.titleLarge,
                                color = ext.parchment
                            )
                            Text(
                                text = "Central Bank, Joint Defense, and Foreign Ministry report no immediate emergencies. Advance the desk chronometer—the red phone will ring and vibrate when a real-time crisis breaks.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Place Handset Back on Desk")
                    }
                } else {
                    // Animated encrypted audio waveform bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "LIVE: ${crisis.callerName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.weight(1f))
                        listOf(0.5f, 0.9f, 0.65f, 1.0f, 0.45f, 0.8f, 0.55f).forEachIndexed { idx, base ->
                            val factor = if (idx % 2 == 0) wave else (1.25f - wave).coerceIn(0.25f, 1f)
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height((22.dp * base * factor).coerceAtLeast(4.dp))
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(ext.hotlineRed)
                            )
                        }
                    }

                    // Archival Briefing Transcript
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.parchment,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = crisis.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ext.inkCharcoal
                            )
                            Text(
                                text = crisis.transcript,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.inkMuted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ISSUE EXECUTIVE DIRECTIVE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Available: $politicalCapital PC",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.parchment
                        )
                    }

                    crisis.options.forEach { option ->
                        val affordable = politicalCapital >= option.capitalCost
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (affordable) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else ext.hairline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = affordable) { onSelectOption(option) }
                                .testTag("crisis_option_${option.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (affordable) ext.parchment else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (option.capitalCost > 0) "-${option.capitalCost} PC" else "0 PC",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (affordable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Doctrine: ${option.doctrine}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetricPill("APP", option.approvalDelta, "%")
                                    MetricPill("TREAS", option.treasuryDelta, "B")
                                    MetricPill("GDP", option.gdpDelta, "%")
                                    MetricPill("INF", option.inflationDelta, "%", invertGood = true)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onConsultIntercom,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("hotline_consult_intercom_button")
                    ) {
                        Text(
                            text = "Or Improvise Custom Order via Live Intercom",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetAndCapitolOverlay(
    state: SimulationUiState,
    projection: FiscalProjection,
    onUpdateBudget: ((BudgetState) -> BudgetState) -> Unit,
    onDraftBill: (PolicyBill) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val ext = StatecraftThemeTokens.extended

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE0060C14))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Capitol Chamber Illustration Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_capitol_chamber_1797414150543),
                        contentDescription = "Aurelian Legislative Assembly Chamber",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x550B1622), Color(0xEC122234))
                                )
                            )
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .testTag("close_ledger_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close ledger",
                            tint = ext.parchment
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "FEDERAL FISCAL LEDGER & CAPITOL DOCKET",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "National Budget & Legislation",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.parchment
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live Macroeconomic Fiscal Summary Strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LedgerMetric(
                                label = "REVENUE/MO",
                                value = "+$${String.format("%.1f", projection.monthlyRevenue)}B",
                                color = ext.emerald
                            )
                            LedgerMetric(
                                label = "SPENDING/MO",
                                value = "-$${String.format("%.1f", projection.monthlyExpenditure)}B",
                                color = ext.amber
                            )
                            val netSign = if (projection.monthlyBalance >= 0) "+" else ""
                            LedgerMetric(
                                label = "NET BALANCE",
                                value = "$netSign$${String.format("%.1f", projection.monthlyBalance)}B",
                                color = if (projection.monthlyBalance >= 0) ext.emerald else MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Text(
                        text = "MACROECONOMIC LEVERS (LIVE LAFFER & PHILLIPS MODEL)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    BudgetSliderRow(
                        label = "Effective Tax Rate",
                        valueText = "${state.budget.taxRate.roundToInt()}%",
                        value = state.budget.taxRate.toFloat(),
                        range = 12f..50f,
                        onValueChange = { v -> onUpdateBudget { it.copy(taxRate = v.toDouble()) } }
                    )
                    BudgetSliderRow(
                        label = "Healthcare & Clinics",
                        valueText = "${state.budget.healthcare.roundToInt()}/100",
                        value = state.budget.healthcare.toFloat(),
                        range = 10f..95f,
                        onValueChange = { v -> onUpdateBudget { it.copy(healthcare = v.toDouble()) } }
                    )
                    BudgetSliderRow(
                        label = "Infrastructure & Transit",
                        valueText = "${state.budget.infrastructure.roundToInt()}/100",
                        value = state.budget.infrastructure.toFloat(),
                        range = 10f..95f,
                        onValueChange = { v -> onUpdateBudget { it.copy(infrastructure = v.toDouble()) } }
                    )
                    BudgetSliderRow(
                        label = "Education & Applied R&D",
                        valueText = "${state.budget.education.roundToInt()}/100",
                        value = state.budget.education.toFloat(),
                        range = 10f..95f,
                        onValueChange = { v -> onUpdateBudget { it.copy(education = v.toDouble()) } }
                    )
                    BudgetSliderRow(
                        label = "Clean Energy & Grid",
                        valueText = "${state.budget.energy.roundToInt()}/100",
                        value = state.budget.energy.toFloat(),
                        range = 10f..95f,
                        onValueChange = { v -> onUpdateBudget { it.copy(energy = v.toDouble()) } }
                    )
                    BudgetSliderRow(
                        label = "National Defense & Cyber",
                        valueText = "${state.budget.defense.roundToInt()}/100",
                        value = state.budget.defense.toFloat(),
                        range = 10f..95f,
                        onValueChange = { v -> onUpdateBudget { it.copy(defense = v.toDouble()) } }
                    )

                    HorizontalDivider(color = ext.hairline)

                    Text(
                        text = "CAPITOL BILL DOCKET (SEND TO DESK BLOTTER FOR STAMPING)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    SimulationContent.billCatalog.forEach { bill ->
                        val enacted = bill.id in state.enactedPolicyIds
                        val onDesk = state.pendingBills.firstOrNull()?.id == bill.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (enacted) ext.emerald.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    enacted -> ext.emerald
                                    onDesk -> MaterialTheme.colorScheme.primary
                                    else -> ext.hairline
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${bill.billCode} • ${bill.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ext.parchment
                                    )
                                    Text(
                                        text = "${bill.domain.label} • Cost ${bill.capitalCost} PC • GDP ${if (bill.gdpDelta >= 0) "+" else ""}${String.format("%.2f", bill.gdpDelta)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (enacted) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Signed into law",
                                            tint = ext.emerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "LAW",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.emerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { onDraftBill(bill) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("draft_bill_${bill.id}")
                                    ) {
                                        Text(if (onDesk) "On Desk" else "To Desk")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BudgetSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val ext = StatecraftThemeTokens.extended
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = ext.parchment)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = ext.hairline
            )
        )
    }
}

@Composable
private fun MetricPill(
    label: String,
    delta: Double,
    suffix: String,
    invertGood: Boolean = false
) {
    val ext = StatecraftThemeTokens.extended
    val isGood = if (invertGood) delta <= 0.0 else delta >= 0.0
    val tint = if (delta == 0.0) MaterialTheme.colorScheme.onSurfaceVariant else if (isGood) ext.emerald else MaterialTheme.colorScheme.error
    val sign = if (delta > 0) "+" else ""
    Text(
        text = "$label $sign${String.format("%.1f", delta)}$suffix",
        style = MaterialTheme.typography.labelSmall,
        color = tint,
        fontWeight = FontWeight.Bold
    )
}
