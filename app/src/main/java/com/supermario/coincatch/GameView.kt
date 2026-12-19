package com.supermario.coincatch

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.random.Random

class GameView(context: Context, private val onExit: () -> Unit) : View(context) {
    private data class Coin(var x: Float, var y: Float, var speed: Float, var radius: Float)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val coins = mutableListOf<Coin>()
    private val random = Random(System.currentTimeMillis())
    private var score = 0
    private var level = 1
    private var playerX = 0f
    private var targetX = 0f
    private var lastTime = 0L
    private var spawnTimer = 0f
    private var gameOver = false
    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density

    init { isFocusable = true }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        if (playerX == 0f) { playerX = w / 2f; targetX = playerX }

        val now = System.nanoTime()
        val dt = if (lastTime == 0L) 0f else ((now - lastTime) / 1_000_000_000f).coerceIn(0f, 0.04f)
        lastTime = now

        drawBackground(canvas, w, h)
        if (!gameOver) updateGame(dt, w, h)
        drawCoins(canvas)
        drawPlayer(canvas, playerX, h - dp(112f))
        drawHud(canvas, w)
        postInvalidateOnAnimation()
    }

    private fun updateGame(dt: Float, w: Float, h: Float) {
        playerX += (targetX - playerX) * minOf(1f, dt * 13f)
        playerX = playerX.coerceIn(dp(28f), w - dp(28f))
        spawnTimer += dt
        val interval = max(0.32f, 1.05f - (level - 1) * 0.075f)
        if (spawnTimer >= interval) {
            spawnTimer = 0f
            val radius = dp(random.nextInt(13, 19).toFloat())
            coins += Coin(random.nextFloat() * (w - 2 * radius) + radius,
                -radius, dp(random.nextInt(170, 240).toFloat() + (level - 1) * 27f), radius)
        }
        val iterator = coins.iterator()
        while (iterator.hasNext()) {
            val coin = iterator.next()
            coin.y += coin.speed * dt
            val playerY = h - dp(112f)
            if (coin.y + coin.radius >= playerY - dp(35f) &&
                coin.y - coin.radius <= playerY + dp(32f) &&
                kotlin.math.abs(coin.x - playerX) < coin.radius + dp(23f)) {
                score++
                val newLevel = score / 10 + 1
                if (newLevel > level) level = newLevel
                iterator.remove()
            } else if (coin.y - coin.radius > h) iterator.remove()
        }
    }

    private fun drawBackground(c: Canvas, w: Float, h: Float) {
        paint.shader = LinearGradient(0f, 0f, 0f, h, Color.rgb(39, 151, 235), Color.rgb(173, 231, 255), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, paint); paint.shader = null
        paint.color = Color.WHITE
        drawCloud(c, w * .18f, h * .20f); drawCloud(c, w * .72f, h * .30f)
        paint.color = Color.rgb(87, 190, 100)
        c.drawCircle(w * .12f, h * .78f, w * .25f, paint)
        c.drawCircle(w * .84f, h * .80f, w * .30f, paint)
        paint.color = Color.rgb(45, 153, 75)
        c.drawRect(0f, h * .84f, w, h, paint)
        paint.color = Color.rgb(119, 76, 43)
        c.drawRect(0f, h * .91f, w, h, paint)
        paint.color = Color.rgb(78, 184, 73)
        c.drawRect(0f, h * .84f, w, h * .87f, paint)
        paint.color = Color.rgb(255, 255, 255)
        paint.textSize = dp(12f)
        c.drawText("★", w * .08f, h * .60f, paint)
        c.drawText("★", w * .88f, h * .56f, paint)
    }

    private fun drawCloud(c: Canvas, x: Float, y: Float) {
        paint.color = Color.WHITE
        c.drawCircle(x, y, dp(20f), paint)
        c.drawCircle(x + dp(22f), y - dp(9f), dp(25f), paint)
        c.drawCircle(x + dp(47f), y, dp(19f), paint)
        c.drawRoundRect(x - dp(8f), y, x + dp(55f), y + dp(17f), dp(10f), dp(10f), paint)
    }

    private fun drawCoins(c: Canvas) {
        coins.forEach {
            paint.color = Color.rgb(180, 112, 0); c.drawCircle(it.x, it.y, it.radius + dp(2f), paint)
            paint.color = Color.rgb(255, 204, 35); c.drawCircle(it.x, it.y, it.radius, paint)
            paint.color = Color.rgb(255, 239, 128); paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(2f); c.drawCircle(it.x, it.y, it.radius * .68f, paint)
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(174, 105, 0); paint.textAlign = Paint.Align.CENTER
            paint.textSize = it.radius * 1.25f; c.drawText("$", it.x, it.y + it.radius * .42f, paint)
        }
    }

    private fun drawPlayer(c: Canvas, x: Float, y: Float) {
        val s = dp(1f)
        // Original cartoon plumber-style hero, drawn with vector shapes.
        paint.color = Color.rgb(190, 35, 35)
        c.drawRoundRect(x - 19*s, y - 49*s, x + 19*s, y - 36*s, 5*s, 5*s, paint)
        c.drawRoundRect(x - 15*s, y - 58*s, x + 17*s, y - 43*s, 5*s, 5*s, paint)
        paint.color = Color.rgb(255, 190, 135); c.drawCircle(x, y - 29*s, 15*s, paint)
        paint.color = Color.rgb(190, 35, 35); c.drawRoundRect(x - 16*s, y - 17*s, x + 16*s, y + 18*s, 7*s, 7*s, paint)
        paint.color = Color.rgb(35, 86, 194); c.drawRoundRect(x - 14*s, y - 5*s, x + 14*s, y + 21*s, 5*s, 5*s, paint)
        paint.color = Color.YELLOW; c.drawCircle(x - 7*s, y - 4*s, 2.5f*s, paint); c.drawCircle(x + 7*s, y - 4*s, 2.5f*s, paint)
        paint.color = Color.rgb(255, 190, 135); c.drawCircle(x - 17*s, y - 1*s, 6*s, paint); c.drawCircle(x + 17*s, y - 1*s, 6*s, paint)
        paint.color = Color.rgb(93, 52, 30); c.drawRoundRect(x - 17*s, y + 17*s, x - 1*s, y + 26*s, 4*s, 4*s, paint)
        c.drawRoundRect(x + 1*s, y + 17*s, x + 17*s, y + 26*s, 4*s, 4*s, paint)
        paint.color = Color.WHITE; c.drawCircle(x + 5*s, y - 32*s, 3*s, paint)
        paint.color = Color.BLACK; c.drawCircle(x + 6*s, y - 32*s, 1.5f*s, paint)
    }

    private fun drawHud(c: Canvas, w: Float) {
        paint.color = Color.argb(205, 12, 35, 79)
        c.drawRoundRect(dp(12f), dp(14f), w - dp(12f), dp(68f), dp(18f), dp(18f), paint)
        paint.color = Color.WHITE; paint.textSize = dp(18f); paint.typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        c.drawText("COINS  $score", dp(27f), dp(39f), paint)
        c.drawText("LEVEL  $level", dp(27f), dp(59f), paint)
        val bx = w - dp(78f); val by = dp(24f)
        paint.color = Color.rgb(214, 59, 59)
        c.drawRoundRect(bx, by, w - dp(20f), by + dp(34f), dp(10f), dp(10f), paint)
        paint.color = Color.WHITE; paint.textSize = dp(13f); paint.textAlign = Paint.Align.CENTER
        c.drawText("EXIT", (bx + w - dp(20f))/2f, by + dp(22f), paint)
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.argb(180, 255, 255, 255); paint.textSize = dp(12f)
        c.drawText("Touch left / right to move", dp(18f), hForHint(), paint)
    }

    private fun hForHint() = height - dp(24f)

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val w = width.toFloat()
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                if (event.action == MotionEvent.ACTION_DOWN && event.y < dp(75f) && event.x > w - dp(100f)) {
                    onExit(); return true
                }
                targetX = event.x.coerceIn(dp(28f), w - dp(28f))
                return true
            }
            MotionEvent.ACTION_UP -> return true
        }
        return true
    }
}
