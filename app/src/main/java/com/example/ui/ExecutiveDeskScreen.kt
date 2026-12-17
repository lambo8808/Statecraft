package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CareerSnapshot
import com.example.data.LegacyRecord
import com.example.simulation.CampaignActionType
import com.example.simulation.CloudUiState
import com.example.simulation.CrisisOption
import com.example.simulation.DebateChoice
import com.example.simulation.DeskToolOverlay
import com.example.simulation.PolicyBill
import com.example.simulation.SimSpeed
import com.example.simulation.SimulationEngine
import com.example.simulation.SimulationUiState
import com.example.simulation.StampAnimationState
import com.example.ui.theme.StatecraftThemeTokens
import kotlin.math.roundToInt

@Composable
fun ExecutiveDeskScreen(
    state: SimulationUiState,
    savedCareersState: CloudUiState<List<CareerSnapshot>>,
    legacyRecordsState: CloudUiState<List<LegacyRecord>>,
    userEmail: String?,
    isAssistantSpeaking: Boolean,
    isVoiceEnabled: Boolean,
    onSetSpeed: (SimSpeed) -> Unit,
    onOpenOverlay: (DeskToolOverlay) -> Unit,
    onCloseOverlay: () -> Unit,
    onStampBill: (Boolean) -> Unit,
    onDraftBill: (PolicyBill) -> Unit,
    onResolveCrisis: (CrisisOption) -> Unit,
    onConsultIntercomOnCrisis: () -> Unit,
    onSubmitStoryDirective: (String) -> Unit,
    onRequestNewBriefing: () -> Unit,
    onRetryStoryBriefing: () -> Unit,
    onToggleVoice: () -> Unit,
    onReplayVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onUpdateBudget: ((com.example.simulation.BudgetState) -> com.example.simulation.BudgetState) -> Unit,
    onSelectRegion: (String) -> Unit,
    onRunCampaign: (String, CampaignActionType) -> Unit,
    onAnswerDebate: (DebateChoice) -> Unit,
    onFinalizeElection: () -> Unit,
    onManualSave: () -> Unit,
    onResumeCareer: (CareerSnapshot) -> Unit,
    onDeleteCareer: (String) -> Unit,
    onDeleteLegacy: (String) -> Unit,
    onNewAdministration: () -> Unit,
    onClearNotices: () -> Unit,
    onSignOut: () -> Unit
) {
    val ext = StatecraftThemeTokens.extended
    val projection = remember(state.budget, state.gdpGrowth, state.enactedPolicyIds) {
        SimulationEngine.calculateFiscalProjection(state.budget, state.gdpGrowth, state.enactedPolicyIds)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Rich overhead mahogany presidential desk backdrop
        Image(
            painter = painterResource(id = R.drawable.img_mahogany_desk_bg_1797414149669),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle editorial vignette for razor-sharp foreground contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD808111B),
                            Color(0x9A11151B),
                            Color(0xDC08111B)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. TOP EXECUTIVE CHRONOMETER & SPEED TELEGRAPH BAR
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ThreeDBrassChronometer(week = state.currentWeek, speed = state.speed)
                            Column {
                                Text(
                                    text = state.dateDisplay,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ext.parchment,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "PRES. ${state.presidentName.uppercase()} • T${state.termNumber} WK ${state.currentWeek}/208",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Cloud Save & Archive Vault Button
                        IconButton(
                            onClick = onManualSave,
                            modifier = Modifier.testTag("quick_cloud_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudUpload,
                                contentDescription = "Save administration to cloud",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Tactile Brass Speed Control Switches (48dp height!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SimSpeed.entries.forEach { spd ->
                            val active = state.speed == spd
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) ext.brassBright else ext.hairline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { onSetSpeed(spd) }
                                    .testTag("speed_${spd.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = spd.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else ext.parchment,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. LIVE BREAKING NEWS WIRE TICKER
            val latestHeadline = state.gazette.firstOrNull()
            if (latestHeadline != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.activeCrisis != null) {
                        ext.hotlineRedDark.copy(alpha = 0.88f)
                    } else {
                        MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (state.activeCrisis != null) ext.hotlineRed else ext.hairline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (state.activeCrisis != null) onOpenOverlay(DeskToolOverlay.HOTLINE_PHONE)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (state.activeCrisis != null) Icons.Filled.NotificationsActive else Icons.Filled.Newspaper,
                            contentDescription = "Wire ticker",
                            tint = if (state.activeCrisis != null) ext.parchment else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${latestHeadline.outlet}: ${latestHeadline.headline}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.parchment,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Transient Sync / Error Notice Banner
            val bannerText = state.errorBanner ?: state.cloudSyncMessage
            if (bannerText != null) {
                val isError = state.errorBanner != null
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.22f) else ext.emerald.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (isError) MaterialTheme.colorScheme.error else ext.emerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClearNotices() }
                ) {
                    Text(
                        text = "$bannerText (tap to dismiss)",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.parchment,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // 3. BRASS INSTRUMENT TELEMETRY GAUGES (5 Key National Indicators + Political Capital)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrassGaugeChip(
                    label = "APPROVAL",
                    value = "${state.approval.roundToInt()}%",
                    accent = if (state.approval >= 50.0) ext.emerald else MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                BrassGaugeChip(
                    label = "TREASURY",
                    value = "$${state.treasuryBillions.roundToInt()}B",
                    accent = if (state.treasuryBillions >= 0.0) ext.emerald else MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                BrassGaugeChip(
                    label = "GDP",
                    value = "${String.format("%.1f", state.gdpGrowth)}%",
                    accent = if (state.gdpGrowth >= 1.5) ext.emerald else ext.amber,
                    modifier = Modifier.weight(1f)
                )
                BrassGaugeChip(
                    label = "INFL.",
                    value = "${String.format("%.1f", state.inflation)}%",
                    accent = if (state.inflation <= 3.2) ext.emerald else MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                BrassGaugeChip(
                    label = "CAPITAL",
                    value = "${state.politicalCapital} PC",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            // 3.5. 3D BRASS EXECUTIVE DESK INTERCOM (LIVE SPOKEN ADVISOR & LIVING STORYLINE)
            ThreeDBrassIntercomBox(
                speakerName = state.currentSpeakerName.ifBlank { state.advisor.fullName },
                speakerRole = state.currentSpeakerRole,
                chapterTitle = state.storyChapterTitle,
                briefingPreview = state.currentSpokenBriefing,
                isThinking = state.aiThinking,
                isSpeaking = isAssistantSpeaking,
                voiceEnabled = isVoiceEnabled,
                aiError = state.aiError,
                onOpenIntercom = { onOpenOverlay(DeskToolOverlay.INTERCOM_DIRECTOR) },
                onToggleVoice = onToggleVoice,
                onRetry = onRetryStoryBriefing
            )

            // 4. CENTER 3D EXECUTIVE LEATHER BLOTTER WITH PARCHMENT BILL & PHYSICAL STAMP
            DeskLeatherBlotterSection(
                state = state,
                onStampBill = onStampBill,
                onOpenLedger = { onOpenOverlay(DeskToolOverlay.BUDGET_LEDGER) }
            )

            // 5. DIRECT 3D DESK TOOLS GRID (Hotline Phone + Folded Electoral War Map)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThreeDHotlinePhone(
                    isRinging = state.activeCrisis != null,
                    crisisLabel = state.activeCrisis?.title,
                    onClick = { onOpenOverlay(DeskToolOverlay.HOTLINE_PHONE) },
                    modifier = Modifier.weight(1f)
                )
                ThreeDElectoralDeskMap(
                    regions = state.regions,
                    projectedEv = state.projectedIncumbentEv,
                    weeksLeft = state.weeksUntilElection,
                    onClick = { onOpenOverlay(DeskToolOverlay.ELECTORAL_MAP) },
                    modifier = Modifier.weight(1f)
                )
            }

            // 6. LOWER DESK TOOLS ROW (Federal Budget Ledger Book + Cloud Career Vault)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThreeDBudgetLedgerBook(
                    monthlyBalance = projection.monthlyBalance,
                    enactedCount = state.billsSignedCount,
                    onClick = { onOpenOverlay(DeskToolOverlay.BUDGET_LEDGER) },
                    modifier = Modifier.weight(1f)
                )

                // Brass Archive & Hall of Fame Case on the Desk
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp)
                        .clickable { onOpenOverlay(DeskToolOverlay.CAREER_ARCHIVE) }
                        .testTag("desk_career_vault")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Presidential Vault",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ARCHIVE VAULT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Legacy & Cloud",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.parchment
                        )
                        Text(
                            text = "Congress ${state.congressSupport.roundToInt()}% • Stability ${state.stability.roundToInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 7. RECENT PRESS GAZETTE DISPATCHES ON DESK EDGE
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "EXECUTIVE PRESS GAZETTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    state.gazette.take(4).forEachIndexed { idx, item ->
                        if (idx > 0) HorizontalDivider(color = ext.hairline.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = item.weekLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.headline,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.parchment,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }

        // ACTIVE 3D DESK TOOL OVERLAYS
        when (state.activeOverlay) {
            DeskToolOverlay.NONE -> Unit
            DeskToolOverlay.HOTLINE_PHONE -> HotlineCallOverlay(
                crisis = state.activeCrisis,
                politicalCapital = state.politicalCapital,
                onSelectOption = onResolveCrisis,
                onConsultIntercom = onConsultIntercomOnCrisis,
                onDismiss = onCloseOverlay
            )
            DeskToolOverlay.INTERCOM_DIRECTOR -> DeskIntercomOverlay(
                state = state,
                isAssistantSpeaking = isAssistantSpeaking,
                isVoiceEnabled = isVoiceEnabled,
                onSubmitDirective = onSubmitStoryDirective,
                onRequestNextBeat = onRequestNewBriefing,
                onRetry = onRetryStoryBriefing,
                onToggleVoice = onToggleVoice,
                onReplayVoice = onReplayVoice,
                onStopVoice = onStopVoice,
                onDismiss = onCloseOverlay
            )
            DeskToolOverlay.BUDGET_LEDGER -> BudgetAndCapitolOverlay(
                state = state,
                projection = projection,
                onUpdateBudget = onUpdateBudget,
                onDraftBill = onDraftBill,
                onDismiss = onCloseOverlay
            )
            DeskToolOverlay.ELECTORAL_MAP -> ElectoralWarMapOverlay(
                state = state,
                onSelectRegion = onSelectRegion,
                onRunCampaign = onRunCampaign,
                onDismiss = onCloseOverlay
            )
            DeskToolOverlay.DEBATE_STAGE -> PresidentialDebateOverlay(
                state = state,
                onAnswerRound = onAnswerDebate
            )
            DeskToolOverlay.ELECTION_NIGHT -> ElectionNightOverlay(
                state = state,
                onFinalize = onFinalizeElection
            )
            DeskToolOverlay.CAREER_ARCHIVE -> CareerVaultOverlay(
                state = state,
                userEmail = userEmail,
                savedCareersState = savedCareersState,
                legacyRecordsState = legacyRecordsState,
                onManualSave = onManualSave,
                onResumeCareer = {
                    onResumeCareer(it)
                    onCloseOverlay()
                },
                onDeleteCareer = onDeleteCareer,
                onDeleteLegacy = onDeleteLegacy,
                onNewAdministration = onNewAdministration,
                onSignOut = onSignOut,
                onDismiss = onCloseOverlay
            )
        }
    }
}

@Composable
private fun BrassGaugeChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, ext.hairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ext.onNavyMuted,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DeskLeatherBlotterSection(
    state: SimulationUiState,
    onStampBill: (Boolean) -> Unit,
    onOpenLedger: () -> Unit
) {
    val ext = StatecraftThemeTokens.extended
    val bill = state.currentDeskBill
    val isStampedSign = state.stampState == StampAnimationState.STAMPED_SIGN
    val isStampedVeto = state.stampState == StampAnimationState.STAMPED_VETO
    val isStamping = state.stampState == StampAnimationState.STAMPING_SIGN || state.stampState == StampAnimationState.STAMPING_VETO
    val blotterPressY by animateFloatAsState(
        targetValue = if (isStamping) 4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "blotter_press"
    )

    // Gold-tooled Navy Leather Blotter Frame
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ext.leatherBlotter,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (blotterPressY > 0.05f) {
                    Modifier.graphicsLayer { translationY = blotterPressY }
                } else {
                    Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = "Resolute Desk Blotter",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "DESK BLOTTER • BILLS (${state.pendingBills.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${state.billsSignedCount} Signed",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.emerald,
                    maxLines = 1,
                    softWrap = false
                )
            }

            // Physical Archival Parchment Bill Sheet resting on the leather blotter
            if (bill != null) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Subtle underlying stacked sheet shadow for 3D paper depth
                    if (state.pendingBills.size > 1) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.paperShadow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, start = 5.dp, end = 5.dp)
                                .height(168.dp)
                        ) {}
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.parchment,
                        border = BorderStroke(1.dp, ext.brassDark.copy(alpha = 0.55f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("desk_active_bill_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.background
                                ) {
                                    Text(
                                        text = "${bill.billCode} • ${bill.domain.label.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Senate ${bill.senateVotesFor}/100 YES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.inkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = bill.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = ext.inkCharcoal
                            )

                            Text(
                                text = bill.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.inkMuted,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Senate Whip Tally Bar
                            LinearProgressIndicator(
                                progress = { (bill.senateVotesFor / 100f).coerceIn(0f, 1f) },
                                color = ext.emeraldStamp,
                                trackColor = ext.paperShadow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )

                            // Projected Fiscal & Political Impact Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val treasInt = bill.immediateTreasury.toInt()
                                val treasLabel = if (treasInt >= 0) "+$${treasInt}B" else "-$${kotlin.math.abs(treasInt)}B"
                                BillImpactBadge(
                                    text = treasLabel,
                                    positive = bill.immediateTreasury >= 0
                                )
                                BillImpactBadge(
                                    text = "GDP ${if (bill.gdpDelta >= 0) "+" else ""}${String.format("%.2f", bill.gdpDelta)}%",
                                    positive = bill.gdpDelta >= 0
                                )
                                BillImpactBadge(
                                    text = "APP ${if (bill.approvalDelta >= 0) "+" else ""}${String.format("%.1f", bill.approvalDelta)}%",
                                    positive = bill.approvalDelta >= 0
                                )
                                BillImpactBadge(
                                    text = "INF ${if (bill.inflationDelta >= 0) "+" else ""}${String.format("%.2f", bill.inflationDelta)}%",
                                    positive = bill.inflationDelta <= 0
                                )
                            }
                        }
                    }

                    // WET-INK ANIMATED PRESIDENTIAL STAMP IMPRINT RIGHT ON THE PARCHMENT!
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isStampedSign || isStampedVeto,
                        enter = scaleIn(initialScale = 1.65f, animationSpec = spring(dampingRatio = 0.55f)) + fadeIn(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        val stampColor = if (isStampedSign) ext.emeraldStamp else ext.hotlineRed
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = stampColor.copy(alpha = 0.14f),
                            border = BorderStroke(3.dp, stampColor),
                            modifier = Modifier.rotate(-11f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isStampedSign) "SIGNED INTO LAW" else "VETOED",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = stampColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "PRESIDENTIAL SEAL • ${state.dateDisplay}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = stampColor
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLedger)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Desk Blotter Clear",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.parchment
                        )
                        Text(
                            text = "Tap the Federal Ledger to draft new Congressional legislation onto your desk, or advance the chronometer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3D Wooden & Brass Presidential Stamp + Twin Ink Pads
            ThreeDPresidentialStampBar(
                stampState = state.stampState,
                hasBill = bill != null,
                canAffordSign = bill != null && state.politicalCapital >= bill.capitalCost,
                signCapitalCost = bill?.capitalCost ?: 0,
                onSignClick = { onStampBill(true) },
                onVetoClick = { onStampBill(false) }
            )
        }
    }
}

@Composable
private fun BillImpactBadge(
    text: String,
    positive: Boolean
) {
    val ext = StatecraftThemeTokens.extended
    val tint = if (positive) ext.emeraldStamp else ext.hotlineRedDark
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = tint.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}
