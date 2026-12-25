package com.rocket.visualclient

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panel: LinearLayout? = null

    @Suppress("DEPRECATION")
    private fun overlayType(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

    override fun onCreate() {
        super.onCreate()
        startAsForeground()
    }

    private fun startAsForeground() {
        val channelId = "rocket_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "ROCKET floating menu", NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Keeps the user-enabled floating ROCKET menu available." }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("ROCKET VISUAL CLIENT")
            .setContentText("Плавающее меню активно")
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(42, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(42, notification)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (bubble == null) showBubble()
        return START_NOT_STICKY
    }

    private fun layoutParams(width: Int, height: Int, gravity: Int) =
        WindowManager.LayoutParams(
            width, height, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { this.gravity = gravity }

    private fun rounded(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius
    }

    private fun showBubble() {
        val view = TextView(this).apply {
            text = "R"
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(126, 78, 220), 100f)
            elevation = 12f
            setOnClickListener { togglePanel() }
        }
        val params = layoutParams(58, 58, Gravity.TOP or Gravity.END).apply {
            x = 18
            y = 220
        }
        view.setOnTouchListener(object : View.OnTouchListener {
            private var downX = 0f
            private var downY = 0f
            private var startX = 0
            private var startY = 0
            private var moved = false

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.rawX
                        downY = event.rawY
                        startX = params.x
                        startY = params.y
                        moved = false
                        return false
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()
                        if (kotlin.math.abs(dx) > 8 || kotlin.math.abs(dy) > 8) moved = true
                        if (moved) {
                            params.x = (startX - dx).coerceAtLeast(0)
                            params.y = (startY + dy).coerceAtLeast(0)
                            runCatching { windowManager.updateViewLayout(view, params) }
                            return true
                        }
                    }
                    MotionEvent.ACTION_UP -> if (moved) return true
                }
                return false
            }
        })
        bubble = view
        bubbleParams = params
        windowManager.addView(view, params)
    }

    private fun togglePanel() {
        if (panel != null) {
            removePanel()
            return
        }
        val profile = getSharedPreferences("rocket_settings", MODE_PRIVATE)
            .getString("profile", "standard") ?: "standard"
        val compact = profile == "potato" || profile == "battery"
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(if (compact) 12 else 18, if (compact) 10 else 16,
                if (compact) 12 else 18, if (compact) 10 else 16)
            background = rounded(Color.rgb(20, 22, 34), if (compact) 14f else 24f)
            elevation = if (profile == "performance") 0f else 16f
        }
        val title = TextView(this).apply {
            text = "ROCKET  /  CONTROL"
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 10)
        }
        box.addView(title)
        box.addView(info("FPS HELPER  •  $profile"))
        box.addView(info("Профили настраивают только интерфейс ROCKET."))
        box.addView(menuButton("PERFORMANCE") { saveProfile("performance") })
        box.addView(menuButton("BATTERY SAVER") { saveProfile("battery") })
        box.addView(menuButton("POTATO UI") { saveProfile("potato") })
        box.addView(menuButton("STANDARD") { saveProfile("standard") })
        box.addView(menuButton("ЗАКРЫТЬ МЕНЮ  ×") { removePanel() })
        box.addView(menuButton("ВЫКЛЮЧИТЬ ROCKET") { stopSelf() })
        panel = box
        windowManager.addView(
            box,
            layoutParams(300, WindowManager.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        )
    }

    private fun info(value: String) = TextView(this).apply {
        text = value
        textSize = if (getSharedPreferences("rocket_settings", MODE_PRIVATE)
            .getString("profile", "standard") in listOf("potato", "battery")) 11f else 12f
        setTextColor(Color.LTGRAY)
        setPadding(0, 5, 0, 7)
    }

    private fun menuButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = rounded(Color.rgb(75, 48, 132), 16f)
        setPadding(8, 4, 8, 4)
        setOnClickListener { action() }
        val compact = getSharedPreferences("rocket_settings", MODE_PRIVATE)
            .getString("profile", "standard") in listOf("potato", "battery")
        layoutParams = LinearLayout.LayoutParams(-1, if (compact) 40 else 48).apply {
            setMargins(0, if (compact) 3 else 5, 0, if (compact) 3 else 5)
        }
    }

    private fun saveProfile(value: String) {
        getSharedPreferences("rocket_settings", MODE_PRIVATE).edit()
            .putString("profile", value).apply()
        android.widget.Toast.makeText(
            this, "Профиль $value сохранён", android.widget.Toast.LENGTH_SHORT
        ).show()
        removePanel()
        togglePanel()
    }

    private fun removePanel() {
        panel?.let { runCatching { windowManager.removeView(it) } }
        panel = null
    }

    override fun onDestroy() {
        removePanel()
        bubble?.let { runCatching { windowManager.removeView(it) } }
        bubble = null
        bubbleParams = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
