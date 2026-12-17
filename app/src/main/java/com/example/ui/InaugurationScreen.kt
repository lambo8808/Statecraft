package com.example.ui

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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CareerSnapshot
import com.example.data.LegacyRecord
import com.example.simulation.ChiefAdvisor
import com.example.simulation.CloudUiState
import com.example.simulation.PoliticalParty
import com.example.ui.theme.StatecraftThemeTokens
import kotlin.math.roundToInt

@Composable
fun InaugurationScreen(
    userEmail: String?,
    savedCareersState: CloudUiState<List<CareerSnapshot>>,
    legacyRecordsState: CloudUiState<List<LegacyRecord>>,
    onStartAdministration: (String, PoliticalParty, ChiefAdvisor) -> Unit,
    onResumeCareer: (CareerSnapshot) -> Unit,
    onDeleteCareer: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val ext = StatecraftThemeTokens.extended
    var presidentName by rememberSaveable { mutableStateOf("Elena Vance") }
    var selectedParty by rememberSaveable { mutableStateOf(PoliticalParty.CENTRIST) }
    var selectedAdvisor by rememberSaveable { mutableStateOf(ChiefAdvisor.ECONOMIST) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1D2E), MaterialTheme.colorScheme.background)
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Executive Header with Seal & Sign Out
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_aurelia_seal_1797414149058),
                        contentDescription = "Aurelian Seal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Column {
                        Text(
                            text = "STATECRAFT",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = userEmail ?: "Authenticated Executive",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Cloud-Saved Active Administrations Section
            when (savedCareersState) {
                is CloudUiState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Syncing cloud presidential archives...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                is CloudUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Cloud archive notice: ${savedCareersState.message}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.parchment,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is CloudUiState.Success -> {
                    val activeCareers = savedCareersState.data.filter { it.status == "ACTIVE" }
                    if (activeCareers.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "ACTIVE CLOUD ADMINISTRATIONS",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            activeCareers.forEach { career ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onResumeCareer(career) }
                                        .testTag("resume_career_${career.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Pres. ${career.presidentName}",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = ext.parchment
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "Term ${career.termNumber} • Week ${career.currentWeek}/208 • ${career.approval.roundToInt()}% Approval • GDP ${String.format("%.1f", career.gdpGrowth)}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteCareer(career.id) }) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete saved career",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = "Resume administration",
                                                    tint = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Archival Parchment Oath of Office Setup Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ext.parchment,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "NEW ADMINISTRATION DOSSIER",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.brassDark
                            )
                            Text(
                                text = stringResource(R.string.inauguration_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = ext.inkCharcoal
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Official Oath",
                            tint = ext.brassDark,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    HorizontalDivider(color = ext.paperShadow)

                    OutlinedTextField(
                        value = presidentName,
                        onValueChange = { if (it.length <= 48) presidentName = it },
                        label = { Text("President's Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ext.inkCharcoal,
                            unfocusedTextColor = ext.inkCharcoal,
                            focusedBorderColor = ext.brassDark,
                            unfocusedBorderColor = ext.inkMuted,
                            focusedLabelColor = ext.brassDark,
                            unfocusedLabelColor = ext.inkMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("president_name_input")
                    )

                    Text(
                        text = "PARTY PLATFORM",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.inkMuted
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PoliticalParty.entries.forEach { party ->
                            val selected = party == selectedParty
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.background else ext.warmPaper,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else ext.paperShadow
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedParty = party }
                                    .testTag("party_${party.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = party.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) MaterialTheme.colorScheme.primary else ext.inkCharcoal
                                        )
                                        Text(
                                            text = "Congress ${party.startingCongress.toInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) ext.parchment else ext.inkMuted
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = party.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) MaterialTheme.colorScheme.onSurfaceVariant else ext.inkMuted
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "CHIEF ADVISOR AT YOUR DESK",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.inkMuted
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChiefAdvisor.entries.forEach { advisor ->
                            val selected = advisor == selectedAdvisor
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.background else ext.warmPaper,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else ext.paperShadow
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedAdvisor = advisor }
                                    .testTag("advisor_${advisor.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${advisor.fullName} — ${advisor.roleTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else ext.inkCharcoal
                                    )
                                    Text(
                                        text = advisor.bonusSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) MaterialTheme.colorScheme.onSurfaceVariant else ext.inkMuted
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            onStartAdministration(presidentName, selectedParty, selectedAdvisor)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_presidency_button")
                    ) {
                        Text(
                            text = stringResource(R.string.inauguration_cta),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Hall of Fame Quick Preview
            if (legacyRecordsState is CloudUiState.Success && legacyRecordsState.data.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Hall of Fame",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "HALL OF FAME (${legacyRecordsState.data.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        legacyRecordsState.data.take(3).forEach { record ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Pres. ${record.presidentName} • ${record.legacyTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ext.parchment
                                    )
                                    Text(
                                        text = "${record.outcome} • Score ${record.legacyScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = record.legacyGrade,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
