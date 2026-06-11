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
import kotlin.math.min

class TaskCircleChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3A92EA")
        style = Paint.Style.FILL
    }
    private val completedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#19A879")
        style = Paint.Style.FILL
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8EEF5")
        style = Paint.Style.FILL
    }
    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6F7D8E")
        textSize = 20f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    private val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFD")
        style = Paint.Style.FILL
    }

    private var pendingPercent = 0.0
    private var completedPercent = 0.0
    private var isDonut = false
    private var tooltipMessage = "Pending 0.00%, Completed 0.00%"
    private var tooltipWindow: PopupWindow? = null

    init {
        isClickable = true
        isFocusable = true
        setOnClickListener { showValueTooltip() }
    }

    fun setValues(pending: Double, completed: Double, donut: Boolean) {
        val total = pending + completed
        pendingPercent = if (total > 0) ((pending * 100) / total).coerceIn(0.0, 100.0) else 0.0
        completedPercent = if (total > 0) ((completed * 100) / total).coerceIn(0.0, 100.0) else 0.0
        isDonut = donut
        tooltipMessage = "Pending ${formatPercent(pendingPercent)}, Completed ${formatPercent(completedPercent)}"
        contentDescription = tooltipMessage
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tooltipText = tooltipMessage
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density

        val legendHeight = 40f * density
        val availableHeight = height - legendHeight - (8f * density)
        val size = min(width * 0.68f, availableHeight).coerceAtLeast(0f)
        val left = (width - size) / 2f
        val top = 2f * density
        val oval = RectF(left, top, left + size, top + size)

        if (pendingPercent == 0.0 && completedPercent == 0.0) {
            canvas.drawOval(oval, emptyPaint)
            if (isDonut) {
                drawDonutHole(canvas, oval)
            }
            drawLegend(canvas, density, top + size + (8f * density))
            return
        }

        val pendingSweep = (pendingPercent * 3.6).toFloat()
        canvas.drawArc(oval, -90f, pendingSweep, true, pendingPaint)
        canvas.drawArc(oval, -90f + pendingSweep, (completedPercent * 3.6).toFloat(), true, completedPaint)
        canvas.drawOval(oval, dividerPaint)
        if (isDonut) {
            drawDonutHole(canvas, oval)
        }
        drawLegend(canvas, density, top + size + (8f * density))
    }

    private fun drawLegend(canvas: Canvas, density: Float, top: Float) {
        val dotSize = 9f * density
        val firstY = top
        val secondY = top + (18f * density)
        val x = 8f * density
        val textOffset = dotSize + (6f * density)

        canvas.drawRoundRect(RectF(x, firstY, x + dotSize, firstY + dotSize), 2f * density, 2f * density, pendingPaint)
        labelPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Pending (${formatPercent(pendingPercent)})", x + textOffset, firstY + (dotSize * 1.05f), labelPaint)

        canvas.drawRoundRect(RectF(x, secondY, x + dotSize, secondY + dotSize), 2f * density, 2f * density, completedPaint)
        canvas.drawText("Completed (${formatPercent(completedPercent)})", x + textOffset, secondY + (dotSize * 1.05f), labelPaint)
    }

    private fun drawDonutHole(canvas: Canvas, oval: RectF) {
        val radius = oval.width() * 0.34f
        canvas.drawCircle(oval.centerX(), oval.centerY(), radius, holePaint)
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
            showAsDropDown(this@TaskCircleChartView, xOffset, yOffset)
            tooltipView.postDelayed({ dismiss() }, 2500)
        }
    }
}
