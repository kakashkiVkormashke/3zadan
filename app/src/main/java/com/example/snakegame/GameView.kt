package com.example.snakegame

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.SystemClock
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.abs
import kotlin.math.min

class GameView(context: Context, attrs: AttributeSet? = null) :
    SurfaceView(context, attrs), SurfaceHolder.Callback, Runnable {

    companion object { private const val MOVE_DELAY = 10 }

    private val snake = Snake()
    private val lock = Any()
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var gameThread: Thread? = null
    private var surfaceReady = false
    private var active = false
    @Volatile private var running = false
    private var downX = 0f
    private var downY = 0f
    private var tapRestarts = false

    init { holder.addCallback(this) }

    fun setActive(value: Boolean) {
        active = value
        refreshThread()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true
        refreshThread()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        refreshThread()
    }

    private fun refreshThread() {
        if (active && surfaceReady) {
            if (gameThread != null) return
            running = true
            gameThread = Thread(this, "SnakeGame").also { it.start() }
        } else {
            running = false
            gameThread?.join()
            gameThread = null
        }
    }

    override fun run() {
        var moveCounter = 0
        while (running) {
            synchronized(lock) {
                if (tapRestarts) {
                    snake.reset()
                    tapRestarts = false
                    moveCounter = 0
                }
                moveCounter++
                if (moveCounter >= MOVE_DELAY) {
                    snake.update()
                    moveCounter = 0
                }
                val canvas = holder.lockCanvas()
                if (canvas != null) {
                    try {
                        drawGame(canvas)
                    } finally {
                        holder.unlockCanvasAndPost(canvas)
                    }
                }
            }
            SystemClock.sleep(16)
        }
    }

    private fun drawGame(canvas: Canvas) {
        canvas.drawColor(Color.rgb(13, 23, 45))
        val size = min(canvas.width - 24 * density, canvas.height - 96 * density)
        if (size <= 0f) return
        val cell = size / Snake.SIZE
        val left = (canvas.width - size) / 2
        val top = (canvas.height - size) / 2
        val right = left + size
        val bottom = top + size

        paint.color = Color.rgb(27, 38, 58)
        canvas.drawRect(left, top, right, bottom, paint)
        paint.color = Color.rgb(86, 100, 122)
        paint.strokeWidth = 0.6f * density
        for (index in 0..Snake.SIZE) {
            val line = index * cell
            canvas.drawLine(left + line, top, left + line, bottom, paint)
            canvas.drawLine(left, top + line, right, top + line, paint)
        }

        snake.food?.let { (x, y) ->
            paint.color = Color.rgb(241, 72, 81)
            canvas.drawCircle(left + (x + .5f) * cell, top + (y + .5f) * cell, cell * .38f, paint)
        }
        for ((index, segment) in snake.body.withIndex()) {
            val x = left + segment.first * cell
            val y = top + segment.second * cell
            paint.color = if (index == 0) Color.rgb(178, 240, 73) else Color.rgb(50, 180, 90)
            val gap = cell * .08f
            val radius = cell * .22f
            canvas.drawRoundRect(x + gap, y + gap, x + cell - gap, y + cell - gap, radius, radius, paint)
        }

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2 * density
        paint.color = if (snake.gameOver) Color.rgb(247, 76, 80) else Color.rgb(89, 190, 246)
        canvas.drawRect(left, top, right, bottom, paint)
        paint.style = Paint.Style.FILL

        paint.setShadowLayer(3 * density, 0f, density, Color.BLACK)
        drawText(canvas, context.getString(R.string.score, snake.score), left, top - 13 * density, 22f, false)
        paint.clearShadowLayer()
        drawText(canvas, context.getString(R.string.swipe), canvas.width / 2f, bottom + 27 * density, 14f, true)
        if (snake.gameOver || snake.gameWin) {
            val middle = (top + bottom) / 2f
            paint.color = Color.argb(230, 15, 23, 41)
            canvas.drawRect(left + 8 * density, middle - 34 * density, right - 8 * density, middle + 38 * density, paint)
            if (snake.gameOver) {
                paint.style = Paint.Style.STROKE
                paint.color = Color.rgb(247, 76, 80)
                canvas.drawRect(left + 8 * density, middle - 34 * density, right - 8 * density, middle + 38 * density, paint)
                paint.style = Paint.Style.FILL
            }
            drawText(canvas, context.getString(if (snake.gameWin) R.string.win else R.string.game_over),
                canvas.width / 2f, middle, 25f, true)
            drawText(canvas, context.getString(R.string.again), canvas.width / 2f, middle + 25 * density, 13f, true)
        }
    }

    private fun drawText(canvas: Canvas, text: String, x: Float, y: Float, size: Float, center: Boolean) {
        paint.color = Color.WHITE
        paint.textSize = size * density
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT
        canvas.drawText(text, x, y, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX = event.x; downY = event.y }
            MotionEvent.ACTION_UP -> {
                val dx = event.x - downX
                val dy = event.y - downY
                val swipe = maxOf(abs(dx), abs(dy)) >= 15 * density
                synchronized(lock) {
                    if (snake.gameOver || snake.gameWin) {
                        if (!swipe) tapRestarts = true
                    } else if (swipe) {
                        snake.turn(if (abs(dx) > abs(dy)) {
                            if (dx > 0) Direction.RIGHT else Direction.LEFT
                        } else {
                            if (dy > 0) Direction.DOWN else Direction.UP
                        })
                    }
                }
                if (!swipe) performClick()
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
