package io.github.ivanjijon.mogabridge.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ivanjijon.mogabridge.ImeProfile
import io.github.ivanjijon.mogabridge.LinkPhase
import io.github.ivanjijon.mogabridge.MogaState
import io.github.ivanjijon.mogabridge.R
import io.github.ivanjijon.mogabridge.ui.theme.MogaAmber
import io.github.ivanjijon.mogabridge.ui.theme.MogaBg
import io.github.ivanjijon.mogabridge.ui.theme.MogaBridgeTheme
import io.github.ivanjijon.mogabridge.ui.theme.MogaCyan
import io.github.ivanjijon.mogabridge.ui.theme.MogaMuted
import io.github.ivanjijon.mogabridge.ui.theme.MogaOff
import io.github.ivanjijon.mogabridge.ui.theme.MogaOk
import io.github.ivanjijon.mogabridge.ui.theme.MogaSurface
import io.github.ivanjijon.mogabridge.ui.theme.MogaSurfaceBright

private val ChipShape = RoundedCornerShape(50)

/** Full-screen layout: connection, system IME config, profiles, live pad tester. */
@Suppress("FunctionName")
@Composable
fun MogaScreen(
    status: String,
    phase: LinkPhase,
    state: MogaState,
    onTryAgain: (() -> Unit)? = null,
    onEnableIme: (() -> Unit)? = null,
    onSelectIme: (() -> Unit)? = null,
    imeKeyboardEnabled: Boolean = false,
    imeInputSelected: Boolean = false,
    imeProfile: ImeProfile = ImeProfile.NINTENDO,
    onImeProfileSelected: ((ImeProfile) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MogaBg,
                        Color(0xFF0E1620),
                        Color(0xFF071018),
                    )
                )
            )
    ) {
        // Soft cyan glow behind the connection badge area
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp)
                .size(220.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MogaCyan.copy(alpha = 0.12f),
                            Color.Transparent,
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_fg),
                    contentDescription = "MogaBridge logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, MogaCyan.copy(alpha = 0.45f), CircleShape),
                )
                Column {
                    Text(
                        text = "MogaBridge",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MogaCyan,
                        letterSpacing = 1.2.sp,
                    )
                    Text(
                        text = "Mode A · modern Android",
                        style = MaterialTheme.typography.labelMedium,
                        color = MogaMuted,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))

            ScreenSection(title = "Connection") {
                LinkPhaseBadge(phase)
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MogaSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MogaCyan.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
                if (phase == LinkPhase.NeedsAttention && onTryAgain != null) {
                    Spacer(Modifier.height(14.dp))
                    ChipActionButton(
                        label = "Try again",
                        onClick = onTryAgain,
                        filled = true,
                    )
                }
            }

            ScreenSection(title = "System config") {
                // Status → matching action, so each green/gray line owns the button under it.
                StatusLine(
                    label = "MogaBridge keyboard",
                    detail = if (imeKeyboardEnabled) "Enabled" else "Disabled",
                    ok = imeKeyboardEnabled,
                )
                if (onEnableIme != null) {
                    Spacer(Modifier.height(8.dp))
                    ChipActionButton(
                        label = if (imeKeyboardEnabled) "Keyboard settings" else "Enable MogaBridge keyboard",
                        onClick = onEnableIme,
                        filled = !imeKeyboardEnabled,
                    )
                }

                Spacer(Modifier.height(16.dp))

                StatusLine(
                    label = "Input method",
                    detail = if (imeInputSelected) "Selected" else "Not selected",
                    ok = imeInputSelected,
                )
                if (onSelectIme != null) {
                    Spacer(Modifier.height(8.dp))
                    ChipActionButton(
                        label = if (imeInputSelected) "Change input method" else "Select MogaBridge input method",
                        onClick = onSelectIme,
                        filled = !imeInputSelected,
                    )
                }
            }

            ScreenSection(title = "Control layout profiles") {
                if (onImeProfileSelected != null) {
                    ImeProfileSelector(
                        selected = imeProfile,
                        onSelected = onImeProfileSelected,
                    )
                } else {
                    Text(
                        text = imeProfile.blurb,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MogaMuted,
                    )
                }
            }

            ScreenSection(title = "Controller tester", showDividerBelow = false) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MogaSurface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, MogaCyan.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ControllerDisplay(
                        state = state,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun ChipActionButton(
    label: String,
    onClick: () -> Unit,
    filled: Boolean,
) {
    Surface(
        onClick = onClick,
        shape = ChipShape,
        color = if (filled) MogaCyan.copy(alpha = 0.22f) else MogaSurfaceBright,
        border = BorderStroke(
            width = 1.dp,
            color = if (filled) MogaCyan else MogaCyan.copy(alpha = 0.40f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            color = MogaCyan,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun ColumnScope.ScreenSection(
    title: String,
    showDividerBelow: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(MogaCyan)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            color = MogaCyan.copy(alpha = 0.9f),
        )
    }
    Spacer(Modifier.height(12.dp))
    content()
    if (showDividerBelow) {
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = MogaCyan.copy(alpha = 0.14f))
        Spacer(Modifier.height(20.dp))
    }
}

@Suppress("FunctionName")
@Composable
private fun StatusLine(
    label: String,
    detail: String,
    ok: Boolean,
) {
    val dot by animateColorAsState(
        targetValue = if (ok) MogaOk else MogaOff,
        label = "statusDot",
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MogaSurfaceBright.copy(alpha = 0.65f),
        border = BorderStroke(
            1.dp,
            if (ok) MogaOk.copy(alpha = 0.35f) else Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ok) MogaOk else MogaMuted,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun ImeProfileSelector(
    selected: ImeProfile,
    onSelected: (ImeProfile) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ImeProfile.entries.chunked(2).forEach { rowProfiles ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 3.dp),
            ) {
                rowProfiles.forEach { profile ->
                    FilterChip(
                        selected = profile == selected,
                        onClick = { onSelected(profile) },
                        label = { Text(profile.title) },
                        shape = ChipShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MogaSurfaceBright,
                            labelColor = MogaMuted,
                            selectedContainerColor = MogaCyan.copy(alpha = 0.22f),
                            selectedLabelColor = MogaCyan,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = profile == selected,
                            borderColor = MogaCyan.copy(alpha = 0.28f),
                            selectedBorderColor = MogaCyan,
                        ),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Default: ${selected.title}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = MogaCyan,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = selected.blurb,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MogaMuted,
        )
    }
}

/** Big status orb: pulses while searching/connecting, solid when live. */
@Suppress("FunctionName")
@Composable
fun LinkPhaseBadge(phase: LinkPhase) {
    val busy = phase == LinkPhase.Searching ||
            phase == LinkPhase.Pairing ||
            phase == LinkPhase.Connecting ||
            phase == LinkPhase.Linking ||
            phase == LinkPhase.Retrying

    val transition = rememberInfiniteTransition(label = "linkPhase")
    val pulse = transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val spin = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    val (fill, label) = when (phase) {
        LinkPhase.Searching -> MogaOff to "Searching"
        LinkPhase.Pairing -> MogaAmber to "Pairing"
        LinkPhase.Connecting -> MogaCyan to "Connecting"
        LinkPhase.Linking -> MogaCyan to "Linking"
        LinkPhase.GameMode -> MogaOk to "Game mode"
        LinkPhase.Retrying -> MogaAmber to "Retrying"
        LinkPhase.NeedsAttention -> Color(0xFF8D6E63) to "Needs attention"
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .then(if (busy) Modifier.scale(pulse.value) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(fill, fill.copy(alpha = 0.75f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (phase) {
                        LinkPhase.GameMode -> "●"
                        LinkPhase.Retrying, LinkPhase.NeedsAttention -> "!"
                        else -> "…"
                    },
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (busy) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .rotate(spin.value)
                ) {
                    val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    val inset = 3.dp.toPx()
                    drawArc(
                        color = MogaCyan.copy(alpha = 0.9f),
                        startAngle = 0f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        style = stroke
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = fill
        )
    }
}

/** Visual representation of the MOGA Pocket's current button/axis state. */
@Suppress("FunctionName")
@Composable
fun ControllerDisplay(
    state: MogaState,
    modifier: Modifier = Modifier,
) {
    val on = MogaCyan
    val off = Color(0xFF2A3544)

    @Composable
    fun Btn(label: String, pressed: Boolean, wide: Boolean = false) {
        Box(
            modifier = Modifier
                .then(if (wide) Modifier.height(42.dp).width(72.dp) else Modifier.size(42.dp))
                .clip(CircleShape)
                .background(if (pressed) on else off),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = if (pressed) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = if (wide) 11.sp else 13.sp,
            )
        }
    }

    // Must be a Column — a parent Box would stack these siblings on top of each other.
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Buttons", style = MaterialTheme.typography.labelMedium, color = MogaMuted)
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Btn("Y", state.y)
            Btn("B", state.b)
            Btn("A", state.a)
            Btn("X", state.x)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Btn("L", state.lBumper)
            Btn("R", state.rBumper)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Btn("Select", state.select, wide = true)
            Btn("Start", state.start, wide = true)
        }

        Spacer(Modifier.height(24.dp))
        Text("Sticks", style = MaterialTheme.typography.labelMedium, color = MogaMuted)
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth(),
        ) {
            StickPane(
                title = "Left",
                x = state.leftX,
                y = state.leftY,
                up = state.leftUp,
                down = state.leftDown,
                left = state.leftLeft,
                right = state.leftRight,
                on = on,
                off = off,
            )
            StickPane(
                title = "Right",
                x = state.rightX,
                y = state.rightY,
                up = state.rightUp,
                down = state.rightDown,
                left = state.rightLeft,
                right = state.rightRight,
                on = on,
                off = off,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun StickPane(
    title: String,
    x: Int,
    y: Int,
    up: Boolean,
    down: Boolean,
    left: Boolean,
    right: Boolean,
    on: Color,
    off: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MogaMuted)
        Spacer(Modifier.height(6.dp))
        // Digital hat first; analog stick visual at the bottom.
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BtnHat("▲", up, on, off)
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                BtnHat("◀", left, on, off)
                Box(Modifier.size(28.dp))
                BtnHat("▶", right, on, off)
            }
            Spacer(Modifier.height(2.dp))
            BtnHat("▼", down, on, off)
        }
        Spacer(Modifier.height(8.dp))
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(96.dp)) {
                val padR = size.minDimension / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(color = Color(0xFF1A222C), radius = padR, center = Offset(cx, cy))
                drawCircle(
                    color = MogaCyan.copy(alpha = 0.35f),
                    radius = padR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
                val nx = (x / 127f).coerceIn(-1f, 1f)
                val ny = -(y / 127f).coerceIn(-1f, 1f)
                val travel = padR * 0.55f
                val thumb = Offset(cx + nx * travel, cy + ny * travel)
                drawCircle(color = on, radius = padR * 0.22f, center = thumb)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "X:$x  Y:$y",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = MogaMuted,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun BtnHat(label: String, pressed: Boolean, on: Color, off: Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(if (pressed) on else off),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (pressed) Color.Black else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14)
@Suppress("FunctionName")
@Composable
fun MogaScreenPreview() {
    MogaBridgeTheme {
        MogaScreen(
            status = "MOGA active!\n\nPress game buttons.",
            phase = LinkPhase.GameMode,
            state = MogaState(
                a = true,
                leftUp = true,
                leftX = 42,
                rightX = -80,
                rightY = 60,
                rightRight = true,
            ),
            onEnableIme = {},
            onSelectIme = {},
            imeKeyboardEnabled = true,
            imeInputSelected = false,
            imeProfile = ImeProfile.NINTENDO,
            onImeProfileSelected = {},
        )
    }
}
