package com.uchistudios.uchiosmobiletest

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var progressText: TextView
    private lateinit var progressFill: View
    private lateinit var startButton: TextView
    private lateinit var eye: BootEye
    private var booting = false
    private var progress = 0

    private val bootSteps = listOf(
        "Проверка виртуального ядра Uchi OS...",
        "Запуск системных служб...",
        "Подготовка интерфейса...",
        "Загрузка компонентов...",
        "Почти готово..."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 12, 27)
        window.navigationBarColor = Color.rgb(8, 12, 27)
        showWelcome()
    }

    private fun baseScreen(): FrameLayout {
        root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(8, 12, 27)) }
        root.addView(GlowBackground(this), FrameLayout.LayoutParams(-1, -1))
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(28))
        }
        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        return root
    }

    private fun showWelcome() {
        baseScreen()
        content.addView(label("UCHI STUDIOS", 12, Color.rgb(174, 202, 255), true))
        content.addView(label("UCHI OS", 40, Color.WHITE, true))
        content.addView(label("MOBILE TEST  •  v0.3.0", 12, Color.rgb(182, 205, 255), true))
        val panel = glassPanel()
        panel.orientation = LinearLayout.VERTICAL
        panel.gravity = Gravity.CENTER
        panel.setPadding(dp(20), dp(24), dp(20), dp(24))
        panel.addView(label("Добро пожаловать", 23, Color.WHITE, true))
        panel.addView(label("Мобильная оболочка Uchi OS", 14, Color.rgb(213, 224, 248), true))
        content.addView(panel, LinearLayout.LayoutParams(-1, dp(132)).apply { topMargin = dp(30) })

        val eyeCard = glassPanel()
        eyeCard.orientation = LinearLayout.VERTICAL
        eyeCard.gravity = Gravity.CENTER
        eye = BootEye(this)
        eyeCard.addView(eye, LinearLayout.LayoutParams(dp(112), dp(82)))
        eyeCard.addView(label("СИСТЕМНОЕ ЯДРО", 10, Color.rgb(184, 207, 255), true))
        content.addView(eyeCard, LinearLayout.LayoutParams(-1, dp(142)).apply { topMargin = dp(16) })

        startButton = label("▶   ЗАПУСТИТЬ UCHI OS", 15, Color.WHITE, true).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(54, 105, 235), Color.rgb(94, 76, 210))
            ).apply { cornerRadius = dp(22).toFloat() }
            setPadding(dp(16), dp(17), dp(16), dp(17))
            elevation = dp(8).toFloat()
            setOnClickListener { startBoot() }
        }
        content.addView(startButton, LinearLayout.LayoutParams(-1, dp(58)).apply { topMargin = dp(24) })
        content.addView(label("LIQUID GLASS  •  ANDROID TEST BUILD", 10, Color.rgb(155, 177, 220), true))
    }

    private fun startBoot() {
        if (booting) return
        booting = true
        progress = 0
        baseScreen()
        eye = BootEye(this)
        content.addView(label("UCHI OS", 30, Color.WHITE, true))
        content.addView(eye, LinearLayout.LayoutParams(dp(170), dp(130)).apply { topMargin = dp(24) })
        statusText = label(bootSteps[0], 14, Color.rgb(220, 230, 255), true)
        content.addView(statusText, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(18) })
        val track = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                setColor(Color.argb(55, 255, 255, 255))
                cornerRadius = dp(8).toFloat()
            }
        }
        progressFill = View(this).apply {
            background = GradientDrawable().apply {
                setColor(Color.rgb(117, 170, 255))
                cornerRadius = dp(8).toFloat()
            }
        }
        track.addView(progressFill, FrameLayout.LayoutParams(0, -1))
        content.addView(track, LinearLayout.LayoutParams(-1, dp(9)).apply { topMargin = dp(12) })
        progressText = label("0%", 12, Color.rgb(185, 207, 255), true)
        content.addView(progressText, LinearLayout.LayoutParams(-1, dp(34)).apply { topMargin = dp(8) })
        runBootStep(track)
    }

    private fun runBootStep(track: FrameLayout) {
        if (!booting) return
        progress = (progress + 4).coerceAtMost(100)
        progressText.text = "$progress%"
        statusText.text = bootSteps[((progress / 20).coerceAtMost(4))]
        track.post {
            val width = (track.width * progress / 100f).toInt()
            progressFill.layoutParams = FrameLayout.LayoutParams(width, -1)
            progressFill.requestLayout()
        }
        if (progress >= 100) {
            handler.postDelayed({
                booting = false
                showSystemHome()
            }, 650)
        } else {
            handler.postDelayed({ runBootStep(track) }, 115)
        }
    }

    private fun showSystemHome() {
        baseScreen()
        content.addView(label("UCHI OS", 32, Color.WHITE, true))
        content.addView(label("Рабочий стол", 14, Color.rgb(185, 207, 255), true))
        val panel = glassPanel()
        panel.orientation = LinearLayout.VERTICAL
        panel.gravity = Gravity.CENTER
        panel.addView(label("Система запущена", 22, Color.WHITE, true))
        panel.addView(label("Добро пожаловать в Uchi OS Mobile Test", 13, Color.rgb(210, 224, 250), true))
        content.addView(panel, LinearLayout.LayoutParams(-1, dp(142)).apply { topMargin = dp(28) })
        val info = glassPanel()
        info.orientation = LinearLayout.VERTICAL
        info.setPadding(dp(18), dp(16), dp(18), dp(16))
        info.addView(label("●  Ядро: тестовый режим", 13, Color.rgb(151, 245, 204), false))
        info.addView(label("●  Интерфейс: активен", 13, Color.WHITE, false))
        info.addView(label("●  Службы: демонстрация", 13, Color.WHITE, false))
        content.addView(info, LinearLayout.LayoutParams(-1, dp(116)).apply { topMargin = dp(16) })
        val restart = label("↻   ПЕРЕЗАГРУЗИТЬ СИСТЕМУ", 14, Color.WHITE, true).apply {
            background = glassBackground()
            setPadding(dp(12), dp(16), dp(12), dp(16))
            setOnClickListener { showWelcome() }
        }
        content.addView(restart, LinearLayout.LayoutParams(-1, dp(56)).apply { topMargin = dp(24) })
    }

    private fun label(textValue: String, size: Int, color: Int, centered: Boolean) =
        TextView(this).apply {
            text = textValue
            textSize = size.toFloat()
            setTextColor(color)
            gravity = if (centered) Gravity.CENTER else Gravity.CENTER_VERTICAL
        }

    private fun glassBackground() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.argb(82, 255, 255, 255), Color.argb(30, 180, 205, 255))
    ).apply {
        cornerRadius = dp(22).toFloat()
        setStroke(dp(1), Color.argb(110, 230, 241, 255))
    }

    private fun glassPanel() = LinearLayout(this).apply {
        background = glassBackground()
        elevation = dp(7).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private class BootEye(context: Activity) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var closed = false
        private val blink = object : Runnable {
            override fun run() {
                closed = true
                invalidate()
                postDelayed({
                    closed = false
                    invalidate()
                    postDelayed(this, 1900)
                }, 140)
            }
        }
        init { postDelayed(blink, 900) }
        private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val rx = width * 0.36f
            val ry = if (closed) dp(2).toFloat() else height * 0.30f
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(65, 110, 170, 255)
            canvas.drawOval(cx-rx-dp(5), cy-ry-dp(5), cx+rx+dp(5), cy+ry+dp(5), paint)
            paint.shader = RadialGradient(cx, cy, rx, intArrayOf(Color.WHITE, Color.rgb(151, 204, 255), Color.rgb(48, 112, 235)), null, Shader.TileMode.CLAMP)
            canvas.drawOval(cx-rx, cy-ry, cx+rx, cy+ry, paint)
            paint.shader = null
            if (!closed) {
                paint.color = Color.rgb(12, 30, 65)
                canvas.drawCircle(cx, cy, height * 0.19f, paint)
                paint.color = Color.WHITE
                canvas.drawCircle(cx-dp(9), cy-dp(10), dp(7).toFloat(), paint)
            } else {
                paint.color = Color.WHITE
                paint.strokeWidth = dp(4).toFloat()
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(cx-rx, cy, cx+rx, cy, paint)
            }
        }
    }

    private class GlowBackground(context: Activity) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            val w = width.toFloat()
            val h = height.toFloat()
            glow(canvas, w * .12f, h * .22f, w * .72f, Color.argb(95, 55, 110, 255))
            glow(canvas, w * .92f, h * .62f, w * .68f, Color.argb(72, 0, 205, 220))
            glow(canvas, w * .45f, h * .92f, w * .55f, Color.argb(55, 130, 85, 255))
        }
        private fun glow(canvas: Canvas, x: Float, y: Float, radius: Float, color: Int) {
            paint.shader = RadialGradient(x, y, radius, intArrayOf(color, Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
            canvas.drawCircle(x, y, radius, paint)
            paint.shader = null
        }
    }
}