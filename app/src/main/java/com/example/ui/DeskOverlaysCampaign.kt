package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CareerSnapshot
import com.example.data.LegacyRecord
import com.example.simulation.CampaignActionType
import com.example.simulation.CloudUiState
import com.example.simulation.DebateChoice
import com.example.simulation.ElectoralRegion
import com.example.simulation.SimulationUiState
import com.example.simulation.TelemetryPoint
import com.example.ui.theme.StatecraftThemeTokens
import kotlin.math.roundToInt

@Composable
fun ElectoralWarMapOverlay(
    state: SimulationUiState,
    onSelectRegion: (String) -> Unit,
    onRunCampaign: (String, CampaignActionType) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val ext = StatecraftThemeTokens.extended
    val selectedRegion = state.regions.firstOrNull { it.id == state.selectedRegionId } ?: state.regions.firstOrNull()
    val projectedEv = state.projectedIncumbentEv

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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "REPUBLIC OF AURELIA • 270 ELECTORAL VOTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Electoral War Map & Campaign",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.parchment
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_map_button")) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close electoral map",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Live Electoral Vote Projection Meter (136 to Win)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pres. ${state.presidentName}: $projectedEv EV",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.incumbentBlue
                            )
                            Text(
                                text = "136 TO WIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Thorne: ${270 - projectedEv} EV",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (projectedEv / 270f).coerceIn(0f, 1f) },
                            color = ext.incumbentBlue,
                            trackColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "War Chest: $${String.format("%.0f", state.campaignFunds)}M",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.emerald
                            )
                            Text(
                                text = "Election in ${state.weeksUntilElection} weeks",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Interactive 6-Region Tactical Grid Map on Archival Parchment
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.parchment,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "TAP A REGION TO TARGET CAMPAIGN OPERATIONS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.brassDark,
                            fontWeight = FontWeight.Bold
                        )
                        val rows = state.regions.chunked(2)
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { region ->
                                    RegionMapTile(
                                        region = region,
                                        selected = region.id == selectedRegion?.id,
                                        onClick = { onSelectRegion(region.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected Region Command Panel
                if (selectedRegion != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${selectedRegion.name} (${selectedRegion.electoralVotes} EV)",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ext.parchment
                                    )
                                    Text(
                                        text = "${selectedRegion.demographicProfile} • Top Issue: ${selectedRegion.topIssue}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${selectedRegion.incumbentSupport.roundToInt()}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (selectedRegion.isIncumbentLeading) ext.emerald else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            HorizontalDivider(color = ext.hairline)

                            CampaignActionType.entries.forEach { action ->
                                val canAfford = (action == CampaignActionType.FUNDRAISER || state.campaignFunds >= action.costMillions) &&
                                    state.politicalCapital >= action.capitalCost
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (canAfford) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else ext.hairline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = canAfford) {
                                            onRunCampaign(selectedRegion.id, action)
                                        }
                                        .testTag("campaign_action_${action.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = action.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (canAfford) ext.parchment else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = action.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            val costText = if (action == CampaignActionType.FUNDRAISER) {
                                                "+$14M"
                                            } else {
                                                "-$${action.costMillions.toInt()}M"
                                            }
                                            Text(
                                                text = costText,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (action == CampaignActionType.FUNDRAISER) ext.emerald else MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (action.capitalCost > 0) {
                                                Text(
                                                    text = "-${action.capitalCost} PC",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Approval & GDP Polling Telemetry Chart
                if (state.telemetryHistory.size >= 2) {
                    TelemetryChartCard(history = state.telemetryHistory)
                }
            }
        }
    }
}

@Composable
private fun RegionMapTile(
    region: ElectoralRegion,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    val fill = when {
        region.isSwingRegion -> Color(0xFFC59B27)
        region.isIncumbentLeading -> ext.incumbentBlue
        else -> MaterialTheme.colorScheme.error
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = fill.copy(alpha = if (selected) 1f else 0.84f),
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) ext.inkCharcoal else Color.White.copy(alpha = 0.25f)
        ),
        modifier = modifier
            .height(78.dp)
            .clickable(onClick = onClick)
            .testTag("region_tile_${region.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = region.shortCode,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.parchment,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${region.electoralVotes} EV",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.parchment
                )
            }
            Text(
                text = region.name,
                style = MaterialTheme.typography.titleSmall,
                color = ext.parchment,
                maxLines = 1
            )
            Text(
                text = "${region.incumbentSupport.roundToInt()}% ${if (region.isSwingRegion) "TOSS-UP" else if (region.isIncumbentLeading) "LEADING" else "TRAILING"}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.parchment.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
fun TelemetryChartCard(history: List<TelemetryPoint>) {
    val ext = StatecraftThemeTokens.extended
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "APPROVAL TREND (TERM TELEMETRY)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Gold: Approval %  •  Green: 50% Line",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val pad = 8.dp.toPx()
                val w = size.width - pad * 2
                val h = size.height - pad * 2
                // 50% benchmark line
                val midY = pad + h * 0.5f
                drawLine(
                    color = ext.emerald.copy(alpha = 0.45f),
                    start = Offset(pad, midY),
                    end = Offset(size.width - pad, midY),
                    strokeWidth = 1.5.dp.toPx()
                )
                if (history.size >= 2) {
                    val path = Path()
                    history.forEachIndexed { i, pt ->
                        val x = pad + (i.toFloat() / (history.size - 1)) * w
                        val normY = (1.0 - (pt.approval.coerceIn(0.0, 100.0) / 100.0)).toFloat()
                        val y = pad + normY * h
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = ext.brassBright,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
fun PresidentialDebateOverlay(
    state: SimulationUiState,
    onAnswerRound: (DebateChoice) -> Unit
) {
    val ext = StatecraftThemeTokens.extended
    val question = state.debateQuestions.getOrNull(state.currentDebateRoundIndex) ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE8050B12))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .widthIn(max = 640.dp)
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ext.hotlineRed.copy(alpha = 0.22f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Live Debate",
                                tint = ext.hotlineRed
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "LIVE NATIONAL DEBATE • ROUND ${question.roundNumber} OF ${state.debateQuestions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.hotlineRed,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = question.moderator,
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.parchment
                        )
                    }
                }

                if (state.lastDebateFeedback != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.emerald.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ext.emerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.lastDebateFeedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.parchment,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.parchment,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.inkCharcoal,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                question.choices.forEachIndexed { idx, choice ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAnswerRound(choice) }
                            .testTag("debate_choice_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = choice.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.parchment
                            )
                            Text(
                                text = "Strategy: ${choice.stance}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ElectionNightOverlay(
    state: SimulationUiState,
    onFinalize: () -> Unit
) {
    val ext = StatecraftThemeTokens.extended
    val night = state.electionNight ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE050B12))
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "AURELIAN ELECTION NIGHT BROADCAST",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = when {
                        !night.finished -> "Counting Regional Ballots..."
                        night.wonElection -> "PROJECTED WINNER: PRES. ${state.presidentName.uppercase()}"
                        else -> "CHALLENGER SEN. THORNE PROJECTED WINNER"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (!night.finished) ext.parchment else if (night.wonElection) ext.emerald else MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${night.incumbentEv}",
                            style = MaterialTheme.typography.displayLarge,
                            color = ext.incumbentBlue
                        )
                        Text(
                            text = "PRES. ${state.presidentName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.parchment
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${night.challengerEv}",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "SEN. THORNE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.parchment
                        )
                    }
                }

                HorizontalDivider(color = ext.hairline)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    night.regionResults.forEachIndexed { idx, (region, won) ->
                        val called = idx < night.revealedCount
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (!called) MaterialTheme.colorScheme.background else if (won) ext.incumbentBlue.copy(alpha = 0.22f) else MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
                            border = BorderStroke(
                                1.dp,
                                if (!called) ext.hairline else if (won) ext.incumbentBlue else MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${region.name} (${region.electoralVotes} EV)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.parchment
                                )
                                Text(
                                    text = when {
                                        !called -> "POLLS CLOSING..."
                                        won -> "CALLED: INCUMBENT (${region.incumbentSupport.roundToInt()}%)"
                                        else -> "CALLED: CHALLENGER (${(100.0 - region.incumbentSupport).roundToInt()}%)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (!called) MaterialTheme.colorScheme.onSurfaceVariant else if (won) ext.emerald else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (night.finished) {
                    Button(
                        onClick = onFinalize,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("finalize_election_button")
                    ) {
                        Text(
                            text = if (night.wonElection && state.termNumber == 1) {
                                "Take Second Term Oath of Office"
                            } else {
                                "Archive Presidential Legacy in Hall of Fame"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CareerVaultOverlay(
    state: SimulationUiState,
    userEmail: String?,
    savedCareersState: CloudUiState<List<CareerSnapshot>>,
    legacyRecordsState: CloudUiState<List<LegacyRecord>>,
    onManualSave: () -> Unit,
    onResumeCareer: (CareerSnapshot) -> Unit,
    onDeleteCareer: (String) -> Unit,
    onDeleteLegacy: (String) -> Unit,
    onNewAdministration: () -> Unit,
    onSignOut: () -> Unit,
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = userEmail ?: "CLOUD EXECUTIVE VAULT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.hall_of_fame_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = ext.parchment
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_vault_button")) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close archive vault",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.concludedSummaryTitle != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Latest Legacy Archived: ${state.concludedSummaryTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Quick Actions: Save to Cloud & New Administration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onManualSave,
                        enabled = !state.savingToCloud,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("vault_cloud_save_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.savingToCloud) "Saving..." else "Save Cloud")
                    }
                    OutlinedButton(
                        onClick = onNewAdministration,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("vault_new_career_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("New Term", color = ext.parchment)
                    }
                }

                if (state.telemetryHistory.size >= 2) {
                    TelemetryChartCard(history = state.telemetryHistory)
                }

                // Hall of Fame Cloud Records
                Text(
                    text = "HALL OF FAME ARCHIVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                when (legacyRecordsState) {
                    is CloudUiState.Loading -> Text(
                        "Loading Hall of Fame...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    is CloudUiState.Error -> Text(
                        legacyRecordsState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    is CloudUiState.Success -> {
                        if (legacyRecordsState.data.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(R.string.empty_hall_of_fame),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            legacyRecordsState.data.forEach { rec ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = rec.legacyGrade,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Pres. ${rec.presidentName} — ${rec.legacyTitle}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ext.parchment
                                            )
                                            Text(
                                                text = "${rec.outcome} • Score ${rec.legacyScore}/1000",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Peak App ${rec.peakApproval.roundToInt()}% • ${rec.billsSignedCount} Laws • ${rec.crisesResolvedCount} Crises",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteLegacy(rec.id) }) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete legacy record",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Cloud Save Slots
                if (savedCareersState is CloudUiState.Success) {
                    val active = savedCareersState.data.filter { it.status == "ACTIVE" }
                    if (active.isNotEmpty()) {
                        HorizontalDivider(color = ext.hairline)
                        Text(
                            text = "CLOUD SAVE SLOTS (${active.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        active.forEach { slot ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Pres. ${slot.presidentName} (Term ${slot.termNumber}, Wk ${slot.currentWeek})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ext.parchment
                                        )
                                        Text(
                                            text = "${slot.approval.roundToInt()}% Approval • $${slot.treasuryBillions.roundToInt()}B Treasury",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onResumeCareer(slot) }) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Load career slot",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCareer(slot.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete career slot",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = ext.hairline)

                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("vault_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.sign_out), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
