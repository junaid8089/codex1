package com.perfect.scoreconnect.Helper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.ceil
import kotlin.math.max

/**
 * Single widget that renders the "Complete Vs Pending" dashboard chart for
 * multiple categories (Call / Site verification / Site Visit) and can switch,
 * in place, between two visual modes driven by [setMode]:
 *  - Count mode: a vertical grouped/stacked bar per category (Completed
 *    stacked below Pending) against a numeric Y axis.
 *  - Percentage mode: a horizontal bar per category showing that category's
 *    completed percentage, one distinct color per category.
 *
 * Both modes share the same [CategoryData] list - callers only ever set the
 * data once via [setCategories] and toggle [setMode] afterwards; no separate
 * widgets are needed for the two views.
 */
class CategoryBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class CategoryData(val label: String, val completed: Double, val pending: Double)

    // Reference design for this widget: completed = blue, pending = red/pink
    // (distinct from the green/blue convention used elsewhere in the app, e.g.
    // the To Do List progress bar - this chart follows its own reference image).
    private val completedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F8DED")
        style = Paint.Style.FILL
    }
    private val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EE6C8C")
        style = Paint.Style.FILL
    }

    // Distinct per-category colors used only in percentage mode (no completed/
    // pending split shown there - one bar per category).
    private val percentColors = listOf(
        Color.parseColor("#F2994A"),
        Color.parseColor("#4D6FF5"),
        Color.parseColor("#27AE60")
    )

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E1E8F0")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D3DCE7")
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6F7D8E")
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4D5B6B")
    }

    // Count mode and Percentage mode are backed by two different dashboard APIs
    // (count details vs percentage details), so each mode keeps its own data set -
    // switching the toggle never mixes numbers from the other endpoint.
    private var countCategories: List<CategoryData> = emptyList()
    private var percentCategories: List<CategoryData> = emptyList()
    private var percentageMode = false

    /** Data for Count mode (stacked bar), sourced from the count/details API. */
    fun setCountCategories(data: List<CategoryData>) {
        countCategories = data
        if (!percentageMode) invalidate()
    }

    /** Data for Percentage mode (horizontal bar), sourced from the percentage API. */
    fun setPercentCategories(data: List<CategoryData>) {
        percentCategories = data
        if (percentageMode) invalidate()
    }

    fun setMode(percentage: Boolean) {
        if (percentageMode == percentage) return
        percentageMode = percentage
        invalidate()
    }

    fun setDarkMode(isDark: Boolean) {
        val labelColor = if (isDark) "#8FA3BB" else "#6F7D8E"
        val valueColor = if (isDark) "#C7D4E2" else "#4D5B6B"
        val gridColor = if (isDark) "#23405C" else "#E1E8F0"
        val axisColor = if (isDark) "#2C4A68" else "#D3DCE7"
        labelPaint.color = Color.parseColor(labelColor)
        valuePaint.color = Color.parseColor(valueColor)
        gridPaint.color = Color.parseColor(gridColor)
        axisPaint.color = Color.parseColor(axisColor)
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredHeight = (220f * resources.displayMetrics.density).toInt()
        val measuredHeight = resolveSize(desiredHeight, heightMeasureSpec)
        val measuredWidth = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(measuredWidth, measuredHeight)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        labelPaint.textSize = 12f * density
        valuePaint.textSize = 11f * density

        if (percentageMode) {
            if (percentCategories.isEmpty()) return
            drawPercentageChart(canvas, density)
        } else {
            if (countCategories.isEmpty()) return
            drawCountChart(canvas, density)
        }
    }

    // ── Count mode: vertical stacked bars, one per category ──────────────
    private fun drawCountChart(canvas: Canvas, density: Float) {
        val leftAxisWidth = 28f * density
        val bottomLabelHeight = 22f * density
        val top = 10f * density
        val bottom = height - bottomLabelHeight
        val chartTop = top
        val chartBottom = bottom
        val chartLeft = leftAxisWidth
        val chartRight = width - (10f * density)
        val chartHeight = max(0f, chartBottom - chartTop)
        val chartWidth = max(0f, chartRight - chartLeft)

        val maxTotal = countCategories.maxOfOrNull { it.completed + it.pending } ?: 0.0
        val axisMax = niceAxisMax(maxTotal)
        val steps = 5
        val stepValue = axisMax / steps

        // Horizontal gridlines + Y axis labels
        valuePaint.textAlign = Paint.Align.RIGHT
        for (i in 0..steps) {
            val y = chartBottom - (chartHeight * i / steps)
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint)
            canvas.drawText(formatAxisValue(stepValue * i), chartLeft - (6f * density), y + (4f * density), valuePaint)
        }
        canvas.drawLine(chartLeft, chartBottom, chartRight, chartBottom, axisPaint)

        // Bars
        val slot = chartWidth / countCategories.size
        val barWidth = (slot * 0.42f).coerceAtMost(48f * density)
        labelPaint.textAlign = Paint.Align.CENTER
        countCategories.forEachIndexed { index, cat ->
            val centerX = chartLeft + slot * index + slot / 2f
            val barLeft = centerX - barWidth / 2f
            val barRight = centerX + barWidth / 2f

            val completedHeight = if (axisMax > 0) (chartHeight * (cat.completed / axisMax)).toFloat() else 0f
            val pendingHeight = if (axisMax > 0) (chartHeight * (cat.pending / axisMax)).toFloat() else 0f

            val completedTop = chartBottom - completedHeight
            canvas.drawRect(RectF(barLeft, completedTop, barRight, chartBottom), completedPaint)

            val pendingTop = completedTop - pendingHeight
            canvas.drawRect(RectF(barLeft, pendingTop, barRight, completedTop), pendingPaint)

            canvas.drawText(cat.label, centerX, height - (5f * density), labelPaint)
        }
    }

    // ── Percentage mode: one horizontal bar per category ──────────────────
    private fun drawPercentageChart(canvas: Canvas, density: Float) {
        val leftLabelWidth = (96f * density).coerceAtMost(width * 0.4f)
        val chartLeft = leftLabelWidth + (8f * density)
        val chartRight = width - (46f * density)
        val chartWidth = max(0f, chartRight - chartLeft)
        val rowCount = percentCategories.size
        val rowGap = 14f * density
        val barHeight = ((height - rowGap * (rowCount + 1)) / rowCount).coerceAtMost(28f * density)
        val corner = 6f * density

        labelPaint.textAlign = Paint.Align.LEFT
        valuePaint.textAlign = Paint.Align.LEFT

        percentCategories.forEachIndexed { index, cat ->
            val top = rowGap + index * (barHeight + rowGap)
            val total = cat.completed + cat.pending
            val completedPercent = if (total > 0) (cat.completed * 100.0 / total) else 0.0
            // When completed is 0 and there IS data (pending is 100% of the
            // total), a plain "% complete" bar would be zero-width and
            // effectively invisible. Show it explicitly instead: a full-width
            // bar in the pending color, labeled 100%.
            val fullyPending = total > 0 && cat.completed <= 0.0

            canvas.drawText(
                cat.label,
                4f * density,
                top + barHeight / 2f + (4f * density),
                labelPaint
            )

            if (fullyPending) {
                canvas.drawRoundRect(RectF(chartLeft, top, chartRight, top + barHeight), corner, corner, pendingPaint)
                canvas.drawText(
                    "100%",
                    chartRight + (8f * density),
                    top + barHeight / 2f + (4f * density),
                    valuePaint
                )
            } else {
                val barWidth = (chartWidth * (completedPercent / 100.0)).toFloat()
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = percentColors[index % percentColors.size]
                    style = Paint.Style.FILL
                }
                if (barWidth > 0f) {
                    canvas.drawRoundRect(RectF(chartLeft, top, chartLeft + barWidth, top + barHeight), corner, corner, paint)
                }
                canvas.drawText(
                    "${completedPercent.toInt()}%",
                    chartLeft + barWidth + (8f * density),
                    top + barHeight / 2f + (4f * density),
                    valuePaint
                )
            }
        }
    }

    private fun niceAxisMax(maxValue: Double): Double {
        if (maxValue <= 0) return 50.0
        val roundedUp = ceil(maxValue / 10.0) * 10.0
        return max(roundedUp, 10.0)
    }

    private fun formatAxisValue(value: Double): String {
        return if (value == value.toLong().toDouble()) value.toLong().toString() else String.format(java.util.Locale.US, "%.0f", value)
    }
}
