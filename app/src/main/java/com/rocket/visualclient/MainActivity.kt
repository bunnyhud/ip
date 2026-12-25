package com.rocket.visualclient

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val purple = Color.rgb(157, 105, 255)
    private var waitingForOverlayPermission = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (waitingForOverlayPermission &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this))) {
            waitingForOverlayPermission = false
            launchOverlay()
        }
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 24)
            setBackgroundColor(Color.rgb(12, 14, 23))
        }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(text("ROCKET", 30, Color.WHITE))
        content.addView(text("VISUAL CLIENT  /  ANDROID COMPANION", 11, purple))
        content.addView(text("Версия 0.2.0 • floating control", 13, Color.LTGRAY))
        content.addView(space(20))
        content.addView(card("FLOATING OVERLAY",
            "Плавающая кнопка R. Её можно перемещать по экрану; меню открывается одним нажатием."))
        content.addView(actionButton("РАЗРЕШИТЬ И ЗАПУСТИТЬ OVERLAY") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                waitingForOverlayPermission = true
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            } else {
                launchOverlay()
            }
        })
        content.addView(space(16))
        content.addView(card("FPS HELPER",
            "Локальные профили оформления ROCKET: Performance, Battery Saver, Potato UI и Standard."))
        content.addView(actionButton("PERFORMANCE") { saveProfile("performance") })
        content.addView(actionButton("BATTERY SAVER") { saveProfile("battery") })
        content.addView(actionButton("POTATO UI") { saveProfile("potato") })
        content.addView(actionButton("STANDARD") { saveProfile("standard") })
        content.addView(space(16))
        content.addView(card("SCOPE & SAFETY",
            "ROCKET не внедряется в игры, не читает игровые данные и не меняет игровые текстуры или FPS. Профили меняют только собственный интерфейс приложения."))
        root.addView(ScrollView(this).apply { addView(content) })
        setContentView(root)
    }

    private fun launchOverlay() {
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
    }

    private fun saveProfile(profile: String) {
        getSharedPreferences("rocket_settings", MODE_PRIVATE).edit()
            .putString("profile", profile).apply()
        android.widget.Toast.makeText(this, "Профиль $profile сохранён",
            android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun card(title: String, description: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 14, 16, 14)
        background = GradientDrawable().apply {
            setColor(Color.rgb(25, 27, 41))
            cornerRadius = 22f
            setStroke(1, Color.rgb(53, 47, 76))
        }
        addView(text(title, 15, purple))
        addView(text(description, 13, Color.LTGRAY))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 }
    }

    private fun text(value: String, size: Int, color: Int) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        gravity = Gravity.START
        setPadding(0, 4, 0, 4)
    }

    private fun actionButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        textSize = 13f
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(Color.rgb(91, 57, 155))
            cornerRadius = 16f
        }
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, 52).apply {
            topMargin = 5
            bottomMargin = 5
        }
    }

    private fun space(height: Int) = TextView(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }
}
