package com.example.madhu_siri.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxWithConstraints
import com.example.madhu_siri.ui.theme.Cream
import com.example.madhu_siri.ui.theme.HoneyYellow
import com.example.madhu_siri.ui.theme.LeafGreen

/**
 * Nature + honey premium background with a subtle animated “glow”.
 * Kept lightweight so it works well for beginners and slower devices.
 */
@Composable
fun HoneyGardenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val transition = rememberInfiniteTransition(label = "honeyGlow")
        val glowT by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(
                    durationMillis = 4200,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glowT"
        )

        val brush = Brush.linearGradient(
            colors = listOf(
                HoneyYellow.copy(alpha = 0.22f),
                Cream,
                LeafGreen.copy(alpha = 0.14f)
            )
        )

        val radial = Brush.radialGradient(
            colors = listOf(
                LeafGreen.copy(alpha = 0.22f + glowT * 0.12f),
                Color.Transparent
            ),
            center = Offset(x = widthPx * (0.25f + 0.45f * glowT), y = heightPx * 0.22f),
            radius = (kotlin.math.max(widthPx, heightPx) * 0.7f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(radial)
        )

        // Content on top
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(0.dp),
            content = content
        )
    }
}

