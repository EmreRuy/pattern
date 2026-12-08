package com.example.pattern.ui.screens.profileScreen.components

import android.text.format.DateFormat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.domain.model.XPDataPoint
import com.example.pattern.ui.components.AppCard
import com.example.pattern.ui.components.CardHeader
import com.example.pattern.ui.components.PageIndicator
import com.example.pattern.ui.theme.AppTheme
import com.example.pattern.ui.theme.Sizes
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.supportingText
import com.example.pattern.ui.utils.currentLocale
import com.example.pattern.ui.utils.formatXp
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/** Room for the labels of the y-axis, which those of the x-axis start after. */
private val YAxisWidth = 36.dp

/** XP earned over the last week, month and year. */
@Composable
fun XPProgressChartCard(
    modifier: Modifier = Modifier,
    weeklyDataPoints: List<XPDataPoint> = emptyList(),
    monthlyDataPoints: List<XPDataPoint> = emptyList(),
    yearlyDataPoints: List<XPDataPoint> = emptyList(),
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val locale = currentLocale()
    val monthFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM", locale) }
    val dayFormatter = remember(locale) {
        // Orders day and month as usual in the locale, e.g. "Dec 8" or "8 Ara".
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMd"), locale)
    }

    AppCard(modifier = modifier) {
        CardHeader(
            icon = rememberVectorPainter(Icons.AutoMirrored.Rounded.ShowChart),
            title = stringResource(R.string.insights_xp_chart_title)
        ) {
            PageIndicator(pageCount = pagerState.pageCount, currentPage = pagerState.currentPage)
        }
        AnimatedContent(
            targetState = pagerState.currentPage,
            // In line with the title above it.
            modifier = Modifier.padding(start = Sizes.icon + Spacing.medium),
            transitionSpec = {
                fadeIn(animationSpec = tween(220, delayMillis = 90)) togetherWith
                        fadeOut(animationSpec = tween(90))
            },
            label = "period"
        ) { page ->
            Text(
                text = when (page) {
                    0 -> stringResource(R.string.insights_weekly)
                    1 -> stringResource(R.string.insights_monthly)
                    else -> stringResource(R.string.insights_yearly)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
        Spacer(Modifier.height(Spacing.large))
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            userScrollEnabled = true,
            pageSpacing = Spacing.content
        ) { page ->
            val currentData = when (page) {
                0 -> weeklyDataPoints
                1 -> monthlyDataPoints
                else -> yearlyDataPoints
            }
            ChartPage(
                dataPoints = currentData,
                dateFormatter = if (page == 2) monthFormatter else dayFormatter,
                accentColor = accentColor
            )
        }
    }
}

@Composable
private fun ChartPage(
    dataPoints: List<XPDataPoint>,
    dateFormatter: DateTimeFormatter,
    accentColor: Color
) {
    val animationProgress = remember { Animatable(0f) }
    var selectedPoint by remember { mutableStateOf<XPDataPoint?>(null) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(dataPoints) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    if (dataPoints.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.insights_no_data),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
    } else {
        Column {
            val currentMax = remember(dataPoints) { dataPoints.maxOfOrNull { it.xpValue }?.toInt() ?: 0 }
            val maxYValue = remember(dataPoints) { (dataPoints.maxOfOrNull { it.xpValue } ?: 0f).coerceAtLeast(100f) * 1.3f }

            // Tooltip / Stat Row
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = selectedPoint != null,
                    enter = fadeIn() + slideInHorizontally(),
                    exit = fadeOut() + slideOutHorizontally()
                ) {
                    selectedPoint?.let { point ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accentColor))
                            Spacer(modifier = Modifier.width(Spacing.small))
                            Text(
                                text = "${point.date.format(dateFormatter)}: ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.supportingText
                            )
                            Text(
                                text = stringResource(R.string.xp_value, point.xpValue.toInt()),
                                style = MaterialTheme.typography.labelMedium.emphasized(),
                                color = accentColor
                            )
                        }
                    }
                }

                if (selectedPoint == null) {
                    Text(
                        text = stringResource(R.string.insights_xp_peak, currentMax),
                        style = MaterialTheme.typography.labelMedium.emphasized(),
                        color = accentColor.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.medium))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                // Y-Axis Labels
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = Spacing.medium),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    val yLabels = listOf(maxYValue, maxYValue * 0.5f, 0f)
                    yLabels.forEach { value ->
                        Text(
                            text = formatXp(value.toInt()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.supportingText
                        )
                    }
                }

                // Chart Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    ChartDrawing(
                        dataPoints = dataPoints,
                        maxYValue = maxYValue,
                        animationProgress = { animationProgress.value },
                        accentColor = accentColor,
                        onPointSelected = { point ->
                            if (selectedPoint != point) {
                                selectedPoint = point
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onRelease = { selectedPoint = null }
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.medium))

            // X-Axis Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = YAxisWidth),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val labels = if (dataPoints.size >= 3) {
                    listOf(dataPoints.first(), dataPoints[dataPoints.size / 2], dataPoints.last())
                } else dataPoints

                labels.forEach { point ->
                    Text(
                        text = point.date.format(dateFormatter),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.supportingText
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartDrawing(
    dataPoints: List<XPDataPoint>,
    maxYValue: Float,
    animationProgress: () -> Float,
    accentColor: Color,
    onPointSelected: (XPDataPoint) -> Unit,
    onRelease: () -> Unit
) {
    var touchX by remember { mutableStateOf<Float?>(null) }
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    val cardColor = AppTheme.extendedColors.card
    val density = LocalDensity.current
    val horizontalPaddingPx = with(density) { 16.dp.toPx() }

    // Use drawWithCache to minimize allocations and path rebuilding
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(dataPoints) {
                detectTapGestures(
                    onPress = { offset ->
                        val width = size.width
                        val drawableWidth = width - (horizontalPaddingPx * 2)

                        touchX = offset.x
                        val index = (((offset.x - horizontalPaddingPx) / drawableWidth) * (dataPoints.size - 1))
                            .roundToInt()
                            .coerceIn(0, dataPoints.size - 1)
                        onPointSelected(dataPoints[index])

                        tryAwaitRelease()
                        touchX = null
                        onRelease()
                    }
                )
            }
            .pointerInput(dataPoints) {
                detectDragGestures(
                    onDragStart = { offset -> touchX = offset.x },
                    onDragEnd = { touchX = null; onRelease() },
                    onDragCancel = { touchX = null; onRelease() },
                    onDrag = { change, _ ->
                        val width = size.width
                        val drawableWidth = width - (horizontalPaddingPx * 2)

                        touchX = change.position.x
                        val index = (((change.position.x - horizontalPaddingPx) / drawableWidth) * (dataPoints.size - 1))
                            .roundToInt()
                            .coerceIn(0, dataPoints.size - 1)
                        onPointSelected(dataPoints[index])
                    }
                )
            }
            .drawWithCache {
                val fillPath = Path()
                val strokePath = Path()

                onDrawBehind {
                    val width = size.width
                    val height = size.height
                    val drawableWidth = width - (horizontalPaddingPx * 2)
                    val drawableHeight = height - (horizontalPaddingPx * 2)
                    val divisor = (dataPoints.size - 1).coerceAtLeast(1).toFloat()

                    // Grid lines
                    drawLine(gridColor, Offset(0f, height * 0.5f), Offset(width, height * 0.5f), strokeWidth = 1.dp.toPx())
                    drawLine(gridColor, Offset(0f, horizontalPaddingPx), Offset(width, horizontalPaddingPx), strokeWidth = 1.dp.toPx())
                    drawLine(gridColor, Offset(0f, height - horizontalPaddingPx), Offset(width, height - horizontalPaddingPx), strokeWidth = 1.dp.toPx())

                    if (dataPoints.size < 2) return@onDrawBehind

                    // Avoid list allocation by using direct drawing loops
                    // Area Fill Path construction
                    fillPath.reset()
                    val progress = animationProgress()
                    val firstPointY = (height - horizontalPaddingPx) - ((dataPoints.first().xpValue / maxYValue) * drawableHeight * progress)
                    fillPath.moveTo(horizontalPaddingPx, height - horizontalPaddingPx)
                    fillPath.lineTo(horizontalPaddingPx, firstPointY)

                    // Main Line Path construction
                    strokePath.reset()
                    strokePath.moveTo(horizontalPaddingPx, firstPointY)

                    for (i in 1 until dataPoints.size) {
                        val prevPoint = dataPoints[i - 1]
                        val currPoint = dataPoints[i]

                        val prevX = horizontalPaddingPx + ((i - 1) / divisor) * drawableWidth
                        val prevY = (height - horizontalPaddingPx) - ((prevPoint.xpValue / maxYValue) * drawableHeight * progress)
                        val currX = horizontalPaddingPx + (i / divisor) * drawableWidth
                        val currY = (height - horizontalPaddingPx) - ((currPoint.xpValue / maxYValue) * drawableHeight * progress)

                        val controlX = prevX + (currX - prevX) / 2

                        fillPath.cubicTo(controlX, prevY, controlX, currY, currX, currY)
                        strokePath.cubicTo(controlX, prevY, controlX, currY, currX, currY)
                    }

                    fillPath.lineTo(horizontalPaddingPx + drawableWidth, height - horizontalPaddingPx)
                    fillPath.close()

                    drawPath(fillPath, Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.2f), Color.Transparent)))
                    drawPath(strokePath, accentColor, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // Interaction indicators
                    touchX?.let { x ->
                        val index = (((x - horizontalPaddingPx) / drawableWidth) * divisor).roundToInt().coerceIn(0, dataPoints.size - 1)
                        val point = dataPoints[index]
                        val pX = horizontalPaddingPx + (index / divisor) * drawableWidth
                        val pY = (height - horizontalPaddingPx) - ((point.xpValue / maxYValue) * drawableHeight * progress)
                        val p = Offset(pX, pY)

                        drawLine(accentColor.copy(alpha = 0.2f), Offset(p.x, horizontalPaddingPx), Offset(p.x, height - horizontalPaddingPx), strokeWidth = 2.dp.toPx())
                        drawCircle(cardColor, 8.dp.toPx(), p)
                        drawCircle(accentColor, 6.dp.toPx(), p)
                    } ?: run {
                        // Pulse on last point
                        val lastPoint = dataPoints.last()
                        val pX = horizontalPaddingPx + drawableWidth
                        val pY = (height - horizontalPaddingPx) - ((lastPoint.xpValue / maxYValue) * drawableHeight * progress)
                        val p = Offset(pX, pY)

                        drawCircle(accentColor.copy(alpha = 0.1f * progress), 12.dp.toPx(), p)
                        drawCircle(accentColor, 5.dp.toPx(), p)
                        drawCircle(cardColor, 2.dp.toPx(), p)
                    }
                }
            }
    ) {}
}
