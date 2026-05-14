package com.example.madhu_siri.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.min
import com.example.madhu_siri.ui.theme.DarkBrown
import com.example.madhu_siri.ui.theme.HoneyYellow
import com.example.madhu_siri.ui.theme.LeafGreen
import com.example.madhu_siri.ui.theme.SoftBrown
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

@Composable
fun BeeHealthIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier.size(56.dp)) {
        drawBee()
    }
}

@Composable
fun SprayAlertIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier.size(56.dp)) {
        drawSprayer()
    }
}

@Composable
fun HiveMapIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier.size(56.dp)) {
        drawHiveMap()
    }
}

@Composable
fun TipsIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier.size(56.dp)) {
        drawTips()
    }
}

private fun DrawScope.drawBee() {
    val w = size.width
    val h = size.height

    val bodyW = w * 0.38f
    val bodyH = h * 0.55f
    val bodyX = w * 0.5f - bodyW / 2f
    val bodyY = h * 0.28f - bodyH / 2f

    // Wings
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
        ),
        topLeft = Offset(w * 0.32f, h * 0.18f),
        size = Size(w * 0.18f, h * 0.22f)
    )
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
        ),
        topLeft = Offset(w * 0.52f, h * 0.18f),
        size = Size(w * 0.18f, h * 0.22f)
    )

    // Body
    drawOval(
        color = HoneyYellow,
        topLeft = Offset(bodyX, bodyY),
        size = Size(bodyW, bodyH)
    )

    // Stripes
    val stripeCount = 3
    repeat(stripeCount) { i ->
        val y = bodyY + (bodyH * (0.2f + i * 0.24f))
        drawRoundRect(
            color = DarkBrown.copy(alpha = 0.85f),
            topLeft = Offset(bodyX + bodyW * 0.08f, y),
            size = Size(bodyW * 0.84f, bodyH * 0.08f),
            cornerRadius = CornerRadius(x = bodyH * 0.04f, y = bodyH * 0.04f)
        )
    }

    // Stinger
    drawPath(
        path = Path().apply {
            moveTo(bodyX + bodyW * 0.92f, bodyY + bodyH * 0.58f)
            lineTo(bodyX + bodyW * 1.05f, bodyY + bodyH * 0.70f)
            lineTo(bodyX + bodyW * 0.86f, bodyY + bodyH * 0.76f)
            close()
        },
        color = DarkBrown.copy(alpha = 0.9f)
    )

    // Leaf “care” hint under bee
    drawRoundRect(
        color = LeafGreen.copy(alpha = 0.22f),
        topLeft = Offset(w * 0.20f, h * 0.78f),
        size = Size(w * 0.60f, h * 0.16f),
        cornerRadius = CornerRadius(x = h * 0.08f, y = h * 0.08f)
    )
}

private fun DrawScope.drawSprayer() {
    val w = size.width
    val h = size.height

    // Bottle
    val bottleTop = h * 0.22f
    val bottleLeft = w * 0.28f
    val bottleWidth = w * 0.44f
    val bottleHeight = h * 0.52f

    drawRoundRect(
        color = SoftBrown.copy(alpha = 0.75f),
        topLeft = Offset(bottleLeft, bottleTop),
        size = Size(bottleWidth, bottleHeight),
        cornerRadius = CornerRadius(x = h * 0.12f, y = h * 0.12f)
    )

    // Liquid fill
    drawRoundRect(
        color = LeafGreen.copy(alpha = 0.35f),
        topLeft = Offset(bottleLeft + bottleWidth * 0.05f, bottleTop + bottleHeight * 0.30f),
        size = Size(bottleWidth * 0.90f, bottleHeight * 0.40f),
        cornerRadius = CornerRadius(x = h * 0.10f, y = h * 0.10f)
    )

    // Nozzle
    drawRoundRect(
        color = DarkBrown.copy(alpha = 0.85f),
        topLeft = Offset(bottleLeft + bottleWidth * 0.46f, h * 0.13f),
        size = Size(w * 0.08f, h * 0.12f),
        cornerRadius = CornerRadius(x = h * 0.06f, y = h * 0.06f)
    )

    // Mist dots
    val dotColor = Color.White.copy(alpha = 0.55f)
    fun dot(cx: Float, cy: Float, r: Float) {
        drawCircle(color = dotColor, radius = r, center = Offset(cx, cy))
    }
    dot(w * 0.22f, h * 0.28f, min(w, h) * 0.06f)
    dot(w * 0.50f, h * 0.22f, min(w, h) * 0.05f)
    dot(w * 0.70f, h * 0.30f, min(w, h) * 0.06f)
}

private fun DrawScope.drawHiveMap() {
    val w = size.width
    val h = size.height

    // “Map” card
    drawRoundRect(
        color = Color.White.copy(alpha = 0.18f),
        topLeft = Offset(w * 0.14f, h * 0.22f),
        size = Size(w * 0.72f, h * 0.60f),
        cornerRadius = CornerRadius(x = h * 0.12f, y = h * 0.12f)
    )
    drawRoundRect(
        color = SoftBrown.copy(alpha = 0.25f),
        topLeft = Offset(w * 0.18f, h * 0.26f),
        size = Size(w * 0.64f, h * 0.52f),
        cornerRadius = CornerRadius(x = h * 0.10f, y = h * 0.10f)
    )

    // Pins
    fun pin(cx: Float, cy: Float) {
        drawCircle(color = LeafGreen.copy(alpha = 0.9f), radius = min(w, h) * 0.065f, center = Offset(cx, cy))
        drawCircle(
            color = HoneyYellow.copy(alpha = 0.8f),
            radius = min(w, h) * 0.035f,
            center = Offset(cx, cy - min(w, h) * 0.015f)
        )
        // Triangle “point”
        drawPath(
            path = Path().apply {
                moveTo(cx, cy + min(w, h) * 0.055f)
                lineTo(cx - min(w, h) * 0.05f, cy + min(w, h) * 0.11f)
                lineTo(cx + min(w, h) * 0.05f, cy + min(w, h) * 0.11f)
                close()
            },
            color = LeafGreen.copy(alpha = 0.75f)
        )
    }

    pin(w * 0.35f, h * 0.46f)
    pin(w * 0.62f, h * 0.60f)
}

private fun DrawScope.drawTips() {
    val w = size.width
    val h = size.height

    // Open book
    val leftX = w * 0.22f
    val rightX = w * 0.78f
    val topY = h * 0.25f
    val bottomY = h * 0.76f

    drawRoundRect(
        color = Color(0xFFFFFFFF).copy(alpha = 0.20f),
        topLeft = Offset(leftX, topY),
        size = Size(w * 0.56f, h * 0.50f),
        cornerRadius = CornerRadius(x = h * 0.12f, y = h * 0.12f)
    )

    // Book fold center
    drawLine(
        color = DarkBrown.copy(alpha = 0.35f),
        start = Offset(w * 0.50f, topY + h * 0.10f),
        end = Offset(w * 0.50f, bottomY - h * 0.05f),
        strokeWidth = w * 0.04f,
        cap = StrokeCap.Round
    )

    // Leaf on page
    drawPath(
        path = Path().apply {
            moveTo(w * 0.42f, h * 0.48f)
            quadraticBezierTo(w * 0.48f, h * 0.40f, w * 0.56f, h * 0.48f)
            quadraticBezierTo(w * 0.50f, h * 0.62f, w * 0.42f, h * 0.48f)
            close()
        },
        color = LeafGreen.copy(alpha = 0.55f)
    )

    // Honey dot
    drawCircle(color = HoneyYellow.copy(alpha = 0.9f), radius = min(w, h) * 0.05f, center = Offset(w * 0.58f, h * 0.62f))
}

