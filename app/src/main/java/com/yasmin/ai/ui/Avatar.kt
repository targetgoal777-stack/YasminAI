package com.yasmin.ai.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.yasmin.ai.voice.VoiceState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** Stylised holographic female avatar drawn entirely with Canvas (no image assets needed). */
@Composable
fun YasminAvatar(state: VoiceState, level: Float, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "avatar")
    val spin by inf.animateFloat(
        0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "spin"
    )
    val spin2 by inf.animateFloat(
        360f, 0f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "spin2"
    )
    val pulse by inf.animateFloat(
        0.92f, 1.08f,
        infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val talk by inf.animateFloat(
        0f, 1f, infiniteRepeatable(tween(230), RepeatMode.Reverse), label = "talk"
    )
    val blink by inf.animateFloat(
        1f, 1f,
        infiniteRepeatable(
            keyframes {
                durationMillis = 4200
                1f at 0
                1f at 3900
                0.05f at 4000
                1f at 4100
            }
        ),
        label = "blink"
    )
    val smoothLevel by animateFloatAsState(level, tween(120), label = "lvl")

    val accent = when (state) {
        VoiceState.Listening -> NeonPink
        VoiceState.Thinking -> NeonViolet
        else -> NeonCyan
    }
    val mouthOpen = when (state) {
        VoiceState.Speaking -> 0.2f + 0.8f * talk
        VoiceState.Listening -> smoothLevel * 0.35f
        else -> 0f
    }
    val glow = when (state) {
        VoiceState.Idle -> 0.28f
        VoiceState.Thinking -> 0.38f
        else -> 0.5f + 0.3f * smoothLevel
    }

    Canvas(modifier) {
        val u = size.minDimension / 200f
        val c = center

        // halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(accent.copy(alpha = glow), Color.Transparent),
                center = c, radius = 100f * u * pulse
            ),
            radius = 100f * u * pulse, center = c
        )
        // rotating HUD rings
        rotate(spin, c) {
            drawArc(
                color = accent, startAngle = 0f, sweepAngle = 75f, useCenter = false,
                topLeft = Offset(c.x - 94 * u, c.y - 94 * u), size = Size(188 * u, 188 * u),
                style = Stroke(2.6f * u, cap = StrokeCap.Round)
            )
            drawArc(
                color = accent.copy(alpha = 0.6f), startAngle = 180f, sweepAngle = 75f, useCenter = false,
                topLeft = Offset(c.x - 94 * u, c.y - 94 * u), size = Size(188 * u, 188 * u),
                style = Stroke(2.6f * u, cap = StrokeCap.Round)
            )
        }
        rotate(spin2, c) {
            drawCircle(
                color = NeonViolet.copy(alpha = 0.55f), radius = 85 * u, center = c,
                style = Stroke(1.5f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6 * u, 10 * u)))
            )
        }

        // hair (back)
        val hairBrush = Brush.verticalGradient(
            listOf(Color(0xFF6D28D9), Color(0xFF1E0B4A)),
            startY = c.y - 72 * u, endY = c.y + 96 * u
        )
        drawOval(hairBrush, topLeft = Offset(c.x - 60 * u, c.y - 72 * u), size = Size(120 * u, 168 * u))

        // face
        val skin = Brush.verticalGradient(
            listOf(Color(0xFFF6D0DC), Color(0xFFCB93B8)),
            startY = c.y - 50 * u, endY = c.y + 58 * u
        )
        drawOval(skin, topLeft = Offset(c.x - 42 * u, c.y - 50 * u), size = Size(84 * u, 108 * u))
        // blush
        drawCircle(NeonPink.copy(alpha = 0.22f), 9 * u, Offset(c.x - 27 * u, c.y + 20 * u))
        drawCircle(NeonPink.copy(alpha = 0.22f), 9 * u, Offset(c.x + 27 * u, c.y + 20 * u))

        // side locks
        for (s in listOf(-1f, 1f)) {
            val p = Path().apply {
                moveTo(c.x + s * 44 * u, c.y - 22 * u)
                cubicTo(c.x + s * 52 * u, c.y + 10 * u, c.x + s * 50 * u, c.y + 50 * u, c.x + s * 40 * u, c.y + 82 * u)
                lineTo(c.x + s * 58 * u, c.y + 82 * u)
                cubicTo(c.x + s * 68 * u, c.y + 30 * u, c.x + s * 62 * u, c.y - 20 * u, c.x + s * 44 * u, c.y - 42 * u)
                close()
            }
            drawPath(p, hairBrush)
        }
        // fringe
        val fringe = Path().apply {
            moveTo(c.x - 45 * u, c.y - 18 * u)
            cubicTo(c.x - 50 * u, c.y - 76 * u, c.x + 50 * u, c.y - 76 * u, c.x + 45 * u, c.y - 18 * u)
            cubicTo(c.x + 32 * u, c.y - 44 * u, c.x + 2 * u, c.y - 40 * u, c.x - 14 * u, c.y - 24 * u)
            cubicTo(c.x - 24 * u, c.y - 34 * u, c.x - 36 * u, c.y - 30 * u, c.x - 45 * u, c.y - 18 * u)
            close()
        }
        drawPath(fringe, hairBrush)
        drawPath(fringe, accent.copy(alpha = 0.55f), style = Stroke(1.3f * u))

        // eyes
        val lash = Color(0xFF2A0F4A)
        for (s in listOf(-1f, 1f)) {
            val ex = c.x + s * 17 * u
            val ey = c.y
            val h = 10 * u * blink
            drawOval(Color.White, Offset(ex - 8 * u, ey - h / 2), Size(16 * u, h))
            if (blink > 0.3f) {
                drawCircle(accent, 4.4f * u, Offset(ex, ey))
                drawCircle(Color(0xFF031018), 2.1f * u, Offset(ex, ey))
                drawCircle(Color.White, 1f * u, Offset(ex - 1.3f * u, ey - 1.5f * u))
            }
            drawArc(
                color = lash, startAngle = 200f, sweepAngle = 140f, useCenter = false,
                topLeft = Offset(ex - 9 * u, ey - 9 * u), size = Size(18 * u, 14 * u),
                style = Stroke(2.4f * u, cap = StrokeCap.Round)
            )
            // brow
            drawArc(
                color = lash, startAngle = 210f, sweepAngle = 100f, useCenter = false,
                topLeft = Offset(ex - 10 * u, ey - 17 * u), size = Size(20 * u, 10 * u),
                style = Stroke(1.7f * u, cap = StrokeCap.Round)
            )
        }
        // nose
        drawLine(
            Color(0x66A04C80), Offset(c.x, c.y + 8 * u), Offset(c.x - 2.5f * u, c.y + 20 * u),
            strokeWidth = 1.6f * u, cap = StrokeCap.Round
        )
        // mouth
        val my = c.y + 35 * u
        if (mouthOpen > 0.08f) {
            val mh = (3f + 11f * mouthOpen) * u
            drawOval(Color(0xFF6B0F45), Offset(c.x - 8 * u, my - 2 * u), Size(16 * u, mh))
            drawOval(NeonPink, Offset(c.x - 8 * u, my - 2 * u), Size(16 * u, mh), style = Stroke(2f * u))
        } else {
            drawArc(
                color = NeonPink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
                topLeft = Offset(c.x - 9 * u, my - 8 * u), size = Size(18 * u, 12 * u),
                style = Stroke(2.6f * u, cap = StrokeCap.Round)
            )
        }
        // earrings
        drawCircle(accent, 2.8f * u, Offset(c.x - 44 * u, c.y + 24 * u))
        drawCircle(accent, 2.8f * u, Offset(c.x + 44 * u, c.y + 24 * u))
        // face rim light
        drawOval(
            accent.copy(alpha = 0.35f), Offset(c.x - 42 * u, c.y - 50 * u), Size(84 * u, 108 * u),
            style = Stroke(1.2f * u)
        )
    }
}

/** Animated voice waveform. Reacts to the microphone level while listening. */
@Composable
fun VoiceWaveform(state: VoiceState, level: Float, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "wave")
    val t by inf.animateFloat(
        0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "t"
    )
    val smooth by animateFloatAsState(level, tween(100), label = "wl")
    val amp = when (state) {
        VoiceState.Listening -> 0.18f + smooth * 0.82f
        VoiceState.Speaking -> 0.6f
        VoiceState.Thinking -> 0.28f
        VoiceState.Idle -> 0.07f
    }
    Canvas(modifier) {
        val bars = 43
        val step = size.width / bars
        val w = step * 0.55f
        for (i in 0 until bars) {
            val x = i / (bars - 1f)
            val envelope = sin(x * PI.toFloat())
            val wobble = 0.35f + 0.65f * abs(sin(t * 1.0f + i * 0.55f))
            val h = (size.height * (0.08f + amp * envelope * wobble)).coerceAtMost(size.height)
            val cx = step * i + step / 2f
            drawLine(
                color = lerp(NeonCyan, NeonPink, x),
                start = Offset(cx, size.height / 2f - h / 2f),
                end = Offset(cx, size.height / 2f + h / 2f),
                strokeWidth = w,
                cap = StrokeCap.Round
            )
        }
    }
}
