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
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        content.setPadding(dp(18), dp(12), dp(18), dp(14))

        val scroll = ScrollView(this).apply { clipToPadding = false; isFillViewport = true }
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(page)
        content.addView(scroll, LinearLayout.LayoutParams(-1, -1))

        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(label("uchi os", 20, Color.WHITE, false), LinearLayout.LayoutParams(0, dp(44), 1f))
        top.addView(actionButton("◉", "Быстрые настройки") { showQuickSettings() }.apply { gravity = Gravity.CENTER; textSize = 20f },
            LinearLayout.LayoutParams(dp(44), dp(42)))
        top.addView(actionButton("⚙", "Настройки") { showSettings() }.apply { gravity = Gravity.CENTER; textSize = 19f },
            LinearLayout.LayoutParams(dp(44), dp(42)).apply { leftMargin = dp(8) })
        page.addView(top)

        page.addView(label("Добро пожаловать", 14, Color.rgb(190,205,235), false),
            LinearLayout.LayoutParams(-1, dp(28)).apply { topMargin = dp(13) })
        val time = label(SimpleDateFormat("HH:mm", Locale.getDefault()).format(java.util.Date()), 54, Color.WHITE, false).apply {
            typeface = android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL)
        }
        page.addView(time, LinearLayout.LayoutParams(-1, dp(62)))
        page.addView(label(SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(java.util.Date()).replaceFirstChar { it.uppercase() }, 14, Color.rgb(196,211,240), false),
            LinearLayout.LayoutParams(-1, dp(26)))

        val widget = glassPanel().apply { orientation = LinearLayout.VERTICAL; setPadding(dp(17), dp(14), dp(17), dp(14)) }
        widget.addView(label("МОЙ ТЕЛЕФОН", 10, Color.rgb(158,190,255), false))
        widget.addView(label("Всё под контролем", 19, Color.WHITE, false), LinearLayout.LayoutParams(-1, dp(32)))
        widget.addView(label("Приложения и настройки всегда под рукой", 12, Color.rgb(197,211,239), false))
        page.addView(widget, LinearLayout.LayoutParams(-1, dp(105)).apply { topMargin = dp(15) })

        page.addView(actionButton("⌕    Поиск в интернете", "Открыть интернет-поиск") {
            openSystemPage(Intent(Intent.ACTION_WEB_SEARCH))
        }.apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(17), 0, dp(17), 0) },
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(13) })

        page.addView(label("Приложения", 18, Color.WHITE, false),
            LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(15) })
        addAppRow(page, listOf(
            AppInfo("☎", "Телефон", Color.rgb(40,190,125)) { openSystemPage(Intent(Intent.ACTION_DIAL)) },
            AppInfo("✉", "Сообщения", Color.rgb(70,145,245)) { openSystemPage(Intent(Intent.ACTION_VIEW).apply { type = "vnd.android-dir/mms-sms" }) },
            AppInfo("▣", "Камера", Color.rgb(130,115,235)) { openSystemPage(Intent("android.media.action.IMAGE_CAPTURE")) },
            AppInfo("▧", "Фото", Color.rgb(225,115,145)) { openSystemPage(Intent(Intent.ACTION_VIEW).apply { type = "image/*" }) }
        ))
        addAppRow(page, listOf(
            AppInfo("◎", "Браузер", Color.rgb(55,155,220)) { openSystemPage(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))) },
            AppInfo("♫", "Музыка", Color.rgb(220,90,120)) { Toast.makeText(this, "Музыкальное приложение пока не добавлено", Toast.LENGTH_SHORT).show() },
            AppInfo("▦", "Файлы", Color.rgb(190,145,80)) { openSystemPage(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS), Intent(Settings.ACTION_SETTINGS)) },
            AppInfo("⚙", "Настройки", Color.rgb(105,125,155)) { showSettings() }
        ))

        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = GradientDrawable().apply { setColor(Color.argb(75,220,232,255)); cornerRadius = dp(28).toFloat() }
            setPadding(dp(7), dp(6), dp(7), dp(6))
        }
        listOf(
            AppInfo("☎", "Звонки", Color.rgb(40,190,125)) { openSystemPage(Intent(Intent.ACTION_DIAL)) },
            AppInfo("◎", "Интернет", Color.rgb(55,155,220)) { openSystemPage(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))) },
            AppInfo("▣", "Камера", Color.rgb(130,115,235)) { openSystemPage(Intent("android.media.action.IMAGE_CAPTURE")) },
            AppInfo("⚙", "Параметры", Color.rgb(105,125,155)) { showSettings() }
        ).forEach { dock.addView(appIcon(it, true), LinearLayout.LayoutParams(0, dp(62), 1f)) }
        page.addView(dock, LinearLayout.LayoutParams(-1, dp(74)).apply { topMargin = dp(16) })
        page.addView(label("UCHI OS  •  " + currentStyleName(), 10, Color.rgb(157,178,215), true),
            LinearLayout.LayoutParams(-1, dp(30)).apply { topMargin = dp(8) })
    }

    private data class AppInfo(val icon: String, val name: String, val color: Int, val action: () -> Unit)

    private fun addAppRow(parent: LinearLayout, apps: List<AppInfo>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        apps.forEach { row.addView(appIcon(it, false), LinearLayout.LayoutParams(0, dp(92), 1f)) }
        parent.addView(row, LinearLayout.LayoutParams(-1, dp(96)).apply { topMargin = dp(3) })
    }

    private fun appIcon(app: AppInfo, compact: Boolean): LinearLayout {
        val item = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        val icon = TextView(this).apply {
            text = app.icon
            textSize = if (compact) 22f else 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(app.color) }
            elevation = dp(4).toFloat()
        }
        val size = if (compact) dp(46) else dp(54)
        item.addView(icon, LinearLayout.LayoutParams(size, size))
        if (!compact) item.addView(label(app.name, 11, Color.WHITE, true),
            LinearLayout.LayoutParams(-1, dp(27)).apply { topMargin = dp(3) })
        item.setOnClickListener { app.action() }
        return item
    }

    private fun showQuickSettings() {
        baseScreen()
        content.gravity = Gravity.TOP
        content.addView(actionButton("‹   Главный экран", "Вернуться домой") { showSystemHome() },
            LinearLayout.LayoutParams(-1, dp(48)))
        content.addView(label("Быстрые настройки", 27, Color.WHITE, false),
            LinearLayout.LayoutParams(-1, dp(60)).apply { topMargin = dp(14) })
        val panel = glassPanel().apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14)) }
        panel.addView(actionButton("◉   Wi-Fi и интернет", "Открыть Wi-Fi") {
            openSystemPage(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY), Intent(Settings.ACTION_WIFI_SETTINGS))
        }, LinearLayout.LayoutParams(-1, dp(52)))
        panel.addView(actionButton("ᛒ   Bluetooth", "Открыть Bluetooth") {
            openSystemPage(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(9) })
        panel.addView(actionButton("✈   Сеть и режим полёта", "Параметры сети") {
            openSystemPage(Intent(Settings.ACTION_WIRELESS_SETTINGS))
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(9) })
        panel.addView(actionButton("☾   Экран и яркость", "Параметры экрана") {
            openSystemPage(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(9) })
        content.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(15) })
        content.addView(actionButton("⚙   Все настройки", "Открыть настройки") { showSettings() },
            LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(15) })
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