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

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D4A721")
        style = Paint.Style.FILL
    }
    private val completedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#318B37")
        style = Paint.Style.FILL
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D9F6FA")
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FDFF")
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }

    private var pendingPercent = 0.0
    private var completedPercent = 0.0
    private var tooltipMessage = "Pending 0.00%, Completed 0.00%"
    private var tooltipWindow: PopupWindow? = null

    init {
        isClickable = true
        isFocusable = true
        setOnClickListener {
            showValueTooltip()
        }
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

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height) - 4f
        val left = (width - size) / 2f
        val top = (height - size) / 2f
        val oval = RectF(left, top, left + size, top + size)

        if (pendingPercent == 0.0 && completedPercent == 0.0) {
            canvas.drawOval(oval, emptyPaint)
            canvas.drawOval(oval, strokePaint)
            return
        }

        val pendingSweep = (pendingPercent * 3.6).toFloat()
        canvas.drawArc(oval, -90f, pendingSweep, true, pendingPaint)
        canvas.drawArc(oval, -90f + pendingSweep, (completedPercent * 3.6).toFloat(), true, completedPaint)
        canvas.drawOval(oval, strokePaint)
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
            showAsDropDown(this@PieChartView, xOffset, yOffset)
            tooltipView.postDelayed({ dismiss() }, 2500)
        }
    }
}
