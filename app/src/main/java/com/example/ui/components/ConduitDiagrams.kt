package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.FractionFormatter
import com.example.model.*
import com.example.ui.theme.*
import kotlin.math.*

/**
 * 3-Point Saddle Diagram (Minimal CAD / Blueprint Style)
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun Saddle3PointDiagram(
    result: Saddle3PointResult,
    conduitType: ConduitType,
    conduitSize: ConduitSize,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    val pipeOutline = if (isDark) Color(0xFFE4E4E7) else Color(0xFF27272A)
    val pipeCore = if (isDark) Color(0xFFFFFFFF) else Color(0xFF71717A)
    val gridColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(surfaceColor, RoundedCornerShape(8.dp))
            .border(1.dp, outlineColor, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawBlueprintGrid(w, h, gridColor)

            val baselineY = h * 0.72f
            val pipeThickness = 7.dp.toPx()
            val obstacleRadius = 22.dp.toPx()
            val centerX = w * 0.5f
            val peakY = baselineY - (obstacleRadius * 1.7f)

            // Obstruction
            drawCircle(
                color = ElectricAmber.copy(alpha = if (isDark) 0.15f else 0.12f),
                radius = obstacleRadius,
                center = Offset(centerX, baselineY - obstacleRadius)
            )
            drawCircle(
                color = ElectricAmber,
                radius = obstacleRadius,
                center = Offset(centerX, baselineY - obstacleRadius),
                style = Stroke(width = 1.5.dp.toPx())
            )
            // Center cross
            drawLine(
                color = ElectricAmber,
                start = Offset(centerX - 6.dp.toPx(), baselineY - obstacleRadius),
                end = Offset(centerX + 6.dp.toPx(), baselineY - obstacleRadius),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = ElectricAmber,
                start = Offset(centerX, baselineY - obstacleRadius - 6.dp.toPx()),
                end = Offset(centerX, baselineY - obstacleRadius + 6.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )

            // Mark positions
            val spreadPx = w * 0.28f
            val mark1X = centerX - spreadPx
            val mark3X = centerX + spreadPx

            // Conduit Path
            val pipePath = Path().apply {
                moveTo(20.dp.toPx(), baselineY)
                lineTo(mark1X, baselineY)
                quadraticTo((mark1X + centerX) / 2f, baselineY, centerX, peakY)
                quadraticTo((centerX + mark3X) / 2f, baselineY, mark3X, baselineY)
                lineTo(w - 20.dp.toPx(), baselineY)
            }

            drawPath(
                path = pipePath,
                color = pipeOutline,
                style = Stroke(width = pipeThickness, cap = StrokeCap.Round)
            )
            drawPath(
                path = pipePath,
                color = pipeCore,
                style = Stroke(width = pipeThickness * 0.35f, cap = StrokeCap.Round)
            )

            // Mark 1 (Left - Arrow)
            drawMarkCallout(
                x = mark1X,
                y = baselineY,
                label = "Mark 1",
                measurement = FractionFormatter.formatFractionOnly(result.mark1Left),
                bendpointText = "${result.outerAngle.toInt()}° (Arrow)",
                color = ConduitCyan,
                badgeBg = surfaceColor,
                textColor = onSurfaceColor,
                textMeasurer = textMeasurer,
                isAbove = false
            )

            // Center Mark (Mark 2 - Notch)
            drawMarkCallout(
                x = centerX,
                y = peakY,
                label = "Center",
                measurement = FractionFormatter.formatFractionOnly(result.mark2Center),
                bendpointText = "${result.centerAngle.toInt()}° (Notch)",
                color = ElectricAmber,
                badgeBg = surfaceColor,
                textColor = onSurfaceColor,
                textMeasurer = textMeasurer,
                isAbove = true
            )

            // Mark 3 (Right - Arrow)
            drawMarkCallout(
                x = mark3X,
                y = baselineY,
                label = "Mark 3",
                measurement = FractionFormatter.formatFractionOnly(result.mark3Right),
                bendpointText = "${result.outerAngle.toInt()}° (Arrow)",
                color = ConduitCyan,
                badgeBg = surfaceColor,
                textColor = onSurfaceColor,
                textMeasurer = textMeasurer,
                isAbove = false
            )

            // Height rise guide
            val dimX = centerX + obstacleRadius + 12.dp.toPx()
            drawLine(
                color = onSurfaceVariantColor.copy(alpha = 0.6f),
                start = Offset(dimX, baselineY),
                end = Offset(dimX, peakY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
            )
            val hText = "Rise: ${FractionFormatter.formatFractionOnly(result.obstacleHeight)}"
            val hLayout = textMeasurer.measure(
                text = AnnotatedString(hText),
                style = TextStyle(color = onSurfaceVariantColor, fontSize = 10.sp)
            )
            drawText(
                textLayoutResult = hLayout,
                topLeft = Offset(dimX + 4.dp.toPx(), (baselineY + peakY) / 2f - 6.dp.toPx())
            )
        }
    }
}

/**
 * Offset Diagram (Minimal CAD / Blueprint Style)
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun OffsetDiagram(
    result: OffsetResult,
    conduitType: ConduitType,
    conduitSize: ConduitSize,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    val pipeOutline = if (isDark) Color(0xFFE4E4E7) else Color(0xFF27272A)
    val pipeCore = if (isDark) Color(0xFFFFFFFF) else Color(0xFF71717A)
    val gridColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(surfaceColor, RoundedCornerShape(8.dp))
            .border(1.dp, outlineColor, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawBlueprintGrid(w, h, gridColor)

            val pipeThickness = 7.dp.toPx()
            val lowerY = h * 0.74f
            val upperY = h * 0.28f
            val mark1X = w * 0.28f
            val mark2X = w * 0.70f

            // Wall/Obstacle Step Plane
            val stepPath = Path().apply {
                moveTo(mark1X + (mark2X - mark1X) * 0.45f, lowerY + 16.dp.toPx())
                lineTo(mark1X + (mark2X - mark1X) * 0.45f, upperY + 20.dp.toPx())
                lineTo(w - 16.dp.toPx(), upperY + 20.dp.toPx())
            }
            drawPath(
                path = stepPath,
                color = onSurfaceVariantColor.copy(alpha = 0.25f),
                style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
            )

            // Conduit Path
            val pipePath = Path().apply {
                moveTo(20.dp.toPx(), lowerY)
                lineTo(mark1X, lowerY)
                lineTo(mark2X, upperY)
                lineTo(w - 20.dp.toPx(), upperY)
            }

            drawPath(
                path = pipePath,
                color = pipeOutline,
                style = Stroke(width = pipeThickness, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = pipePath,
                color = pipeCore,
                style = Stroke(width = pipeThickness * 0.35f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Mark 1
            drawMarkCallout(
                x = mark1X,
                y = lowerY,
                label = "Mark 1",
                measurement = FractionFormatter.formatFractionOnly(result.mark1),
                bendpointText = "${result.angle.toInt()}° (Arrow)",
                color = ElectricAmber,
                badgeBg = surfaceColor,
                textColor = onSurfaceColor,
                textMeasurer = textMeasurer,
                isAbove = false
            )

            // Mark 2
            drawMarkCallout(
                x = mark2X,
                y = upperY,
                label = "Mark 2",
                measurement = FractionFormatter.formatFractionOnly(result.mark2),
                bendpointText = "${result.angle.toInt()}° (Flip 180°)",
                color = ConduitCyan,
                badgeBg = surfaceColor,
                textColor = onSurfaceColor,
                textMeasurer = textMeasurer,
                isAbove = true
            )

            // Distance dimension line
            val midX = (mark1X + mark2X) / 2f
            val midY = (lowerY + upperY) / 2f
            drawLine(
                color = PrecisionEmerald,
                start = Offset(mark1X, lowerY - 12.dp.toPx()),
                end = Offset(mark2X, upperY - 12.dp.toPx()),
                strokeWidth = 1.2.dp.toPx()
            )
            val distText = "Distance: ${FractionFormatter.formatFractionOnly(result.distanceBetweenBends)}"
            val distLayout = textMeasurer.measure(
                text = AnnotatedString(distText),
                style = TextStyle(color = PrecisionEmerald, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
            )
            drawText(
                textLayoutResult = distLayout,
                topLeft = Offset(midX - 36.dp.toPx(), midY - 24.dp.toPx())
            )

            // Rise text
            val dimX = w - 24.dp.toPx()
            drawLine(
                color = onSurfaceVariantColor.copy(alpha = 0.5f),
                start = Offset(dimX, lowerY),
                end = Offset(dimX, upperY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
            )
            val riseText = "Rise: ${FractionFormatter.formatFractionOnly(result.offsetDepth)}"
            val riseLayout = textMeasurer.measure(
                text = AnnotatedString(riseText),
                style = TextStyle(color = onSurfaceVariantColor, fontSize = 10.sp)
            )
            drawText(
                textLayoutResult = riseLayout,
                topLeft = Offset(dimX - 58.dp.toPx(), (lowerY + upperY) / 2f - 6.dp.toPx())
            )
        }
    }
}

/**
 * 90° Stub with Kick Diagram (Minimal CAD / Blueprint Style)
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun KickDiagram(
    result: KickResult,
    conduitType: ConduitType,
    conduitSize: ConduitSize,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    val pipeOutline = if (isDark) Color(0xFFE4E4E7) else Color(0xFF27272A)
    val pipeCore = if (isDark) Color(0xFFFFFFFF) else Color(0xFF71717A)
    val gridColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(surfaceColor, RoundedCornerShape(8.dp))
            .border(1.dp, outlineColor, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawBlueprintGrid(w, h, gridColor)

            val pipeThickness = 7.dp.toPx()
            val stubX = w * 0.22f
            val bottomY = h * 0.76f
            val topStubY = h * 0.22f
            val cornerRadius = 22.dp.toPx()
            val kickStartX = w * 0.58f
            val kickRisePx = 28.dp.toPx()
            val kickEndY = bottomY - kickRisePx
            val endX = w - 20.dp.toPx()

            val pipePath = Path().apply {
                moveTo(stubX, topStubY)
                lineTo(stubX, bottomY - cornerRadius)
                quadraticTo(stubX, bottomY, stubX + cornerRadius, bottomY)
                lineTo(kickStartX, bottomY)
                lineTo(endX, kickEndY)
            }

            drawPath(
                path = pipePath,
                color = pipeOutline,
                style = Stroke(width = pipeThickness, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = pipePath,
                color = pipeCore,
                style = Stroke(width = pipeThickness * 0.35f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Stub Height line
            drawLine(
                color = onSurfaceVariantColor.copy(alpha = 0.6f),
                start = Offset(stubX - 16.dp.toPx(), topStubY),
                end = Offset(stubX - 16.dp.toPx(), bottomY),
                strokeWidth = 1.dp.toPx()
            )
            val stubText = "Stub: ${FractionFormatter.formatFractionOnly(result.stubHeight)}"
            val stubLayout = textMeasurer.measure(
                text = AnnotatedString(stubText),
                style = TextStyle(color = onSurfaceVariantColor, fontSize = 9.sp)
            )
            drawText(
                textLayoutResult = stubLayout,
                topLeft = Offset(4.dp.toPx(), (topStubY + bottomY) / 2f - 6.dp.toPx())
            )

            // Mark 1
            drawMarkCallout(
                x = stubX,
                y = bottomY - cornerRadius,
                label = "Mark 1",
                measurement = FractionFormatter.formatFractionOnly(result.stubMark),
                bendpointText = "90° (Take-up -${FractionFormatter.formatFractionOnly(result.takeUpDeduct)})",
                color = ElectricAmber,
                badgeBg = surfaceColor,
                textColor = onSurfaceColor,
                textMeasurer = textMeasurer,
                isAbove = true
            )

            // Kick Mark
            drawMarkCallout(
                x = kickStartX,
                y = bottomY,
                label = "Kick Mark",
                measurement = FractionFormatter.formatFractionOnly(result.kickMark),
                bendpointText = "${result.kickAngle.toInt()}° (Rise ${FractionFormatter.formatFractionOnly(result.kickRise)})",
                color = PrecisionEmerald,
                badgeBg = surfaceColor,
                textColor = onSurfaceColor,
                textMeasurer = textMeasurer,
                isAbove = false
            )
        }
    }
}



/**
 * Blueprint grid drawing helper (Minimal hairline)
 */
private fun DrawScope.drawBlueprintGrid(width: Float, height: Float, gridColor: Color) {
    val step = 20.dp.toPx()
    var x = step
    while (x < width) {
        drawLine(color = gridColor, start = Offset(x, 0f), end = Offset(x, height), strokeWidth = 0.5f)
        x += step
    }
    var y = step
    while (y < height) {
        drawLine(color = gridColor, start = Offset(0f, y), end = Offset(width, y), strokeWidth = 0.5f)
        y += step
    }
}

/**
 * Mark Callout Helper (Minimal)
 */
@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawMarkCallout(
    x: Float,
    y: Float,
    label: String,
    measurement: String,
    bendpointText: String,
    color: Color,
    badgeBg: Color,
    textColor: Color,
    textMeasurer: TextMeasurer,
    isAbove: Boolean
) {
    val tickLength = 10.dp.toPx()
    val lineStartY = if (isAbove) y - 3.dp.toPx() else y + 3.dp.toPx()
    val lineEndY = if (isAbove) y - tickLength - 6.dp.toPx() else y + tickLength + 6.dp.toPx()

    drawLine(
        color = color,
        start = Offset(x, lineStartY),
        end = Offset(x, lineEndY),
        strokeWidth = 1.5.dp.toPx()
    )
    drawCircle(
        color = color,
        radius = 2.5.dp.toPx(),
        center = Offset(x, y)
    )

    val labelText = "$label: $measurement\n$bendpointText"
    val layout = textMeasurer.measure(
        text = AnnotatedString(labelText),
        style = TextStyle(
            color = textColor,
            fontSize = 9.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            lineHeight = 11.sp
        )
    )

    val badgeW = layout.size.width + 10.dp.toPx()
    val badgeH = layout.size.height + 4.dp.toPx()
    val badgeX = (x - badgeW / 2f).coerceIn(4.dp.toPx(), size.width - badgeW - 4.dp.toPx())
    val badgeY = if (isAbove) lineEndY - badgeH - 2.dp.toPx() else lineEndY + 2.dp.toPx()

    drawRoundRect(
        color = badgeBg,
        topLeft = Offset(badgeX, badgeY),
        size = Size(badgeW, badgeH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
    )
    drawRoundRect(
        color = color.copy(alpha = 0.6f),
        topLeft = Offset(badgeX, badgeY),
        size = Size(badgeW, badgeH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
        style = Stroke(width = 0.8.dp.toPx())
    )

    drawText(
        textLayoutResult = layout,
        topLeft = Offset(badgeX + 5.dp.toPx(), badgeY + 2.dp.toPx())
    )
}
