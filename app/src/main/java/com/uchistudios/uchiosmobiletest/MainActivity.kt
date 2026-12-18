package com.uchistudios.uchiosmobiletest

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(12, 16, 28))
        }

        val title = TextView(this).apply {
            text = "UCHI OS"
            textSize = 34f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }
        val subtitle = TextView(this).apply {
            text = "MOBILE TEST  •  v0.1.0"
            textSize = 14f
            setTextColor(Color.rgb(150, 190, 255))
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 28)
        }
        val status = TextView(this).apply {
            text = "Тестовая мобильная оболочка запущена"
            textSize = 16f
            setTextColor(Color.rgb(225, 232, 245))
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        setContentView(root)
    }
}
