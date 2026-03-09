package com.example.expensetracker.charts

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.expensetracker.R
import com.example.expensetracker.utils.Constants
import kotlin.math.min

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var data: Map<String, Double> = emptyMap()
    private var total: Double = 0.0
    private val rectF = RectF()

    private val colors = listOf(
        R.color.food,
        R.color.shopping,
        R.color.transport,
        R.color.bills,
        R.color.entertainment,
        R.color.health,
        R.color.education,
        R.color.other
    ).map { context.getColor(it) }

    init {
        textPaint.apply {
            color = context.getColor(R.color.black)
            textSize = 40f
            textAlign = Paint.Align.CENTER
        }

        centerTextPaint.apply {
            color = context.getColor(R.color.gray_dark)
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
    }

    fun setData(categoryTotals: Map<String, Double>) {
        this.data = categoryTotals
        this.total = categoryTotals.values.sum()
        invalidate()
        requestLayout()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (data.isEmpty() || total == 0.0) {
            drawEmptyState(canvas)
            return
        }

        val width = width.toFloat()
        val height = height.toFloat()
        val radius = min(width, height) * 0.4f
        val centerX = width / 2
        val centerY = height / 2

        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        var startAngle = 0f

        // Draw pie slices
        data.entries.forEachIndexed { index, entry ->
            val sweepAngle = (entry.value / total * 360).toFloat()

            paint.color = colors[index % colors.size]
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)

            startAngle += sweepAngle
        }

        // Draw center circle (donut hole)
        paint.color = context.getColor(R.color.white)
        canvas.drawCircle(centerX, centerY, radius * 0.5f, paint)

        // Draw total in center
        canvas.drawText(
            "Total",
            centerX,
            centerY - 20f,
            centerTextPaint
        )

        canvas.drawText(
            String.format("$%.0f", total),
            centerX,
            centerY + 30f,
            textPaint
        )
    }

    private fun drawEmptyState(canvas: Canvas) {
        val width = width.toFloat()
        val height = height.toFloat()
        val centerX = width / 2
        val centerY = height / 2

        paint.color = context.getColor(R.color.gray_light)
        paint.style = Paint.Style.FILL

        val radius = min(width, height) * 0.3f
        canvas.drawCircle(centerX, centerY, radius, paint)

        paint.color = context.getColor(R.color.gray_medium)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawCircle(centerX, centerY, radius, paint)

        centerTextPaint.color = context.getColor(R.color.gray_medium)
        canvas.drawText(
            "No Data",
            centerX,
            centerY,
            centerTextPaint
        )
    }
}