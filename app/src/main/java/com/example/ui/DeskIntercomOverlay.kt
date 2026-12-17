package com.example.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.getCurrentAppCheckDebugToken
import com.example.ai.saveAppCheckDebugToken
import com.example.simulation.SimulationUiState
import com.example.ui.theme.StatecraftThemeTokens
import java.util.Locale

@Composable
fun DeskIntercomOverlay(
    state: SimulationUiState,
    isAssistantSpeaking: Boolean,
    isVoiceEnabled: Boolean,
    onSubmitDirective: (String) -> Unit,
    onRequestNextBeat: () -> Unit,
    onRetry: () -> Unit,
    onToggleVoice: () -> Unit,
    onReplayVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val ext = StatecraftThemeTokens.extended
    var customOrder by rememberSaveable { mutableStateOf("") }
    var micNotice by rememberSaveable { mutableStateOf<String?>(null) }

    // Zero-permission system voice dictation launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                customOrder = spoken
                micNotice = null
            }
        }
    }

    val wave = if (isAssistantSpeaking || state.aiThinking) {
        val infinite = rememberInfiniteTransition(label = "studio_wave")
        val animated by infinite.animateFloat(
            initialValue = 0.22f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(360, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "studio_amp"
        )
        animated
    } else {
        0.25f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6060C14))
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Brass Intercom Title + Voice Controls + Close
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
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, ext.brassBright),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = "Executive Intercom",
                                    tint = ext.brassBright
                                )
                            }
                        }
                        Column {
                            Text(
                                text = state.currentSpeakerRole.ifBlank { "CHIEF OF STAFF • LIVE INTERCOM" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.currentSpeakerName.ifBlank { state.advisor.fullName },
                                style = MaterialTheme.typography.titleLarge,
                                color = ext.parchment
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isAssistantSpeaking) {
                            IconButton(
                                onClick = onStopVoice,
                                modifier = Modifier.testTag("intercom_stop_voice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = "Stop speaking",
                                    tint = ext.hotlineRed
                                )
                            }
                        } else if (state.currentSpokenBriefing.isNotBlank()) {
                            IconButton(
                                onClick = onReplayVoice,
                                modifier = Modifier.testTag("intercom_replay_voice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Replay,
                                    contentDescription = "Replay spoken briefing",
                                    tint = ext.brassBright
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleVoice,
                            modifier = Modifier.testTag("intercom_mute_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isVoiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (isVoiceEnabled) "Mute intercom voice" else "Unmute intercom voice",
                                tint = if (isVoiceEnabled) ext.brassBright else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_intercom_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Return to executive desk",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Live Audio Waveform Strip + Story Chapter Indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "CHAPTER: ${state.storyChapterTitle.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.brassBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    listOf(0.45f, 0.9f, 0.65f, 1.0f, 0.5f, 0.85f, 0.6f).forEachIndexed { idx, base ->
                        val factor = if (idx % 2 == 0) wave else (1.22f - wave).coerceIn(0.22f, 1f)
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height((20.dp * base * factor).coerceAtLeast(4.dp))
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (isAssistantSpeaking) ext.brassBright
                                    else if (state.aiThinking) ext.emerald
                                    else ext.hairline
                                )
                        )
                    }
                }

                // Scrollable Body: Active Spoken Briefing + Dynamic Roleplay Options + Story Chronicle
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Active Crisis Alert Pill if resolving a breaking crisis via roleplay
                    val crisis = state.activeCrisis
                    if (crisis != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.hotlineRedDark.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ext.hotlineRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "ACTIVE CRISIS ON THE LINE: ${crisis.title} — Your next executive order will resolve this crisis in character!",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.parchment,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Error Card with Retry + App Check Debug Token helper (Zero mock fallback)
                    if (state.aiError != null) {
                        val context = LocalContext.current
                        val clipboard = LocalClipboardManager.current
                        val isAppCheckError = state.aiError.contains("App Check", ignoreCase = true) ||
                            state.aiError.contains("403", ignoreCase = true)
                        val debugToken = remember(state.aiError) {
                            if (isAppCheckError) getCurrentAppCheckDebugToken(context) else null
                        }
                        var copiedToken by remember(debugToken) { mutableStateOf(false) }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = state.aiError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.parchment,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = onRetry,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = ext.parchment
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("intercom_retry_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Retry")
                                    }
                                }

                                if (isAppCheckError) {
                                    if (BuildConfig.DEBUG) {
                                        var customTokenInput by rememberSaveable { mutableStateOf("") }
                                        if (debugToken != null) {
                                            Text(
                                                text = "Phone Debug Token — register in Firebase Console (gen-lang-client-0223225556) → App Check → Apps → com.aistudio.statecraft.qvxrkm → Manage debug tokens, then tap Retry:",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, ext.hairline),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = debugToken,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ext.brassBright,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString(debugToken))
                                                            copiedToken = true
                                                        },
                                                        modifier = Modifier.testTag("copy_appcheck_token_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.ContentCopy,
                                                            contentDescription = "Copy App Check debug token",
                                                            tint = if (copiedToken) ext.emerald else ext.brassBright
                                                        )
                                                    }
                                                }
                                            }
                                            if (copiedToken) {
                                                Text(
                                                    text = "Copied debug token to clipboard.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ext.emerald
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = customTokenInput,
                                                onValueChange = { customTokenInput = it },
                                                placeholder = {
                                                    Text(
                                                        "Or paste registered debug token...",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                },
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = ext.brassBright,
                                                    unfocusedBorderColor = ext.hairline,
                                                    focusedTextColor = ext.parchment,
                                                    unfocusedTextColor = ext.parchment
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("paste_appcheck_token_input")
                                            )
                                            Button(
                                                enabled = customTokenInput.isNotBlank(),
                                                onClick = {
                                                    if (saveAppCheckDebugToken(context, customTokenInput)) {
                                                        customTokenInput = ""
                                                        onRetry()
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("apply_appcheck_token_button")
                                            ) {
                                                Text("Apply")
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Release APK detected: Firebase AI Logic requires a reCAPTCHA Enterprise Android site key (recaptcha_site_key in strings.xml) for com.aistudio.statecraft.qvxrkm. In AI Studio's Preview emulator, App Check authenticates automatically.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Current Spoken Briefing Parchment Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.parchment,
                        border = BorderStroke(1.5.dp, ext.brassDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.aiThinking) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.5.dp,
                                        color = ext.brassDark
                                    )
                                    Text(
                                        text = "Patching live advisor briefing & advancing the Republic's storyline...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.inkCharcoal,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else if (state.currentSpokenBriefing.isNotBlank()) {
                                Text(
                                    text = state.storyChapterTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ext.inkCharcoal
                                )
                                Text(
                                    text = "\"${state.currentSpokenBriefing}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.inkMuted
                                )
                            } else {
                                Text(
                                    text = "Intercom Ready",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ext.inkCharcoal
                                )
                                Text(
                                    text = "Request a live spoken briefing or give any presidential directive below to shape the Republic's evolving story.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.inkMuted
                                )
                            }
                        }
                    }

                    // Dynamic Situational Roleplay Options (Generated Fresh for This Story Beat!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SITUATIONAL OPTIONS FOR THIS CHAPTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (!state.aiThinking) {
                            OutlinedButton(
                                onClick = onRequestNextBeat,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("intercom_new_beat_button")
                            ) {
                                Text(
                                    text = "New Briefing",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.brassBright
                                )
                            }
                        }
                    }

                    state.dynamicDirectives.forEachIndexed { idx, option ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !state.aiThinking) {
                                    onSubmitDirective(option.directivePrompt)
                                }
                                .testTag("dynamic_directive_$idx")
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.parchment,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = option.riskTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.brassBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = option.directivePrompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Ongoing Storyline Log / Transcript
                    if (state.storyLog.size > 1) {
                        HorizontalDivider(color = ext.hairline)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "UNFOLDING ADMINISTRATION STORYLINE (${state.storyLog.size} BEATS)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        state.storyLog.dropLast(1).asReversed().take(5).forEach { entry ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${entry.weekLabel} • ${entry.chapterTitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.brassBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!entry.playerOrder.isNullOrBlank()) {
                                        Text(
                                            text = "Your Order: \"${entry.playerOrder}\"",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.emerald
                                        )
                                    }
                                    Text(
                                        text = "${entry.speakerName}: ${entry.spokenBriefing}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Freeform Presidential Directive Bar (Type OR Dictate Anything!)
                HorizontalDivider(color = ext.hairline)

                if (micNotice != null) {
                    Text(
                        text = micNotice!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.amber
                    )
                }

                Text(
                    text = "OR INVENT YOUR OWN EXECUTIVE ORDER (ROLEPLAY ANYTHING)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customOrder,
                        onValueChange = { customOrder = it },
                        placeholder = {
                            Text(
                                "e.g., Summon union leaders & offer a tax deal...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        enabled = !state.aiThinking,
                        singleLine = false,
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ext.brassBright,
                            unfocusedBorderColor = ext.hairline,
                            focusedTextColor = ext.parchment,
                            unfocusedTextColor = ext.parchment
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("roleplay_directive_input")
                    )

                    // Zero-permission voice dictation button
                    IconButton(
                        enabled = !state.aiThinking,
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your presidential directive")
                            }
                            try {
                                speechLauncher.launch(intent)
                            } catch (_: ActivityNotFoundException) {
                                micNotice = "Voice dictation isn't installed on this device — type your order directly."
                            }
                        },
                        modifier = Modifier.testTag("roleplay_mic_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Dictate executive order by voice",
                            tint = ext.brassBright
                        )
                    }

                    Button(
                        enabled = !state.aiThinking && customOrder.isNotBlank(),
                        onClick = {
                            val order = customOrder.trim()
                            if (order.isNotEmpty()) {
                                customOrder = ""
                                micNotice = null
                                onSubmitDirective(order)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("send_roleplay_directive_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Issue executive order",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
