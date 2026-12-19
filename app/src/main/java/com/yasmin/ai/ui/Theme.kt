package com.yasmin.ai.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val YBg = Color(0xFF05070F)
val YSurface = Color(0xFF0B1120)
val YSurfaceHi = Color(0xFF131B31)
val NeonCyan = Color(0xFF00E5FF)
val NeonViolet = Color(0xFF8B5CF6)
val NeonPink = Color(0xFFFF2BD6)
val YText = Color(0xFFE6F1FF)
val YTextDim = Color(0xFF8A9BB8)
val YOk = Color(0xFF3DFFA2)
val YWarn = Color(0xFFFFB84D)
val YLine = Color(0xFF2A3658)

private val Scheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color.Black,
    secondary = NeonViolet,
    tertiary = NeonPink,
    background = YBg,
    onBackground = YText,
    surface = YSurface,
    onSurface = YText,
    surfaceVariant = YSurfaceHi,
    onSurfaceVariant = YTextDim,
    outline = YLine,
    error = Color(0xFFFF6B6B)
)

@Composable
fun YasminTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}

@Composable
fun yasminFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = YLine,
    cursorColor = NeonCyan,
    focusedTextColor = YText,
    unfocusedTextColor = YText,
    focusedPlaceholderColor = YTextDim,
    unfocusedPlaceholderColor = YTextDim,
    focusedLabelColor = NeonCyan,
    unfocusedLabelColor = YTextDim
)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val border = BorderStroke(
        1.dp,
        Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.45f), NeonViolet.copy(alpha = 0.25f)))
    )
    val inner: @Composable () -> Unit = {
        Column(Modifier.padding(14.dp), content = content)
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = YSurfaceHi.copy(alpha = 0.85f),
            border = border,
            content = inner
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = YSurfaceHi.copy(alpha = 0.85f),
            border = border,
            content = inner
        )
    }
}
