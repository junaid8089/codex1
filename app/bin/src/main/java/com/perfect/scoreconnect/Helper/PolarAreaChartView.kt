package com.perfect.scoreconnect.Helper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

class PolarAreaChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E1E8F0")
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D3DCE7")
        style = Paint.Style.STROKE
        strokeWidth = 1.4f
    }
    private val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F8DED")
        style = Paint.Style.FILL
        alpha = 210
    }
    private val completedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#19A879")
        style = Paint.Style.FILL
        alpha = 220
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8A97A8")
        textSize = 26f
    }
    private val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6F7D8E")
        textSize = 24f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }

    private var pendingPercent = 0f
    private var completedPercent = 0f

    fun setValues(pending: Double, completed: Double) {
        val total = pending + completed
        pendingPercent = if (total > 0) (pending / total).toFloat() else 0f
        completedPercent = if (total > 0) (completed / total).toFloat() else 0f
        val tooltip = "Pending (${formatPercent(pendingPercent)}), Completed (${formatPercent(completedPercent)})"
        contentDescription = tooltip
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tooltipText = tooltip
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        textPaint.textSize = 13f * density
        legendPaint.textSize = 12f * density
        val legendTop = height - (28f * density)
        val chartHeight = legendTop - (8f * density)
        val widthCenter = width / 2f
        val heightCenter = chartHeight / 2f
        val radius = min(width, chartHeight.toInt()) * 0.42f

        for (i in 1..5) {
            canvas.drawCircle(widthCenter, heightCenter, radius * i / 5f, gridPaint)
        }
        canvas.drawLine(widthCenter, heightCenter - radius, widthCenter, heightCenter + radius, axisPaint)
        canvas.drawLine(widthCenter - radius, heightCenter, widthCenter + radius, heightCenter, axisPaint)

        textPaint.textAlign = Paint.Align.CENTER
        val labels = arrayOf("20", "40", "60", "80", "100")
        for (i in labels.indices) {
            val labelRadius = radius * (i + 1) / labels.size
            canvas.drawText(labels[i], widthCenter, heightCenter - labelRadius + 8f, textPaint)
        }

        if (pendingPercent == 0f && completedPercent == 0f) {
            drawLegend(canvas, density, legendTop)
            return
        }

        val pendingRadius = radius * pendingPercent.coerceAtLeast(0.16f)
        val completedRadius = radius * completedPercent.coerceAtLeast(0.16f)
        val pendingOval = RectF(
            widthCenter - pendingRadius,
            heightCenter - pendingRadius,
            widthCenter + pendingRadius,
            heightCenter + pendingRadius
        )
        val completedOval = RectF(
            widthCenter - completedRadius,
            heightCenter - completedRadius,
            widthCenter + completedRadius,
            heightCenter + completedRadius
        )

        canvas.drawArc(pendingOval, -90f, 180f, true, pendingPaint)
        canvas.drawArc(completedOval, 90f, 180f, true, completedPaint)
        drawLegend(canvas, density, legendTop)
    }

    private fun drawLegend(canvas: Canvas, density: Float, y: Float) {
        val dotSize = 9f * density
        val firstX = 8f * density
        val secondX = width * 0.48f
        val baseline = y + (dotSize * 1.05f)

        canvas.drawRoundRect(RectF(firstX, y, firstX + dotSize, y + dotSize), 2f * density, 2f * density, pendingPaint)
        legendPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Pending (${formatPercent(pendingPercent)})", firstX + dotSize + (6f * density), baseline, legendPaint)

        canvas.drawRoundRect(RectF(secondX, y, secondX + dotSize, y + dotSize), 2f * density, 2f * density, completedPaint)
        canvas.drawText("Completed (${formatPercent(completedPercent)})", secondX + dotSize + (6f * density), baseline, legendPaint)
    }

    private fun formatPercent(value: Float): String {
        return String.format(java.util.Locale.US, "%.2f%%", value * 100f)
    }
}
