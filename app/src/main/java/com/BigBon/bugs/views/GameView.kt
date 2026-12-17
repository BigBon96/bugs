package com.BigBon.bugs.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.BigBon.bugs.models.Bug
import com.BigBon.bugs.models.BugType
import com.BigBon.bugs.models.BugSkin
import kotlin.math.sqrt

/**
 * View для отрисовки игрового поля с жуками.
 * Поддерживает скины — цвет, размер, текстура, тип усиков.
 */
class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val bugs = mutableListOf<Bug>()
    private val bugsLock = Any()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    var onBugClickListener: ((Bug) -> Unit)? = null
    var onMissClickListener: (() -> Unit)? = null

    var skin: BugSkin = BugSkin()
        set(value) {
            field = value
            invalidate()
        }

    init {
        paint.style = Paint.Style.FILL
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = 3f
    }

    fun setBugs(newBugs: List<Bug>) {
        synchronized(bugsLock) {
            bugs.clear()
            bugs.addAll(newBugs)
        }
        invalidate()
    }

    fun addBug(bug: Bug) {
        synchronized(bugsLock) {
            bugs.add(bug)
        }
        invalidate()
    }

    fun removeBug(bug: Bug) {
        synchronized(bugsLock) {
            bugs.remove(bug)
        }
        invalidate()
    }

    fun clearBugs() {
        synchronized(bugsLock) {
            bugs.clear()
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val bugsCopy = synchronized(bugsLock) { bugs.toList() }

        bugsCopy.forEach { bug ->
            try {
                drawBug(canvas, bug)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun drawBug(canvas: Canvas, bug: Bug) {
        val baseRadius = bug.size
        val radius = baseRadius * skin.sizeScale
        val bodyColor = skin.getColor(bug.type)

        // Тело жука
        paint.color = bodyColor
        paint.style = Paint.Style.FILL
        canvas.drawCircle(bug.x, bug.y, radius, paint)

        // Текстура
        when (skin.texture) {
            "stripe" -> drawStripeTexture(canvas, bug, radius)
            "spots" -> drawSpotsTexture(canvas, bug, radius)
            "solid" -> {} // без текстуры
        }

        // Контур
        strokePaint.color = darkenColor(bodyColor, 0.6f)
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = radius * 0.08f
        canvas.drawCircle(bug.x, bug.y, radius, strokePaint)

        // Усики
        strokePaint.color = Color.BLACK
        strokePaint.strokeWidth = when (skin.antennaType) {
            "thick" -> radius * 0.12f
            "curly" -> radius * 0.06f
            else -> radius * 0.08f
        }
        strokePaint.style = Paint.Style.STROKE

        drawAntenna(canvas, bug, radius)

        // Глаза
        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        val eyeRadius = radius * 0.15f
        val eyeOffsetX = radius * 0.25f
        canvas.drawCircle(bug.x - eyeOffsetX, bug.y, eyeRadius, paint)
        canvas.drawCircle(bug.x + eyeOffsetX, bug.y, eyeRadius, paint)

        // Зрачки
        paint.color = Color.BLACK
        val pupilRadius = radius * 0.08f
        canvas.drawCircle(bug.x - eyeOffsetX, bug.y, pupilRadius, paint)
        canvas.drawCircle(bug.x + eyeOffsetX, bug.y, pupilRadius, paint)
    }

    private fun drawStripeTexture(canvas: Canvas, bug: Bug, radius: Float) {
        paint.color = darkenColor(skin.getColor(bug.type), 0.7f)
        paint.style = Paint.Style.FILL
        // Три полоски поперёк тела
        for (i in -1..1) {
            val offset = i * radius * 0.5f
            val stripeWidth = radius * 0.12f
            canvas.drawOval(
                bug.x - radius * 0.8f,
                bug.y + offset - stripeWidth,
                bug.x + radius * 0.8f,
                bug.y + offset + stripeWidth,
                paint
            )
        }
    }

    private fun drawSpotsTexture(canvas: Canvas, bug: Bug, radius: Float) {
        paint.color = darkenColor(skin.getColor(bug.type), 0.5f)
        paint.style = Paint.Style.FILL
        // Пять точек на теле
        val spots = listOf(
            Pair(-0.4f, -0.3f),
            Pair(0.4f, -0.3f),
            Pair(0.0f, 0.0f),
            Pair(-0.3f, 0.4f),
            Pair(0.3f, 0.4f)
        )
        spots.forEach { (dx, dy) ->
            canvas.drawCircle(
                bug.x + dx * radius,
                bug.y + dy * radius,
                radius * 0.12f,
                paint
            )
        }
    }

    private fun drawAntenna(canvas: Canvas, bug: Bug, radius: Float) {
        val baseOffsetX = radius * 0.3f
        val baseOffsetY = -radius * 0.3f
        val tipOffsetX = radius * 0.7f
        val tipOffsetY = -radius * 0.9f

        when (skin.antennaType) {
            "thick" -> {
                // Толстые усики — прямые линии с увеличенной толщиной
                strokePaint.strokeWidth = radius * 0.12f
                canvas.drawLine(
                    bug.x - baseOffsetX, bug.y + baseOffsetY,
                    bug.x - tipOffsetX, bug.y + tipOffsetY,
                    strokePaint
                )
                canvas.drawLine(
                    bug.x + baseOffsetX, bug.y + baseOffsetY,
                    bug.x + tipOffsetX, bug.y + tipOffsetY,
                    strokePaint
                )
            }
            "curly" -> {
                // Вьющиеся усики — квадратичные кривые Безье
                strokePaint.strokeWidth = radius * 0.06f
                val path1 = android.graphics.Path().apply {
                    moveTo(bug.x - baseOffsetX, bug.y + baseOffsetY)
                    quadTo(
                        bug.x - tipOffsetX * 0.5f, bug.y + tipOffsetY * 0.5f,
                        bug.x - tipOffsetX, bug.y + tipOffsetY
                    )
                }
                canvas.drawPath(path1, strokePaint)
                val path2 = android.graphics.Path().apply {
                    moveTo(bug.x + baseOffsetX, bug.y + baseOffsetY)
                    quadTo(
                        bug.x + tipOffsetX * 0.5f, bug.y + tipOffsetY * 0.5f,
                        bug.x + tipOffsetX, bug.y + tipOffsetY
                    )
                }
                canvas.drawPath(path2, strokePaint)
            }
            else -> {
                // Тонкие прямые усики
                strokePaint.strokeWidth = radius * 0.08f
                canvas.drawLine(
                    bug.x - baseOffsetX, bug.y + baseOffsetY,
                    bug.x - tipOffsetX, bug.y + tipOffsetY,
                    strokePaint
                )
                canvas.drawLine(
                    bug.x + baseOffsetX, bug.y + baseOffsetY,
                    bug.x + tipOffsetX, bug.y + tipOffsetY,
                    strokePaint
                )
            }
        }
    }

    private fun darkenColor(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val touchX = event.x
            val touchY = event.y
            val scale = skin.sizeScale

            var bugClicked = false
            var clickedBug: Bug? = null

            synchronized(bugsLock) {
                bugs.toList().forEach { bug ->
                    val hitRadius = bug.size * scale
                    val distance = sqrt(
                        ((touchX - bug.x) * (touchX - bug.x) + (touchY - bug.y) * (touchY - bug.y)).toDouble()
                    ).toFloat()

                    if (distance <= hitRadius && !bugClicked) {
                        clickedBug = bug
                        bugClicked = true
                    }
                }
            }

            if (bugClicked && clickedBug != null) {
                onBugClickListener?.invoke(clickedBug!!)
            } else {
                onMissClickListener?.invoke()
            }

            return true
        }
        return super.onTouchEvent(event)
    }
}
