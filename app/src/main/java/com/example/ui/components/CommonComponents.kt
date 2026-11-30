package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EditorialBorder
import com.example.ui.theme.EditorialError
import com.example.ui.theme.EditorialErrorTint
import com.example.ui.theme.EditorialGain
import com.example.ui.theme.EditorialGainTint
import com.example.ui.theme.EditorialHighlight
import com.example.ui.theme.EditorialHighlightTint
import com.example.ui.theme.EditorialPrimary
import com.example.ui.theme.EditorialPrimaryTint
import com.example.ui.theme.EditorialSurfaceSecondary
import com.example.ui.theme.EditorialTextPrimary

@Composable
fun InvestorAvatar(
    avatarIndex: Int,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val palettes = listOf(
        EditorialPrimary to EditorialPrimaryTint,
        EditorialGain to EditorialGainTint,
        EditorialHighlight to EditorialHighlightTint,
        EditorialTextPrimary to EditorialSurfaceSecondary,
        EditorialError to EditorialErrorTint,
        EditorialGain to EditorialPrimaryTint,
        EditorialPrimary to EditorialSurfaceSecondary,
        EditorialHighlight to EditorialSurfaceSecondary
    )
    val icons = listOf(
        Icons.Rounded.RocketLaunch,
        Icons.Rounded.Bolt,
        Icons.Rounded.Diamond,
        Icons.Rounded.AutoGraph,
        Icons.Rounded.Psychology,
        Icons.Rounded.EmojiEvents,
        Icons.Rounded.Explore,
        Icons.Rounded.AutoAwesome
    )
    val idx = avatarIndex.coerceIn(0, palettes.lastIndex)
    val (fg, bg) = palettes[idx]
    val icon = icons[idx]

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, EditorialBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Avatar investitor",
            tint = fg,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

@Composable
fun MarketSparklineChart(
    points: List<Double>,
    positive: Boolean,
    modifier: Modifier = Modifier,
    highlightLastPoint: Boolean = true
) {
    val lineColor = if (positive) EditorialGain else EditorialError
    val fillTint = if (positive) EditorialGainTint.copy(alpha = 0.65f) else EditorialErrorTint.copy(alpha = 0.65f)
    val gridColor = EditorialBorder

    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.minOrNull() ?: 0.0
        val maxVal = points.maxOrNull() ?: 1.0
        val span = (maxVal - minVal).coerceAtLeast(0.01)

        val padY = size.height * 0.12f
        val usableH = (size.height - padY * 2f).coerceAtLeast(1f)
        val stepX = size.width / (points.size - 1).toFloat()

        // Subtle horizontal reference grid
        for (i in 0..2) {
            val y = padY + (usableH * i / 2f)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val linePath = Path()
        val fillPath = Path()
        var lastOffset = Offset.Zero

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normalized = ((value - minVal) / span).toFloat()
            val y = padY + usableH * (1f - normalized)
            val pt = Offset(x, y)
            if (index == 0) {
                linePath.moveTo(pt.x, pt.y)
                fillPath.moveTo(pt.x, size.height)
                fillPath.lineTo(pt.x, pt.y)
            } else {
                linePath.lineTo(pt.x, pt.y)
                fillPath.lineTo(pt.x, pt.y)
            }
            lastOffset = pt
        }

        fillPath.lineTo(lastOffset.x, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            color = fillTint
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        if (highlightLastPoint) {
            drawCircle(
                color = lineColor,
                radius = 3.5.dp.toPx(),
                center = lastOffset
            )
        }
    }
}
