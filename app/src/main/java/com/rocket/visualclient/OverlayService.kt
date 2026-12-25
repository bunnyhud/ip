package com.rocket.visualclient

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null

    @Suppress("DEPRECATION")
    private fun overlayType(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (bubble == null) showBubble()
        return START_NOT_STICKY
    }

    private fun layoutParams(width: Int, height: Int, gravity: Int) =
        WindowManager.LayoutParams(width, height, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            this.gravity = gravity
        }

    private fun showBubble() {
        bubble = TextView(this).apply {
            text = "R"; textSize = 20f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(115, 70, 190))
            setOnClickListener { togglePanel() }
        }
        windowManager.addView(bubble, layoutParams(58, 58, Gravity.TOP or Gravity.END).apply { y = 220 })
    }

    private fun togglePanel() {
        if (panel != null) { removePanel(); return }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(23, 24, 37))
        }
        box.addView(text("ROCKET • VISUAL CLIENT", 16, Color.WHITE))
        val profile = getSharedPreferences("rocket_settings", MODE_PRIVATE).getString("profile", "standard")
        box.addView(text("FPS BOOST • $profile", 14, Color.LTGRAY))
        box.addView(text("Настройки влияют только на интерфейс ROCKET.", 12, Color.LTGRAY))
        box.addView(button("Performance") { saveProfile("performance") })
        box.addView(button("Battery Saver") { saveProfile("battery") })
        box.addView(button("Potato UI") { saveProfile("potato") })
        box.addView(button("Закрыть меню  ×") { removePanel() })
        panel = box
        windowManager.addView(panel, layoutParams(280, WindowManager.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
    }

    private fun text(value: String, size: Int, color: Int) = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color); setPadding(0, 5, 0, 5)
    }
    private fun button(value: String, action: () -> Unit) = Button(this).apply {
        text = value; isAllCaps = false; setOnClickListener { action() }
    }
    private fun saveProfile(value: String) {
        getSharedPreferences("rocket_settings", MODE_PRIVATE).edit().putString("profile", value).apply()
        android.widget.Toast.makeText(this, "Профиль $value сохранён", android.widget.Toast.LENGTH_SHORT).show()
    }
    private fun removePanel() {
        panel?.let { runCatching { windowManager.removeView(it) } }
        panel = null
    }
    override fun onDestroy() {
        removePanel()
        bubble?.let { runCatching { windowManager.removeView(it) } }
        bubble = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
