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
import java.util.Locale

class RangeBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#15334F")
        style = Paint.Style.FILL
        alpha = 170
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3A92EA")
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 22f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    private var pendingPercent = 0.0
    private var completedPercent = 0.0
    private var progressPercent = 0.0
    private var valueLabel = "Pending"
    private var tooltipMessage = "Pending 0.00%"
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
        setProgress("Pending", pendingPercent, Color.parseColor("#3A92EA"))
    }

    fun setProgress(label: String, percent: Double, fillColor: Int) {
        valueLabel = label
        progressPercent = percent.coerceIn(0.0, 100.0)
        fillPaint.color = fillColor
        tooltipMessage = "$valueLabel ${formatPercent(progressPercent)}"
        contentDescription = tooltipMessage
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tooltipText = tooltipMessage
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        val barRight = width.toFloat()
        val barHeight = 28f * density
        val barTop = (height - barHeight) / 2f
        val corner = barHeight / 2f
        val track = RectF(0f, barTop, barRight, barTop + barHeight)

        canvas.drawRoundRect(track, corner, corner, trackPaint)

        val fillWidth = (barRight * (progressPercent / 100.0)).toFloat().coerceAtLeast(if (progressPercent > 0) corner else 0f)
        if (fillWidth > 0f) {
            canvas.drawRoundRect(RectF(0f, barTop, fillWidth, barTop + barHeight), corner, corner, fillPaint)
        }

        val label = formatPercent(progressPercent)
        textPaint.textAlign = Paint.Align.RIGHT
        val textBaseline = barTop + (barHeight / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(label, (fillWidth - (8f * density)).coerceAtLeast(52f * density), textBaseline, textPaint)
    }

    private fun formatPercent(value: Double): String {
        return String.format(Locale.US, "%.2f%%", value)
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
            showAsDropDown(this@RangeBarView, xOffset, yOffset)
            tooltipView.postDelayed({ dismiss() }, 2500)
        }
    }
}
