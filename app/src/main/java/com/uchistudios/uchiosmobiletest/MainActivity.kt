package com.uchistudios.uchiosmobiletest

import android.app.Activity
import android.content.Intent
import android.provider.Settings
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
import android.widget.ScrollView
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
    private var android17Style = false
    private val prefs by lazy { getSharedPreferences("uchi_os_settings", MODE_PRIVATE) }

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
        android17Style = prefs.getBoolean("android17_style", false)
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
        content.gravity = Gravity.TOP
        content.addView(label("UCHI OS", 30, Color.WHITE, true))
        content.addView(label("Рабочий стол  •  Mobile", 13, Color.rgb(185, 207, 255), true))
        val quick = glassPanel()
        quick.orientation = LinearLayout.VERTICAL
        quick.setPadding(dp(14), dp(14), dp(14), dp(14))
        quick.addView(label("БЫСТРЫЕ НАСТРОЙКИ", 11, Color.rgb(185, 207, 255), false))
        val wifi = actionButton("◉   Wi-Fi и интернет", "Открыть системные настройки Wi-Fi") {
            openSystemPage(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY), Intent(Settings.ACTION_WIFI_SETTINGS))
        }
        quick.addView(wifi, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
        val settings = actionButton("⚙   Все настройки", "Wi-Fi, Bluetooth, экран, звук и другое") { showSettings() }
        quick.addView(settings, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
        content.addView(quick, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(20) })

        val apps = glassPanel()
        apps.orientation = LinearLayout.VERTICAL
        apps.setPadding(dp(14), dp(14), dp(14), dp(14))
        apps.addView(label("ПРИЛОЖЕНИЯ", 11, Color.rgb(185, 207, 255), false))
        apps.addView(actionButton("☎   Телефон", "Открыть набор номера") {
            openSystemPage(Intent(Intent.ACTION_DIAL))
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        apps.addView(actionButton("✉   Сообщения", "Открыть SMS") {
            openSystemPage(Intent(Intent.ACTION_VIEW).apply { type = "vnd.android-dir/mms-sms" })
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(7) })
        apps.addView(actionButton("▣   Камера", "Открыть камеру устройства") {
            openSystemPage(Intent("android.media.action.IMAGE_CAPTURE"))
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(7) })
        content.addView(apps, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })

        content.addView(label("Стиль интерфейса: " + currentStyleName(), 12, Color.rgb(195, 211, 245), true),
            LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(10) })
        content.addView(actionButton("↻   Перезагрузить Uchi OS", "Вернуться к экрану запуска") {
            showWelcome()
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
    }

    private fun showSettings() {
        baseScreen()
        content.gravity = Gravity.TOP
        content.addView(actionButton("‹   Назад", "Вернуться на рабочий стол") { showSystemHome() },
            LinearLayout.LayoutParams(-1, dp(48)))
        content.addView(label("Настройки", 30, Color.WHITE, false),
            LinearLayout.LayoutParams(-1, dp(58)).apply { topMargin = dp(12) })
        content.addView(label("Настрой Uchi OS под себя", 13, Color.rgb(185, 207, 255), false))
        addSettingsSection("СЕТЬ И ПОДКЛЮЧЕНИЯ")
        addSettingsItem("Wi-Fi и интернет", "Управление Wi-Fi в системной панели Android") {
            openSystemPage(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY), Intent(Settings.ACTION_WIFI_SETTINGS))
        }
        addSettingsItem("Bluetooth", "Подключение беспроводных устройств") {
            openSystemPage(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }
        addSettingsItem("Режим полёта и сеть", "Системные параметры подключения") {
            openSystemPage(Intent(Settings.ACTION_WIRELESS_SETTINGS))
        }
        addSettingsSection("ВНЕШНИЙ ВИД")
        addSettingsItem("Стиль интерфейса", "Сейчас: " + currentStyleName() + " • Нажми, чтобы переключить") {
            android17Style = !android17Style
            prefs.edit().putBoolean("android17_style", android17Style).apply()
            showSettings()
        }
        addSettingsItem("Экран и яркость", "Яркость, размер текста и поворот экрана") {
            openSystemPage(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }
        addSettingsItem("Звук и вибрация", "Громкость и звуковые параметры") {
            openSystemPage(Intent(Settings.ACTION_SOUND_SETTINGS))
        }
        addSettingsSection("УСТРОЙСТВО")
        addSettingsItem("Батарея", "Состояние и энергосбережение") {
            openSystemPage(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS), Intent("android.intent.action.POWER_USAGE_SUMMARY"))
        }
        addSettingsItem("Приложения", "Разрешения и установленные приложения") {
            openSystemPage(Intent(Settings.ACTION_APPLICATION_SETTINGS))
        }
        addSettingsItem("Память", "Хранилище устройства") {
            openSystemPage(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS), Intent(Settings.ACTION_SETTINGS))
        }
        addSettingsItem("О телефоне", "Версия Android и сведения об устройстве") {
            openSystemPage(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS), Intent(Settings.ACTION_SETTINGS))
        }
        addSettingsSection("СИСТЕМА UCHI OS")
        addSettingsItem("Перезапустить оболочку", "Повторить демонстрационную загрузку") { showWelcome() }
    }

    private fun addSettingsSection(title: String) {
        content.addView(label(title, 11, Color.rgb(145, 190, 255), false),
            LinearLayout.LayoutParams(-1, dp(38)).apply { topMargin = dp(13) })
    }

    private fun addSettingsItem(title: String, subtitle: String, action: () -> Unit) {
        val card = glassPanel()
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(dp(14), dp(10), dp(14), dp(10))
        card.addView(label(title, 15, Color.WHITE, false))
        card.addView(label(subtitle, 11, Color.rgb(190, 207, 239), false))
        card.setOnClickListener { action() }
        content.addView(card, LinearLayout.LayoutParams(-1, dp(66)).apply { topMargin = dp(7) })
    }

    private fun actionButton(title: String, description: String, action: () -> Unit): TextView =
        label(title, 14, Color.WHITE, false).apply {
            contentDescription = description
            background = if (android17Style) android17Background() else glassBackground()
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setOnClickListener { action() }
        }

    private fun currentStyleName() = if (android17Style) "Android 17" else "Liquid Glass"

    private fun openSystemPage(primary: Intent, fallback: Intent? = null) {
        try {
            startActivity(primary)
        } catch (_: Exception) {
            if (fallback != null) {
                try { startActivity(fallback) } catch (_: Exception) {
                    android.widget.Toast.makeText(this, "Этот раздел недоступен на устройстве", android.widget.Toast.LENGTH_SHORT).show()
                }
            } else {
                android.widget.Toast.makeText(this, "Этот раздел недоступен на устройстве", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun android17Background() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.rgb(38, 55, 82), Color.rgb(26, 38, 61))
    ).apply {
        cornerRadius = dp(28).toFloat()
        setStroke(dp(1), Color.argb(150, 150, 190, 255))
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