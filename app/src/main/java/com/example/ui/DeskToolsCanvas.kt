package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.simulation.ElectoralRegion
import com.example.simulation.SimSpeed
import com.example.simulation.StampAnimationState
import com.example.ui.theme.StatecraftThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D-shaded physical Red Crisis Hotline Phone sitting directly on the Presidential Desk.
 * Vibrates, tilts in 3D, and pulses crimson sonar arcs when an urgent crisis is ringing.
 */
@Composable
fun ThreeDHotlinePhone(
    isRinging: Boolean,
    crisisLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    val handsetTilt: Float
    val pulseRadius: Float
    if (isRinging) {
        val infinite = rememberInfiniteTransition(label = "phone_ring")
        val rattleAngle by infinite.animateFloat(
            initialValue = -5.5f,
            targetValue = 5.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(95, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "rattle"
        )
        val pulse by infinite.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(950, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse"
        )
        handsetTilt = rattleAngle
        pulseRadius = pulse
    } else {
        handsetTilt = 0f
        pulseRadius = 0f
    }
    val handsetLift = if (isRinging) -5f else 0f

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF170D0F).copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (isRinging) 2.dp else 1.dp,
            color = if (isRinging) ext.hotlineRed else ext.hairline
        ),
        shadowElevation = if (isRinging) 4.dp else 2.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = if (isRinging) "Red Hotline Phone ringing: $crisisLabel" else "Red Crisis Hotline Phone standby"
            }
            .testTag("desk_hotline_phone")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.58f

                    // Ringing crimson radar waves
                    if (isRinging) {
                        val maxR = size.minDimension * 0.56f
                        drawCircle(
                            color = ext.hotlineRed.copy(alpha = (1f - pulseRadius) * 0.55f),
                            radius = maxR * pulseRadius,
                            center = Offset(cx, cy - 8f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // 3D Desk Drop Shadow under phone base
                    drawOval(
                        color = Color.Black.copy(alpha = 0.55f),
                        topLeft = Offset(cx - 46.dp.toPx(), cy + 12.dp.toPx()),
                        size = Size(92.dp.toPx(), 18.dp.toPx())
                    )

                    // 3D Trapezoid Phone Base (lower darker bevel)
                    val basePath = Path().apply {
                        moveTo(cx - 38.dp.toPx(), cy + 18.dp.toPx())
                        lineTo(cx + 38.dp.toPx(), cy + 18.dp.toPx())
                        lineTo(cx + 30.dp.toPx(), cy - 8.dp.toPx())
                        lineTo(cx - 30.dp.toPx(), cy - 8.dp.toPx())
                        close()
                    }
                    drawPath(
                        path = basePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(ext.hotlineRed, ext.hotlineRedDark, Color(0xFF560F0F))
                        )
                    )
                    // Specular top edge highlight on base
                    drawLine(
                        color = Color.White.copy(alpha = 0.35f),
                        start = Offset(cx - 28.dp.toPx(), cy - 7.dp.toPx()),
                        end = Offset(cx + 28.dp.toPx(), cy - 7.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Brass Rotary / Secure Keypad Dial on Front Face
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFF3E2B0), ext.brassDark),
                            center = Offset(cx - 3.dp.toPx(), cy + 3.dp.toPx())
                        ),
                        radius = 10.dp.toPx(),
                        center = Offset(cx, cy + 5.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFF1A1412),
                        radius = 4.dp.toPx(),
                        center = Offset(cx, cy + 5.dp.toPx())
                    )

                    // Brass Cradle Prongs
                    drawRoundRect(
                        color = ext.brassBright,
                        topLeft = Offset(cx - 19.dp.toPx(), cy - 14.dp.toPx()),
                        size = Size(5.dp.toPx(), 9.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                    drawRoundRect(
                        color = ext.brassBright,
                        topLeft = Offset(cx + 14.dp.toPx(), cy - 14.dp.toPx()),
                        size = Size(5.dp.toPx(), 9.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )

                    // Status LED indicator
                    drawCircle(
                        color = if (isRinging) Color(0xFFFF5252) else Color(0xFF2D6A4F),
                        radius = 3.5.dp.toPx(),
                        center = Offset(cx + 23.dp.toPx(), cy + 8.dp.toPx())
                    )
                }

                // 3D Sculpted Handset (vibrates independently above the cradle only when ringing!)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isRinging) {
                                Modifier.graphicsLayer {
                                    rotationZ = handsetTilt
                                    translationY = handsetLift
                                }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    val cx = size.width / 2f
                    val hy = size.height * 0.34f
                    val handsetW = 76.dp.toPx()

                    // Handset arch bar
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFF6666), ext.hotlineRed, ext.hotlineRedDark)
                        ),
                        topLeft = Offset(cx - handsetW / 2f + 10.dp.toPx(), hy - 7.dp.toPx()),
                        size = Size(handsetW - 20.dp.toPx(), 12.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    // Left earpiece cup
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFF6E6E), ext.hotlineRed, Color(0xFF681212))
                        ),
                        topLeft = Offset(cx - handsetW / 2f, hy - 5.dp.toPx()),
                        size = Size(19.dp.toPx(), 17.dp.toPx()),
                        cornerRadius = CornerRadius(7.dp.toPx())
                    )
                    // Right mouthpiece cup
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFF6E6E), ext.hotlineRed, Color(0xFF681212))
                        ),
                        topLeft = Offset(cx + handsetW / 2f - 19.dp.toPx(), hy - 5.dp.toPx()),
                        size = Size(19.dp.toPx(), 17.dp.toPx()),
                        cornerRadius = CornerRadius(7.dp.toPx())
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isRinging) "HOTLINE RINGING" else "SECURE HOTLINE",
                style = MaterialTheme.typography.labelSmall,
                color = if (isRinging) ext.hotlineRed else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = crisisLabel ?: "Lines Clear • Tap to Inspect",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 3D Sculpted Wooden & Brass Presidential Stamp with Emerald SIGN & Crimson VETO ink pads.
 * Physically slams downward in 3D when stamping a bill on the desk blotter!
 */
@Composable
fun ThreeDPresidentialStampBar(
    stampState: StampAnimationState,
    hasBill: Boolean,
    canAffordSign: Boolean,
    signCapitalCost: Int,
    onSignClick: () -> Unit,
    onVetoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    val isStamping = stampState == StampAnimationState.STAMPING_SIGN || stampState == StampAnimationState.STAMPING_VETO
    val stampDepth by animateFloatAsState(
        targetValue = if (isStamping) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "stamp_slam"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // SIGN INK PAD BUTTON
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (hasBill && canAffordSign) ext.emeraldStamp else Color(0xFF1D332B),
            border = BorderStroke(
                1.5.dp,
                if (hasBill && canAffordSign) ext.emerald else ext.hairline
            ),
            shadowElevation = 6.dp,
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .clickable(enabled = hasBill && stampState == StampAnimationState.IDLE, onClick = onSignClick)
                .testTag("stamp_sign_button")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "STAMP: SIGN LAW",
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.parchment,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasBill) "-$signCapitalCost Political Capital" else "Inbox Clear",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.parchment.copy(alpha = 0.8f)
                )
            }
        }

        // 3D Sculpted Brass & Mahogany Handle Visualizer
        Box(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    translationY = -10f * stampDepth
                    scaleX = 1f - 0.14f * stampDepth
                    scaleY = 1f - 0.18f * stampDepth
                    rotationX = 24f * stampDepth
                    cameraDistance = 12f * density
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                // Desk shadow beneath brass die
                drawOval(
                    color = Color.Black.copy(alpha = 0.5f),
                    topLeft = Offset(cx - 22.dp.toPx(), size.height - 13.dp.toPx()),
                    size = Size(44.dp.toPx(), 10.dp.toPx())
                )
                // Brass stamp base plate
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ext.brassDark, ext.brassBright, ext.brassDark)
                    ),
                    topLeft = Offset(cx - 20.dp.toPx(), size.height - 20.dp.toPx()),
                    size = Size(40.dp.toPx(), 11.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                // Turned mahogany neck
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ext.mahoganyDark, Color(0xFF7B4128), ext.mahoganyDark)
                    ),
                    topLeft = Offset(cx - 6.dp.toPx(), size.height - 34.dp.toPx()),
                    size = Size(12.dp.toPx(), 16.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                // Turned wooden sphere knob
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF9E5A3B), ext.mahoganyRich, ext.mahoganyDark),
                        center = Offset(cx - 4.dp.toPx(), 14.dp.toPx())
                    ),
                    radius = 12.dp.toPx(),
                    center = Offset(cx, 17.dp.toPx())
                )
                // Gold top pin on knob
                drawCircle(
                    color = ext.brassBright,
                    radius = 3.dp.toPx(),
                    center = Offset(cx, 11.dp.toPx())
                )
            }
        }

        // VETO INK PAD BUTTON
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (hasBill) ext.hotlineRedDark else Color(0xFF2B181A),
            border = BorderStroke(
                1.5.dp,
                if (hasBill) MaterialTheme.colorScheme.error else ext.hairline
            ),
            shadowElevation = 6.dp,
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .clickable(enabled = hasBill && stampState == StampAnimationState.IDLE, onClick = onVetoClick)
                .testTag("stamp_veto_button")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "STAMP: VETO",
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.parchment,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasBill) "+3 Capital • Return Bill" else "Inbox Clear",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.parchment.copy(alpha = 0.8f)
                )
            }
        }
    }
}

/**
 * 3D Brass Desk Chronometer dial with sweeping hand driven by real-time speed.
 */
@Composable
fun ThreeDBrassChronometer(
    week: Int,
    speed: SimSpeed,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    val angleRad = ((week % 52) / 52f) * 2f * PI.toFloat() - (PI.toFloat() / 2f)

    Box(
        modifier = modifier.size(44.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f

            // Outer brass bezel
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(ext.brassBright, ext.brassDark, ext.brassBright)
                ),
                radius = r,
                center = center
            )
            // Clock face
            drawCircle(
                color = Color(0xFF0A1420),
                radius = r * 0.82f,
                center = center
            )
            // 12 tick marks
            for (i in 0 until 12) {
                val a = (i * 30.0) * PI / 180.0
                val inner = r * 0.64f
                val outer = r * 0.78f
                drawLine(
                    color = ext.brassBright.copy(alpha = if (i % 3 == 0) 0.9f else 0.45f),
                    start = Offset(center.x + (inner * cos(a)).toFloat(), center.y + (inner * sin(a)).toFloat()),
                    end = Offset(center.x + (outer * cos(a)).toFloat(), center.y + (outer * sin(a)).toFloat()),
                    strokeWidth = if (i % 3 == 0) 1.8.dp.toPx() else 1.dp.toPx()
                )
            }
            // Sweeping term hand
            val handLen = r * 0.62f
            drawLine(
                color = if (speed == SimSpeed.PAUSED) Color(0xFF7D92AA) else ext.brassBright,
                start = center,
                end = Offset(center.x + handLen * cos(angleRad), center.y + handLen * sin(angleRad)),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = ext.brassBright,
                radius = 2.5.dp.toPx(),
                center = center
            )
        }
    }
}

/**
 * Folded Parchment Electoral Map sitting directly on the desk right side with colored pins.
 */
@Composable
fun ThreeDElectoralDeskMap(
    regions: List<ElectoralRegion>,
    projectedEv: Int,
    weeksLeft: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.warmPaper,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        shadowElevation = 2.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Electoral War Map: $projectedEv of 270 Electoral Votes" }
            .testTag("desk_electoral_map")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WAR MAP",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.brassDark,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$projectedEv/270 EV",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (projectedEv >= 136) ext.emeraldStamp else ext.hotlineRedDark,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))

            // Mini 6-territory folded map preview with brass pushpins
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
            ) {
                val cols = 3
                val rows = 2
                val pad = 4.dp.toPx()
                val cellW = (size.width - pad * (cols + 1)) / cols
                val cellH = (size.height - pad * (rows + 1)) / rows

                regions.take(6).forEachIndexed { idx, region ->
                    val c = idx % cols
                    val r = idx / cols
                    val left = pad + c * (cellW + pad)
                    val top = pad + r * (cellH + pad)
                    val fill = when {
                        region.isSwingRegion -> Color(0xFFD4AF37)
                        region.isIncumbentLeading -> ext.incumbentBlue
                        else -> ext.hotlineRed
                    }
                    drawRoundRect(
                        color = fill.copy(alpha = 0.85f),
                        topLeft = Offset(left, top),
                        size = Size(cellW, cellH),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    // 3D Map Pushpin head + tiny shadow
                    val pinX = left + cellW * 0.72f
                    val pinY = top + cellH * 0.38f
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.35f),
                        radius = 3.5.dp.toPx(),
                        center = Offset(pinX + 1.5.dp.toPx(), pinY + 2.dp.toPx())
                    )
                    drawCircle(
                        color = ext.parchment,
                        radius = 3.2.dp.toPx(),
                        center = Offset(pinX, pinY)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Election in $weeksLeft wks • Tap Map",
                style = MaterialTheme.typography.labelSmall,
                color = ext.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Gold-embossed navy leather Federal Budget & Capitol Ledger sitting on the desk.
 */
@Composable
fun ThreeDBudgetLedgerBook(
    monthlyBalance: Double,
    enactedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    val isSurplus = monthlyBalance >= 0.0

    Surface(
        shape = RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp, topStart = 4.dp, bottomStart = 4.dp),
        color = ext.leatherBlotter,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Federal Budget and Capitol Ledger" }
            .testTag("desk_budget_ledger")
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Leather book spine with gold ribbing
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(110.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = Color(0xFF091422))
                    listOf(0.2f, 0.5f, 0.8f).forEach { frac ->
                        drawLine(
                            color = ext.brassBright,
                            start = Offset(0f, size.height * frac),
                            end = Offset(size.width, size.height * frac),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "FEDERAL LEDGER",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Budget & Bills",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.parchment
                )
                val sign = if (isSurplus) "+" else ""
                Text(
                    text = "$sign$${String.format("%.1f", monthlyBalance)}B / mo",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSurplus) ext.emerald else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$enactedCount laws enacted • Tap to Open",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 3D Mahogany & Brass Executive Desk Intercom driven by the live Gemini 4 Political Director.
 * Speaks briefings aloud via TextToSpeech and displays live VU-meter audio bars when speaking.
 */
@Composable
fun ThreeDBrassIntercomBox(
    speakerName: String,
    speakerRole: String,
    chapterTitle: String,
    briefingPreview: String,
    isThinking: Boolean,
    isSpeaking: Boolean,
    voiceEnabled: Boolean,
    aiError: String?,
    onOpenIntercom: () -> Unit,
    onToggleVoice: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = StatecraftThemeTokens.extended
    val vuPhase = if (isSpeaking || isThinking) {
        val infinite = rememberInfiniteTransition(label = "intercom_vu")
        val anim by infinite.animateFloat(
            initialValue = 0.2f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (isSpeaking) 320 else 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "vu_phase"
        )
        anim
    } else {
        0.18f
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF1A110C).copy(alpha = 0.96f),
        border = BorderStroke(
            width = if (isSpeaking) 2.dp else 1.5.dp,
            color = if (isSpeaking) ext.brassBright else MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
        ),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenIntercom)
            .semantics { contentDescription = "Executive Brass Desk Intercom: $chapterTitle. Tap to speak with advisor." }
            .testTag("desk_brass_intercom")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 3D Sculpted Brass Speaker Grille + Live VU Meter
                Box(
                    modifier = Modifier.size(58.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Recessed walnut casing
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF472515), Color(0xFF231109))
                            ),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                        // Outer brass rim
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(ext.brassBright, ext.brassDark, ext.brassBright)
                            ),
                            style = Stroke(width = 2.dp.toPx()),
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                        // Vintage speaker grille slits
                        val slitCount = 5
                        val topPad = 10.dp.toPx()
                        val slitStep = (size.height - topPad * 2) / (slitCount - 1)
                        for (i in 0 until slitCount) {
                            val y = topPad + i * slitStep
                            drawLine(
                                color = Color(0xFF0A0705),
                                start = Offset(10.dp.toPx(), y),
                                end = Offset(size.width - 10.dp.toPx(), y),
                                strokeWidth = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        // Live golden equalizer bars overlay when speaking or thinking
                        if (isSpeaking || isThinking) {
                            val barCount = 5
                            val barW = 4.dp.toPx()
                            val gap = 4.dp.toPx()
                            val totalW = barCount * barW + (barCount - 1) * gap
                            val startX = (size.width - totalW) / 2f
                            val heights = listOf(0.55f, 0.95f, 0.7f, 1.0f, 0.6f)
                            for (i in 0 until barCount) {
                                val factor = if (i % 2 == 0) vuPhase else (1.18f - vuPhase).coerceIn(0.2f, 1f)
                                val bh = (size.height * 0.56f * heights[i] * factor).coerceAtLeast(5.dp.toPx())
                                val bx = startX + i * (barW + gap)
                                val by = (size.height - bh) / 2f
                                drawRoundRect(
                                    color = if (isSpeaking) ext.brassBright else ext.emerald,
                                    topLeft = Offset(bx, by),
                                    size = Size(barW, bh),
                                    cornerRadius = CornerRadius(2.dp.toPx())
                                )
                            }
                        }
                        // Status jewel LED
                        drawCircle(
                            color = when {
                                aiError != null -> ext.hotlineRed
                                isSpeaking -> ext.brassBright
                                isThinking -> ext.emerald
                                else -> Color(0xFF2D6A4F)
                            },
                            radius = 3.5.dp.toPx(),
                            center = Offset(size.width - 8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = when {
                                isThinking -> "INCOMING DISPATCH..."
                                isSpeaking -> "LIVE VOICE • ${speakerName.uppercase()}"
                                else -> speakerRole
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSpeaking) ext.brassBright else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = chapterTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.parchment,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isThinking -> "Your advisor is analyzing events and crafting the next story beat..."
                            aiError != null && aiError.contains("App Check", ignoreCase = true) ->
                                "$aiError Tap here for setup & token options."
                            aiError != null -> aiError
                            briefingPreview.isNotBlank() -> briefingPreview
                            else -> "Tap the brass intercom to speak with your Chief of Staff and steer the living storyline."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (aiError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isThinking) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(22.dp),
                        strokeWidth = 2.dp,
                        color = ext.brassBright
                    )
                } else if (aiError != null) {
                    IconButton(
                        onClick = onRetry,
                        modifier = Modifier.testTag("desk_intercom_retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Retry intercom briefing",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    IconButton(
                        onClick = onToggleVoice,
                        modifier = Modifier.testTag("desk_intercom_voice_toggle")
                    ) {
                        Icon(
                            imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (voiceEnabled) "Mute advisor voice" else "Unmute advisor voice",
                            tint = if (voiceEnabled) ext.brassBright else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Prominent interactive call-to-action strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = ext.brassBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "OPEN INTERCOM • SPEAK OR TYPE ORDER",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.parchment,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "LIVE STORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.brassBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

