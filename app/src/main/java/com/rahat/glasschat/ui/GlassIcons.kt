package com.rahat.glasschat.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun MenuStaggeredIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.height * 0.11f
        drawLine(color, Offset(size.width * 0.14f, size.height * 0.36f), Offset(size.width * 0.86f, size.height * 0.36f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.14f, size.height * 0.64f), Offset(size.width * 0.56f, size.height * 0.64f), stroke, StrokeCap.Round)
    }
}

@Composable
fun VoiceWaveIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.width * 0.10f
        val heights = listOf(0.26f, 0.58f, 0.80f, 0.50f, 0.24f)
        val step = size.width * 0.18f
        val startX = size.width * 0.14f
        heights.forEachIndexed { idx, frac ->
            val x = startX + idx * step
            val half = size.height * frac * 0.42f
            drawLine(color, Offset(x, center.y - half), Offset(x, center.y + half), stroke, StrokeCap.Round)
        }
    }
}

@Composable
fun MoreVertIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.085f
        listOf(0.26f, 0.50f, 0.74f).forEach { y ->
            drawCircle(color, radius = r, center = Offset(center.x, size.height * y))
        }
    }
}

@Composable
fun PlusIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.095f
        drawLine(color, Offset(center.x, size.height * 0.20f), Offset(center.x, size.height * 0.80f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.20f, center.y), Offset(size.width * 0.80f, center.y), stroke, StrokeCap.Round)
    }
}

@Composable
fun MicIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.09f
        val w = size.width * 0.30f
        val h = size.height * 0.42f
        drawRoundRect(
            color = color,
            topLeft = Offset(center.x - w / 2f, size.height * 0.14f),
            size = Size(w, h),
            cornerRadius = CornerRadius(w / 2f, w / 2f),
            style = Stroke(stroke)
        )
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width * 0.23f, size.height * 0.32f),
            size = Size(size.width * 0.54f, size.height * 0.40f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawLine(color, Offset(center.x, size.height * 0.72f), Offset(center.x, size.height * 0.86f), stroke, StrokeCap.Round)
    }
}

@Composable
fun SendArrowIcon(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.13f
        val path = Path().apply {
            moveTo(size.width * 0.24f, size.height * 0.46f)
            lineTo(center.x, size.height * 0.20f)
            lineTo(size.width * 0.76f, size.height * 0.46f)
        }
        drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(center.x, size.height * 0.22f), Offset(center.x, size.height * 0.80f), stroke, StrokeCap.Round)
    }
}

@Composable
fun HomeGlyphIcon(color: Color, filled: Boolean, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(center.x, size.height * 0.16f)
            lineTo(size.width * 0.84f, size.height * 0.44f)
            lineTo(size.width * 0.84f, size.height * 0.84f)
            lineTo(size.width * 0.16f, size.height * 0.84f)
            lineTo(size.width * 0.16f, size.height * 0.44f)
            close()
        }
        if (filled) {
            drawPath(path, color, style = Fill)
            drawRect(Color.White, Offset(size.width * 0.42f, size.height * 0.56f), Size(size.width * 0.16f, size.height * 0.28f))
        } else {
            drawPath(path, color, style = Stroke(size.minDimension * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun DotsCloudIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.085f
        drawCircle(color, size.minDimension * 0.20f, Offset(size.width * 0.34f, size.height * 0.56f), style = Stroke(stroke))
        drawCircle(color, size.minDimension * 0.22f, Offset(size.width * 0.52f, size.height * 0.40f), style = Stroke(stroke))
        drawCircle(color, size.minDimension * 0.20f, Offset(size.width * 0.68f, size.height * 0.56f), style = Stroke(stroke))
    }
}

@Composable
fun GridMoreIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.085f
        val r = size.minDimension * 0.14f
        listOf(0.32f, 0.68f).forEach { x ->
            listOf(0.32f, 0.68f).forEach { y ->
                drawCircle(color, r, Offset(size.width * x, size.height * y), style = Stroke(stroke))
            }
        }
    }
}

@Composable
fun SearchIcon(color: Color, modifier: Modifier = Modifier.size(21.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.095f
        val r = size.minDimension * 0.27f
        val c = Offset(size.width * 0.44f, size.height * 0.44f)
        drawCircle(color, r, c, style = Stroke(stroke))
        drawLine(color, Offset(c.x + r * 0.72f, c.y + r * 0.72f), Offset(size.width * 0.84f, size.height * 0.84f), stroke, StrokeCap.Round)
    }
}

@Composable
fun SettingsGearIcon(color: Color, modifier: Modifier = Modifier.size(21.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.085f
        drawCircle(color, size.minDimension * 0.16f, center, style = Stroke(stroke))
        drawCircle(color, size.minDimension * 0.34f, center, style = Stroke(stroke))
    }
}

@Composable
fun ComposeEditIcon(color: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.09f
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.16f, size.height * 0.22f),
            size = Size(size.width * 0.62f, size.height * 0.62f),
            cornerRadius = CornerRadius(size.minDimension * 0.14f),
            style = Stroke(stroke)
        )
        drawLine(color, Offset(size.width * 0.46f, size.height * 0.54f), Offset(size.width * 0.84f, size.height * 0.16f), stroke, StrokeCap.Round)
    }
}

@Composable
fun SmallActionIcon(kind: String, color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val s = size.minDimension * 0.085f
        when (kind) {
            "copy" -> {
                drawRoundRect(color, Offset(size.width * 0.32f, size.height * 0.28f), Size(size.width * 0.48f, size.height * 0.54f), CornerRadius(3f), style = Stroke(s))
                drawRoundRect(color, Offset(size.width * 0.18f, size.height * 0.16f), Size(size.width * 0.48f, size.height * 0.54f), CornerRadius(3f), style = Stroke(s))
            }
            "share" -> {
                drawCircle(color, size.minDimension * 0.10f, Offset(size.width * 0.24f, center.y), style = Stroke(s))
                drawCircle(color, size.minDimension * 0.10f, Offset(size.width * 0.74f, size.height * 0.24f), style = Stroke(s))
                drawCircle(color, size.minDimension * 0.10f, Offset(size.width * 0.74f, size.height * 0.76f), style = Stroke(s))
                drawLine(color, Offset(size.width * 0.34f, size.height * 0.45f), Offset(size.width * 0.65f, size.height * 0.28f), s)
                drawLine(color, Offset(size.width * 0.34f, size.height * 0.55f), Offset(size.width * 0.65f, size.height * 0.72f), s)
            }
            "audio" -> {
                drawRect(color, Offset(size.width * 0.16f, size.height * 0.36f), Size(size.width * 0.22f, size.height * 0.28f), style = Stroke(s))
                drawLine(color, Offset(size.width * 0.38f, size.height * 0.36f), Offset(size.width * 0.62f, size.height * 0.20f), s, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.38f, size.height * 0.64f), Offset(size.width * 0.62f, size.height * 0.80f), s, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.62f, size.height * 0.20f), Offset(size.width * 0.62f, size.height * 0.80f), s, StrokeCap.Round)
                drawArc(color, -45f, 90f, false, Offset(size.width * 0.54f, size.height * 0.30f), Size(size.width * 0.32f, size.height * 0.40f), style = Stroke(s, cap = StrokeCap.Round))
            }
            "chevron" -> {
                val p = Path().apply {
                    moveTo(size.width * 0.36f, size.height * 0.24f)
                    lineTo(size.width * 0.66f, center.y)
                    lineTo(size.width * 0.36f, size.height * 0.76f)
                }
                drawPath(p, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            "trash" -> {
                drawLine(color, Offset(size.width * 0.20f, size.height * 0.28f), Offset(size.width * 0.80f, size.height * 0.28f), s, StrokeCap.Round)
                drawRoundRect(color, Offset(size.width * 0.26f, size.height * 0.28f), Size(size.width * 0.48f, size.height * 0.54f), CornerRadius(3f), style = Stroke(s))
                drawLine(color, Offset(size.width * 0.38f, size.height * 0.16f), Offset(size.width * 0.62f, size.height * 0.16f), s, StrokeCap.Round)
            }
            else -> {
                drawCircle(color, size.minDimension * 0.32f, center, style = Stroke(s))
            }
        }
    }
}
