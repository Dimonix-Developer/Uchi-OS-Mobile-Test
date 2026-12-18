package com.uchistudios.uchiosmobiletest

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 13, 27)
        window.navigationBarColor = Color.rgb(9, 13, 27)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(9, 13, 27)) }
        root.addView(GlowBackground(this), FrameLayout.LayoutParams(-1, -1))

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(44), dp(24), dp(28))
        }

        content.addView(TextView(this).apply {
            text = "UCHI STUDIOS"
            textSize = 12f
            letterSpacing = 0.24f
            setTextColor(Color.rgb(185, 207, 255))
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(28)))

        content.addView(TextView(this).apply {
            text = "UCHI OS"
            textSize = 38f
            letterSpacing = 0.08f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setShadowLayer(22f, 0f, 0f, Color.argb(110, 125, 165, 255))
        }, LinearLayout.LayoutParams(-1, dp(62)).apply { topMargin = dp(8) })

        content.addView(TextView(this).apply {
            text = "MOBILE TEST  •  v0.2.0"
            textSize = 12f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(190, 211, 255))
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(30)))

        val hero = glassPanel().apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(22), dp(26), dp(22), dp(26))
        }
        hero.addView(TextView(this).apply {
            text = "Добро пожаловать"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(42)))
        hero.addView(TextView(this).apply {
            text = "Твоя мобильная оболочка Uchi OS"
            textSize = 14f
            setTextColor(Color.rgb(211, 222, 245))
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(36)).apply { topMargin = dp(4) })
        content.addView(hero, LinearLayout.LayoutParams(-1, dp(154)).apply { topMargin = dp(34) })

        val status = glassPanel().apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(12))
        }
        status.addView(View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(113, 245, 190))
            }
        }, LinearLayout.LayoutParams(dp(9), dp(9)))
        status.addView(TextView(this).apply {
            text = "Система готова к тестированию"
            textSize = 13f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, dp(32), 1f).apply { leftMargin = dp(12) })
        content.addView(status, LinearLayout.LayoutParams(-1, dp(64)).apply { topMargin = dp(16) })

        content.addView(TextView(this).apply {
            text = "LIQUID GLASS INTERFACE"
            textSize = 10f
            letterSpacing = 0.2f
            setTextColor(Color.argb(170, 190, 208, 245))
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(34)).apply { topMargin = dp(24) })

        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun glassPanel() = LinearLayout(this).apply {
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.argb(76, 255, 255, 255), Color.argb(28, 180, 205, 255), Color.argb(42, 255, 255, 255))
        ).apply {
            cornerRadius = dp(28).toFloat()
            setStroke(dp(1), Color.argb(105, 235, 244, 255))
        }
        elevation = dp(8).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private class GlowBackground(context: Activity) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            glow(canvas, w * 0.12f, h * 0.22f, w * 0.72f, Color.argb(95, 55, 110, 255))
            glow(canvas, w * 0.92f, h * 0.62f, w * 0.68f, Color.argb(72, 0, 205, 220))
            glow(canvas, w * 0.45f, h * 0.92f, w * 0.55f, Color.argb(55, 130, 85, 255))
        }
        private fun glow(canvas: Canvas, x: Float, y: Float, radius: Float, color: Int) {
            paint.shader = RadialGradient(x, y, radius, intArrayOf(color, Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
            canvas.drawCircle(x, y, radius, paint)
            paint.shader = null
        }
    }
}
