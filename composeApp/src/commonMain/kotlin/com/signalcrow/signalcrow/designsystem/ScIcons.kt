package com.signalcrow.signalcrow.designsystem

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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom crisp vector icons for SignalCrow (zero Material/Cupertino font dependency).
 */
internal enum class ScIconType {
    Antenna,
    Sliders,
    Trash,
    TrashFill,
    ArrowRight,
    Refresh,
    Scope,
    Layers,
    Share,
    Map,
    MapFill,
    Signal,
    SignalFill,
    Wrench,
    WrenchFill,
    Paperplane,
    PaperplaneFill,
    Paintbrush,
    PaintbrushFill,
    Checkmark,
    MapPin,
    LocationFill,
    LocationSlash,
    ErrorOctagon,
    WarningTriangle,
    WarningOutline,
    CheckSeal,
    CheckSealFill,
    CheckCircleFill,
    InfoCircleFill,
    Close,
    StarFill,
    Sparkles,
    Sun,
    Moon,
    Search,
    Plus,
    Minus,
    User,
    Mail,
    Lock,
    Eye,
    EyeOff,
    LogOut,
    ChevronRight,
    ChevronLeft,
}

@Composable
internal fun ScIcon(
    icon: ScIconType,
    color: Color,
    size: Dp = 20.dp,
    strokeWidthFactor: Float = 1f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Lucide-aligned stroke: 2px on a 24px grid (2.5px when strokeWidthFactor = 1.25f)
        val strokeWidth = w * (2f / 24f) * strokeWidthFactor
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (icon) {
            ScIconType.Antenna -> {
                // Tower + radiating arcs
                drawCircle(color = color, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.44f))
                drawLine(color, Offset(w * 0.5f, h * 0.52f), Offset(w * 0.5f, h * 0.88f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.34f, h * 0.88f), Offset(w * 0.66f, h * 0.88f), strokeWidth, StrokeCap.Round)
                drawArc(color, 145f, 70f, false, Offset(w * 0.25f, h * 0.19f), Size(w * 0.5f, h * 0.5f), style = stroke)
                drawArc(color, -35f, 70f, false, Offset(w * 0.25f, h * 0.19f), Size(w * 0.5f, h * 0.5f), style = stroke)
                drawArc(color, 140f, 80f, false, Offset(w * 0.1f, h * 0.04f), Size(w * 0.8f, h * 0.8f), style = stroke)
                drawArc(color, -40f, 80f, false, Offset(w * 0.1f, h * 0.04f), Size(w * 0.8f, h * 0.8f), style = stroke)
            }

            ScIconType.Sliders -> {
                val ys = floatArrayOf(0.25f, 0.5f, 0.75f)
                val xs = floatArrayOf(0.35f, 0.68f, 0.42f)
                for (i in 0..2) {
                    val y = h * ys[i]
                    val x = w * xs[i]
                    drawLine(color, Offset(w * 0.14f, y), Offset(w * 0.86f, y), strokeWidth, StrokeCap.Round)
                    drawCircle(color, radius = w * 0.09f, center = Offset(x, y))
                }
            }

            ScIconType.Trash, ScIconType.TrashFill -> {
                val filled = icon == ScIconType.TrashFill
                drawLine(color, Offset(w * 0.18f, h * 0.26f), Offset(w * 0.82f, h * 0.26f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), strokeWidth, StrokeCap.Round)
                val body = Path().apply {
                    moveTo(w * 0.26f, h * 0.28f)
                    lineTo(w * 0.31f, h * 0.84f)
                    lineTo(w * 0.69f, h * 0.84f)
                    lineTo(w * 0.74f, h * 0.28f)
                    close()
                }
                if (filled) {
                    drawPath(body, color)
                } else {
                    drawPath(body, color, style = stroke)
                    drawLine(color, Offset(w * 0.43f, h * 0.42f), Offset(w * 0.44f, h * 0.72f), strokeWidth * 0.85f, StrokeCap.Round)
                    drawLine(color, Offset(w * 0.57f, h * 0.42f), Offset(w * 0.56f, h * 0.72f), strokeWidth * 0.85f, StrokeCap.Round)
                }
            }

            ScIconType.ArrowRight -> {
                drawLine(color, Offset(w * 0.2f, h * 0.5f), Offset(w * 0.78f, h * 0.5f), strokeWidth, StrokeCap.Round)
                val head = Path().apply {
                    moveTo(w * 0.56f, h * 0.26f)
                    lineTo(w * 0.80f, h * 0.5f)
                    lineTo(w * 0.56f, h * 0.74f)
                }
                drawPath(head, color, style = stroke)
            }

            ScIconType.Refresh -> {
                drawArc(color, -60f, 290f, false, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), style = stroke)
                val arrow = Path().apply {
                    moveTo(w * 0.66f, h * 0.14f)
                    lineTo(w * 0.82f, h * 0.28f)
                    lineTo(w * 0.64f, h * 0.34f)
                }
                drawPath(arrow, color, style = stroke)
            }

            ScIconType.Scope -> {
                drawCircle(color, radius = w * 0.26f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(color, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.5f))
                drawLine(color, Offset(w * 0.5f, h * 0.1f), Offset(w * 0.5f, h * 0.24f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.5f, h * 0.76f), Offset(w * 0.5f, h * 0.9f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.1f, h * 0.5f), Offset(w * 0.24f, h * 0.5f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.76f, h * 0.5f), Offset(w * 0.9f, h * 0.5f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.Layers -> {
                val top = Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.34f)
                    lineTo(w * 0.5f, h * 0.54f)
                    lineTo(w * 0.14f, h * 0.34f)
                    close()
                }
                val mid = Path().apply {
                    moveTo(w * 0.14f, h * 0.52f)
                    lineTo(w * 0.5f, h * 0.72f)
                    lineTo(w * 0.86f, h * 0.52f)
                }
                val bot = Path().apply {
                    moveTo(w * 0.14f, h * 0.68f)
                    lineTo(w * 0.5f, h * 0.88f)
                    lineTo(w * 0.86f, h * 0.68f)
                }
                drawPath(top, color, style = stroke)
                drawPath(mid, color, style = stroke)
                drawPath(bot, color, style = stroke)
            }

            ScIconType.Share -> {
                drawLine(color, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.62f), strokeWidth, StrokeCap.Round)
                val up = Path().apply {
                    moveTo(w * 0.32f, h * 0.34f)
                    lineTo(w * 0.5f, h * 0.16f)
                    lineTo(w * 0.68f, h * 0.34f)
                }
                drawPath(up, color, style = stroke)
                val box = Path().apply {
                    moveTo(w * 0.22f, h * 0.48f)
                    lineTo(w * 0.22f, h * 0.82f)
                    lineTo(w * 0.78f, h * 0.82f)
                    lineTo(w * 0.78f, h * 0.48f)
                }
                drawPath(box, color, style = stroke)
            }

            ScIconType.Map, ScIconType.MapFill -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.24f)
                    lineTo(w * 0.38f, h * 0.16f)
                    lineTo(w * 0.62f, h * 0.26f)
                    lineTo(w * 0.86f, h * 0.18f)
                    lineTo(w * 0.86f, h * 0.76f)
                    lineTo(w * 0.62f, h * 0.84f)
                    lineTo(w * 0.38f, h * 0.74f)
                    lineTo(w * 0.14f, h * 0.82f)
                    close()
                }
                if (icon == ScIconType.MapFill) {
                    drawPath(p, color)
                } else {
                    drawPath(p, color, style = stroke)
                    drawLine(color, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.38f, h * 0.74f), strokeWidth * 0.8f)
                    drawLine(color, Offset(w * 0.62f, h * 0.26f), Offset(w * 0.62f, h * 0.84f), strokeWidth * 0.8f)
                }
            }

            ScIconType.Signal, ScIconType.SignalFill -> {
                val barW = w * 0.13f
                val heights = floatArrayOf(0.22f, 0.38f, 0.56f, 0.74f)
                val xs = floatArrayOf(0.14f, 0.34f, 0.54f, 0.74f)
                for (i in 0..3) {
                    val bh = h * heights[i]
                    val top = h * 0.86f - bh
                    val style = if (icon == ScIconType.SignalFill) null else stroke
                    if (style == null) {
                        drawRoundRect(color, Offset(w * xs[i], top), Size(barW, bh), CornerRadius(w * 0.04f))
                    } else {
                        drawRoundRect(color, Offset(w * xs[i], top), Size(barW, bh), CornerRadius(w * 0.04f), style = Stroke(strokeWidth * 0.8f))
                    }
                }
            }

            ScIconType.Wrench, ScIconType.WrenchFill -> {
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.78f)
                    lineTo(w * 0.54f, h * 0.46f)
                    lineTo(w * 0.62f, h * 0.22f)
                    lineTo(w * 0.78f, h * 0.22f)
                    lineTo(w * 0.70f, h * 0.34f)
                    lineTo(w * 0.82f, h * 0.42f)
                    lineTo(w * 0.62f, h * 0.54f)
                    lineTo(w * 0.32f, h * 0.84f)
                    close()
                }
                if (icon == ScIconType.WrenchFill) {
                    drawPath(p, color)
                } else {
                    drawPath(p, color, style = stroke)
                }
            }

            ScIconType.Paperplane, ScIconType.PaperplaneFill -> {
                val p = Path().apply {
                    moveTo(w * 0.86f, h * 0.14f)
                    lineTo(w * 0.14f, h * 0.46f)
                    lineTo(w * 0.44f, h * 0.56f)
                    lineTo(w * 0.54f, h * 0.86f)
                    close()
                }
                if (icon == ScIconType.PaperplaneFill) {
                    drawPath(p, color)
                } else {
                    drawPath(p, color, style = stroke)
                    drawLine(color, Offset(w * 0.44f, h * 0.56f), Offset(w * 0.84f, h * 0.16f), strokeWidth * 0.85f)
                }
            }

            ScIconType.Paintbrush, ScIconType.PaintbrushFill -> {
                val p = Path().apply {
                    moveTo(w * 0.78f, h * 0.16f)
                    lineTo(w * 0.86f, h * 0.24f)
                    lineTo(w * 0.46f, h * 0.64f)
                    lineTo(w * 0.38f, h * 0.56f)
                    close()
                }
                val tip = Path().apply {
                    moveTo(w * 0.38f, h * 0.56f)
                    lineTo(w * 0.46f, h * 0.64f)
                    lineTo(w * 0.30f, h * 0.84f)
                    lineTo(w * 0.16f, h * 0.84f)
                    lineTo(w * 0.22f, h * 0.68f)
                    close()
                }
                if (icon == ScIconType.PaintbrushFill) {
                    drawPath(p, color)
                    drawPath(tip, color)
                } else {
                    drawPath(p, color, style = stroke)
                    drawPath(tip, color, style = stroke)
                }
            }

            ScIconType.Checkmark -> {
                val p = Path().apply {
                    moveTo(w * 0.20f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.74f)
                    lineTo(w * 0.82f, h * 0.28f)
                }
                drawPath(p, color, style = stroke)
            }

            ScIconType.MapPin -> {
                drawCircle(color, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.38f), style = stroke)
                drawCircle(color, radius = w * 0.07f, center = Offset(w * 0.5f, h * 0.38f))
                drawLine(color, Offset(w * 0.5f, h * 0.60f), Offset(w * 0.5f, h * 0.88f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.LocationFill -> {
                val p = Path().apply {
                    moveTo(w * 0.84f, h * 0.16f)
                    lineTo(w * 0.14f, h * 0.46f)
                    lineTo(w * 0.48f, h * 0.52f)
                    lineTo(w * 0.54f, h * 0.86f)
                    close()
                }
                drawPath(p, color)
            }

            ScIconType.LocationSlash -> {
                val p = Path().apply {
                    moveTo(w * 0.82f, h * 0.18f)
                    lineTo(w * 0.18f, h * 0.46f)
                    lineTo(w * 0.48f, h * 0.52f)
                    lineTo(w * 0.54f, h * 0.82f)
                    close()
                }
                drawPath(p, color, style = stroke)
                drawLine(color, Offset(w * 0.16f, h * 0.16f), Offset(w * 0.84f, h * 0.84f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.ErrorOctagon -> {
                val oct = Path().apply {
                    moveTo(w * 0.32f, h * 0.12f)
                    lineTo(w * 0.68f, h * 0.12f)
                    lineTo(w * 0.88f, h * 0.32f)
                    lineTo(w * 0.88f, h * 0.68f)
                    lineTo(w * 0.68f, h * 0.88f)
                    lineTo(w * 0.32f, h * 0.88f)
                    lineTo(w * 0.12f, h * 0.68f)
                    lineTo(w * 0.12f, h * 0.32f)
                    close()
                }
                drawPath(oct, color, style = stroke)
                drawLine(color, Offset(w * 0.5f, h * 0.30f), Offset(w * 0.5f, h * 0.56f), strokeWidth, StrokeCap.Round)
                drawCircle(color, radius = strokeWidth * 0.6f, center = Offset(w * 0.5f, h * 0.70f))
            }

            ScIconType.WarningTriangle, ScIconType.WarningOutline -> {
                val tri = Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.84f)
                    lineTo(w * 0.12f, h * 0.84f)
                    close()
                }
                drawPath(tri, color, style = stroke)
                drawLine(color, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.5f, h * 0.60f), strokeWidth, StrokeCap.Round)
                drawCircle(color, radius = strokeWidth * 0.55f, center = Offset(w * 0.5f, h * 0.72f))
            }

            ScIconType.CheckSeal, ScIconType.CheckSealFill, ScIconType.CheckCircleFill -> {
                drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                val check = Path().apply {
                    moveTo(w * 0.32f, h * 0.52f)
                    lineTo(w * 0.45f, h * 0.65f)
                    lineTo(w * 0.70f, h * 0.36f)
                }
                drawPath(check, color, style = stroke)
            }

            ScIconType.InfoCircleFill -> {
                drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(color, radius = strokeWidth * 0.55f, center = Offset(w * 0.5f, h * 0.32f))
                drawLine(color, Offset(w * 0.5f, h * 0.45f), Offset(w * 0.5f, h * 0.68f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.Close -> {
                drawLine(color, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.StarFill -> {
                drawStarPath(color, Offset(w * 0.5f, h * 0.5f), w * 0.42f, w * 0.18f, 5)
            }

            ScIconType.Sparkles -> {
                drawStarPath(color, Offset(w * 0.45f, h * 0.52f), w * 0.36f, w * 0.11f, 4)
                drawStarPath(color, Offset(w * 0.78f, h * 0.24f), w * 0.15f, w * 0.05f, 4)
            }

            ScIconType.Sun -> {
                drawCircle(color, radius = w * 0.20f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                for (i in 0 until 8) {
                    val angle = i * PI / 4.0
                    val x1 = w * 0.5f + cos(angle).toFloat() * w * 0.31f
                    val y1 = h * 0.5f + sin(angle).toFloat() * h * 0.31f
                    val x2 = w * 0.5f + cos(angle).toFloat() * w * 0.42f
                    val y2 = h * 0.5f + sin(angle).toFloat() * h * 0.42f
                    drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth * 0.9f, StrokeCap.Round)
                }
            }

            ScIconType.Moon -> {
                val p = Path().apply {
                    moveTo(w * 0.64f, h * 0.16f)
                    cubicTo(w * 0.34f, h * 0.20f, w * 0.18f, h * 0.50f, w * 0.32f, h * 0.74f)
                    cubicTo(w * 0.44f, h * 0.92f, w * 0.74f, h * 0.90f, w * 0.84f, h * 0.68f)
                    cubicTo(w * 0.62f, h * 0.74f, w * 0.44f, h * 0.56f, w * 0.48f, h * 0.34f)
                    cubicTo(w * 0.50f, h * 0.25f, w * 0.56f, h * 0.19f, w * 0.64f, h * 0.16f)
                    close()
                }
                drawPath(p, color, style = stroke)
            }

            ScIconType.Search -> {
                drawCircle(color, radius = w * 0.28f, center = Offset(w * 0.44f, h * 0.44f), style = stroke)
                drawLine(color, Offset(w * 0.65f, h * 0.65f), Offset(w * 0.85f, h * 0.85f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.Plus -> {
                drawLine(color, Offset(w * 0.5f, h * 0.22f), Offset(w * 0.5f, h * 0.78f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.78f, h * 0.5f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.Minus -> {
                drawLine(color, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.78f, h * 0.5f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.User -> {
                drawCircle(color, radius = w * 0.19f, center = Offset(w * 0.5f, h * 0.33f), style = stroke)
                val shoulders = Path().apply {
                    moveTo(w * 0.18f, h * 0.84f)
                    cubicTo(w * 0.20f, h * 0.62f, w * 0.34f, h * 0.58f, w * 0.5f, h * 0.58f)
                    cubicTo(w * 0.66f, h * 0.58f, w * 0.80f, h * 0.62f, w * 0.82f, h * 0.84f)
                }
                drawPath(shoulders, color, style = stroke)
            }

            ScIconType.Mail -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.14f, h * 0.24f),
                    size = Size(w * 0.72f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.08f),
                    style = stroke,
                )
                val flap = Path().apply {
                    moveTo(w * 0.17f, h * 0.28f)
                    lineTo(w * 0.5f, h * 0.54f)
                    lineTo(w * 0.83f, h * 0.28f)
                }
                drawPath(flap, color, style = stroke)
            }

            ScIconType.Lock -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.20f, h * 0.46f),
                    size = Size(w * 0.60f, h * 0.40f),
                    cornerRadius = CornerRadius(w * 0.08f),
                    style = stroke,
                )
                drawArc(
                    color = color,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.31f, h * 0.16f),
                    size = Size(w * 0.38f, h * 0.36f),
                    style = stroke,
                )
                drawLine(color, Offset(w * 0.31f, h * 0.34f), Offset(w * 0.31f, h * 0.46f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(w * 0.69f, h * 0.34f), Offset(w * 0.69f, h * 0.46f), strokeWidth, StrokeCap.Round)
                drawCircle(color, radius = strokeWidth * 0.65f, center = Offset(w * 0.5f, h * 0.66f))
            }

            ScIconType.Eye -> {
                val eye = Path().apply {
                    moveTo(w * 0.12f, h * 0.5f)
                    cubicTo(w * 0.26f, h * 0.24f, w * 0.74f, h * 0.24f, w * 0.88f, h * 0.5f)
                    cubicTo(w * 0.74f, h * 0.76f, w * 0.26f, h * 0.76f, w * 0.12f, h * 0.5f)
                    close()
                }
                drawPath(eye, color, style = stroke)
                drawCircle(color, radius = w * 0.13f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
            }

            ScIconType.EyeOff -> {
                val eye = Path().apply {
                    moveTo(w * 0.12f, h * 0.5f)
                    cubicTo(w * 0.26f, h * 0.24f, w * 0.74f, h * 0.24f, w * 0.88f, h * 0.5f)
                    cubicTo(w * 0.74f, h * 0.76f, w * 0.26f, h * 0.76f, w * 0.12f, h * 0.5f)
                    close()
                }
                drawPath(eye, color, style = stroke)
                drawLine(color, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.82f, h * 0.82f), strokeWidth, StrokeCap.Round)
            }

            ScIconType.LogOut -> {
                val frame = Path().apply {
                    moveTo(w * 0.48f, h * 0.18f)
                    lineTo(w * 0.22f, h * 0.18f)
                    lineTo(w * 0.22f, h * 0.82f)
                    lineTo(w * 0.48f, h * 0.82f)
                }
                drawPath(frame, color, style = stroke)
                drawLine(color, Offset(w * 0.44f, h * 0.5f), Offset(w * 0.82f, h * 0.5f), strokeWidth, StrokeCap.Round)
                val arrow = Path().apply {
                    moveTo(w * 0.66f, h * 0.32f)
                    lineTo(w * 0.84f, h * 0.5f)
                    lineTo(w * 0.66f, h * 0.68f)
                }
                drawPath(arrow, color, style = stroke)
            }

            ScIconType.ChevronRight -> {
                val p = Path().apply {
                    moveTo(w * 0.38f, h * 0.24f)
                    lineTo(w * 0.64f, h * 0.50f)
                    lineTo(w * 0.38f, h * 0.76f)
                }
                drawPath(p, color, style = stroke)
            }

            ScIconType.ChevronLeft -> {
                val p = Path().apply {
                    moveTo(w * 0.62f, h * 0.24f)
                    lineTo(w * 0.36f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.76f)
                }
                drawPath(p, color, style = stroke)
            }
        }
    }
}

private fun DrawScope.drawStarPath(
    color: Color,
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    points: Int,
) {
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = -PI / 2.0 + i * PI / points
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}
