package com.rocket.visualclient

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val purple = Color.rgb(153, 102, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 24)
            setBackgroundColor(Color.rgb(15, 17, 26))
        }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(label("ROCKET VISUAL CLIENT", 25, Color.WHITE))
        content.addView(label("Android companion • v0.1.0", 14, Color.LTGRAY))
        content.addView(section("OVERLAY"))
        content.addView(label("Плавающее меню работает отдельно от игры и не вмешивается в её данные.", 14, Color.LTGRAY))
        content.addView(actionButton("РАЗРЕШИТЬ ОТОБРАЖЕНИЕ ПОВЕРХ ОКОН") { requestOverlayOrStart() })
        content.addView(actionButton("ЗАПУСТИТЬ ПЛАВАЮЩЕЕ МЕНЮ") { requestOverlayOrStart() })
        content.addView(section("FPS BOOST — ANDROID-ПОМОЩНИК"))
        content.addView(label("Профили оптимизируют только интерфейс ROCKET. Они не меняют графику или FPS сторонней игры.", 14, Color.LTGRAY))
        content.addView(actionButton("РЕЖИМ PERFORMANCE") { setProfile("performance") })
        content.addView(actionButton("РЕЖИМ BATTERY SAVER") { setProfile("battery") })
        content.addView(actionButton("РЕЖИМ POTATO UI") { setProfile("potato") })
        content.addView(actionButton("СТАНДАРТНЫЙ ПРОФИЛЬ") { setProfile("standard") })
        content.addView(section("ВАЖНО"))
        content.addView(label("ROCKET не получает доступ к памяти игры, не показывает скрытых игроков и не обещает повысить FPS самой игры. Для системных игровых настроек используйте штатные параметры Android и производителя устройства.", 13, Color.LTGRAY))
        val scroll = ScrollView(this).apply { addView(content) }
        root.addView(scroll)
        setContentView(root)
    }

    private fun requestOverlayOrStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else {
            val service = Intent(this, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service) else startService(service)
        }
    }

    private fun setProfile(profile: String) {
        getSharedPreferences("rocket_settings", MODE_PRIVATE).edit().putString("profile", profile).apply()
        val title = mapOf("performance" to "Performance", "battery" to "Battery Saver",
            "potato" to "Potato UI", "standard" to "Standard")[profile]
        android.widget.Toast.makeText(this, "Профиль $title сохранён", android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun label(text: String, size: Int, color: Int) = TextView(this).apply {
        this.text = text; textSize = size.toFloat(); setTextColor(color); setPadding(0, 5, 0, 5)
    }
    private fun section(text: String) = TextView(this).apply {
        this.text = text; textSize = 17f; setTextColor(purple); setPadding(0, 12, 0, 7)
    }
    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(76, 48, 132)); setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 6, 0, 6) }
    }
}
