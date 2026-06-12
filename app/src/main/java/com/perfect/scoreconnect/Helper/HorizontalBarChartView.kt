package com.perfect.scoreconnect.Helper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import android.widget.TextView
import kotlin.math.max

class HorizontalBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F8DED")
        style = Paint.Style.FILL
    }
    private val completedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#19A879")
        style = Paint.Style.FILL
    }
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
        textSize = 24f
    }
    private val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6F7D8E")
        textSize = 18f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4D5B6B")
        textSize = 22f
    }

    private var pendingPercent = 0.0
    private var completedPercent = 0.0
    private var tooltipMessage = "Pending 0.00%, Completed 0.00%"
    private var tooltipWindow: PopupWindow? = null

    init {
        isClickable = true
        isFocusable = true
        setOnClickListener { showValueTooltip() }
    }

    fun setValues(pending: Double, completed: Double) {
        val total = pending + completed
        pendingPercent = if (total > 0) ((pending * 100) / total).coerceIn(0.0, 100.0) else 0.0
        completedPercent = if (total > 0) ((completed * 100) / total).coerceIn(0.0, 100.0) else 0.0
        tooltipMessage = "Pending ${formatPercent(pendingPercent)}, Completed ${formatPercent(completedPercent)}"
        contentDescription = tooltipMessage
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tooltipText = tooltipMessage
        }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredHeight = (174f * resources.displayMetrics.density).toInt()
        val measuredHeight = resolveSize(desiredHeight, heightMeasureSpec)
        val measuredWidth = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(measuredWidth, measuredHeight)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        labelPaint.textSize = 13f * density
        valuePaint.textSize = 12f * density
        legendPaint.textSize = 11f * density

        val leftLabelWidth = (92f * density).coerceAtMost(width * 0.38f)
        val chartLeft = leftLabelWidth + (8f * density)
        val chartRight = width - (12f * density)
        val chartWidth = max(0f, chartRight - chartLeft)
        val top = 8f * density
        val barHeight = 20f * density
        val firstBarTop = 24f * density
        val secondBarTop = 58f * density
        val corner = 5f * density
        val axisY = secondBarTop + barHeight + (14f * density)
        val valueY = axisY + (22f * density)
        val legendY = valueY + (20f * density)

        for (i in 0..5) {
            val x = chartLeft + (chartWidth * i / 5f)
            canvas.drawLine(x, top, x, axisY, gridPaint)
        }
        canvas.drawLine(chartLeft, axisY, chartRight, axisY, axisPaint)

        labelPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Pending", chartLeft - (8f * density), firstBarTop + (14f * density), labelPaint)
        canvas.drawText("Completed", chartLeft - (8f * density), secondBarTop + (14f * density), labelPaint)

        drawBar(canvas, chartLeft, firstBarTop, chartWidth, barHeight, pendingPercent, pendingPaint, corner)
        drawBar(canvas, chartLeft, secondBarTop, chartWidth, barHeight, completedPercent, completedPaint, corner)

        valuePaint.textAlign = Paint.Align.CENTER
        for (i in 0..5) {
            val value = i * 20
            val x = chartLeft + (chartWidth * i / 5f)
            canvas.drawText("$value%", x, valueY, valuePaint)
        }

        drawLegend(canvas, density, legendY)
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

    private fun drawBar(
        canvas: Canvas,
        left: Float,
        top: Float,
        fullWidth: Float,
        height: Float,
        percent: Double,
        paint: Paint,
        corner: Float
    ) {
        val barWidth = (fullWidth * (percent / 100.0)).toFloat()
        if (barWidth <= 0f) {
            return
        }
        canvas.drawRoundRect(RectF(left, top, left + barWidth, top + height), corner, corner, paint)
    }

    private fun formatPercent(value: Double): String {
        return String.format(java.util.Locale.US, "%.2f%%", value)
    }

    private fun showValueTooltip() {
        tooltipWindow?.dismiss()
        val density = resources.displayMetrics.density
        val tooltipView = TextView(context).apply {
            text = tooltipMessage
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(
                (10 * density).toInt(),
                (7 * density).toInt(),
                (10 * density).toInt(),
                (7 * density).toInt()
            )
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#283747"))
                cornerRadius = 8 * density
            }
        }
        tooltipWindow = PopupWindow(
            tooltipView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            false
        ).apply {
            isOutsideTouchable = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                elevation = 8 * density
            }
            tooltipView.measure(
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            )
            val xOffset = width - tooltipView.measuredWidth
            val yOffset = -(height + tooltipView.measuredHeight + (8 * density).toInt())
            showAsDropDown(this@HorizontalBarChartView, xOffset, yOffset)
            tooltipView.postDelayed({ dismiss() }, 2500)
        }
    }
}
