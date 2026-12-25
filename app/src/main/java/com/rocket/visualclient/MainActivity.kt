package com.rocket.visualclient

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val purple = Color.rgb(160, 112, 255)
    private val prefs by lazy { getSharedPreferences("rocket_settings", MODE_PRIVATE) }
    private lateinit var body: LinearLayout
    private var waitingForOverlayPermission = false
    private val tabs = listOf("Плавающая кнопка", "Визуал", "Эффекты", "Заметки", "Масштаб", "Профили", "Производительность", "Интерфейс", "Управление")
    private var currentTab = "Плавающая кнопка"

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); renderShell() }
    override fun onResume() {
        super.onResume()
        if (waitingForOverlayPermission && (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this))) {
            waitingForOverlayPermission = false; launchOverlay()
        }
    }

    private fun renderShell() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16, 22, 16, 18); setBackgroundColor(Color.rgb(10, 12, 21)) }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val mark = TextView(this).apply {
            text = "R"; textSize = 25f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(190,130,255), Color.rgb(83,48,160))).apply { cornerRadius = 18f }
        }
        header.addView(mark, LinearLayout.LayoutParams(54,54))
        val names = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12,0,0,0) }
        names.addView(label("ROCKET", 25, Color.WHITE)); names.addView(label("VISUAL CLIENT  •  ANDROID COMPANION", 10, purple))
        header.addView(names); root.addView(header); root.addView(gap(14))
        root.addView(label("Панель управления устройством и собственным интерфейсом ROCKET", 13, Color.LTGRAY))
        val tabScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val tabRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tabs.forEach { tab -> tabRow.addView(button(tab, small = true) { currentTab = tab; renderTab() }) }
        tabScroll.addView(tabRow); root.addView(tabScroll)
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(label("ROCKET 0.3.0  •  локальные настройки", 10, Color.GRAY))
        setContentView(root); renderTab()
    }

    private fun renderTab() {
        body.removeAllViews()
        body.addView(label(currentTab, 21, purple))
        body.addView(gap(8))
        when (currentTab) {
            "Плавающая кнопка" -> {
                card("ПЛАВАЮЩАЯ КНОПКА", "Плавающая кнопка R поверх других приложений. Разрешение Android запрашивается отдельно.")
                body.addView(button("РАЗРЕШИТЬ И ЗАПУСТИТЬ OVERLAY") {
                    if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                        waitingForOverlayPermission = true
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    } else launchOverlay()
                })
                body.addView(button("ОСТАНОВИТЬ OVERLAY") { stopService(Intent(this, OverlayService::class.java)); toast("Overlay остановлен") })
                toggle("Запускать панель компактной", "compact_panel", false)
                toggle("Показывать подпись R", "bubble_label", true)
            }
            "Визуал" -> {
                card("ТЕМЫ ОФОРМЛЕНИЯ", "Режимы оформления применяются только к интерфейсу ROCKET, не к графике игры.")
                listOf("Стандартная", "Неон", "Минимализм", "Упрощённая").forEach { value -> body.addView(button(value) { prefs.edit().putString("visual_theme", value).apply(); toast("Тема: $value") }) }
                toggle("Неоновое свечение карточек", "glow", true)
                toggle("Плавные переходы меню", "transitions", true)
                toggle("Компактные карточки", "compact_cards", false)
            }
            "Эффекты" -> {
                card("ЭФФЕКТЫ ИНТЕРФЕЙСА", "Настройки анимаций и визуальных откликов самого приложения.")
                toggle("Эффект нажатия", "tap_effect", true)
                toggle("Подсветка активной вкладки", "active_glow", true)
                toggle("Анимация открытия меню", "open_animation", true)
                toggle("Звуковой сигнал интерфейса", "ui_sound", false)
                body.addView(button("ПРОВЕРИТЬ ЭФФЕКТ") { toast("Эффекты интерфейса активны") })
            }
            "Заметки" -> {
                card("ЗАМЕТКИ О СЕССИИ", "Локальный журнал заметок. Записи добавляются вручную и не считывают игровые события.")
                val entry = EditText(this).apply { hint = "Напиши заметку о сессии…"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setPadding(12,12,12,12); setBackgroundColor(Color.rgb(28,30,44)) }
                body.addView(entry)
                body.addView(button("ДОБАВИТЬ ЗАМЕТКУ") {
                    val value = entry.text.toString().trim()
                    if (value.isNotEmpty()) { val old = prefs.getString("notes", "") ?: ""; prefs.edit().putString("notes", (old + "\n• " + value).trim()).apply(); entry.setText(""); renderTab(); toast("Заметка сохранена") }
                })
                card("СОХРАНЁННЫЕ ЗАПИСИ", prefs.getString("notes", "Пока нет заметок.") ?: "")
                body.addView(button("ОЧИСТИТЬ ЖУРНАЛ") { prefs.edit().remove("notes").apply(); renderTab() })
            }
            "Масштаб" -> {
                card("ПРЕДПРОСМОТР МАСШТАБА", "Соотношения сторон и масштаб меняют только демонстрационную область и элементы ROCKET.")
                listOf("4:3", "5:4", "16:9", "16:10", "18:9", "19.5:9", "20:9").forEach { ratio ->
                    body.addView(button(ratio + if (prefs.getString("ratio", "16:9") == ratio) "  ✓" else "") { prefs.edit().putString("ratio", ratio).apply(); renderTab() })
                }
                body.addView(label("Масштаб интерфейса: " + prefs.getInt("ui_scale", 100) + "%", 14, Color.WHITE))
                val scale = SeekBar(this).apply { max = 150; progress = prefs.getInt("ui_scale", 100) - 50; setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) { if (user) prefs.edit().putInt("ui_scale", p + 50).apply() }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) { renderTab() }
                }) }
                body.addView(scale)
            }
            "Профили" -> {
                card("УПРАВЛЕНИЕ ПРОФИЛЯМИ", "Сохраняй и переключай наборы настроек ROCKET. Файлы игры не читаются и не меняются.")
                listOf("Профиль 1", "Профиль 2", "Профиль 3").forEachIndexed { index, slot ->
                    body.addView(button("СОХРАНИТЬ $slot") { saveConfig(index); toast("$slot сохранён") })
                    body.addView(button("ЗАГРУЗИТЬ $slot") { loadConfig(index); renderTab(); toast("$slot загружен") })
                }
                body.addView(button("СБРОСИТЬ НАСТРОЙКИ ROCKET") { prefs.edit().clear().apply(); renderTab(); toast("Настройки сброшены") })
            }
            "Производительность" -> {
                card("ПОМОЩНИК ПРОИЗВОДИТЕЛЬНОСТИ", "ROCKET не может гарантировать рост FPS в Standoff 2. Эти режимы оптимизируют только собственное приложение.")
                listOf("Производительность", "Экономия батареи", "Упрощённый", "Стандартный").forEach { profile ->
                    body.addView(button(profile) { prefs.edit().putString("profile", profile.lowercase().replace(" ", "_")).apply(); renderTab(); toast("Профиль $profile сохранён") })
                }
                toggle("Уменьшить анимации ROCKET", "reduce_motion", false)
                toggle("Упростить тени и эффекты ROCKET", "low_detail", false)
                toggle("Компактный режим", "compact_mode", false)
                body.addView(button("ОТКРЫТЬ НАСТРОЙКИ БАТАРЕИ ANDROID") {
                    runCatching { startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) }.onFailure { toast("Настройка недоступна на этом устройстве") }
                })
            }
            "Управление" -> {
                card("КЛАВИАТУРА И МЫШЬ", "Раскладка для телефона с OTG. Здесь можно настроить и сохранить клавиши. Android и сама игра должны поддерживать выбранные клавиши; ROCKET не перехватывает ввод внутри Standoff 2.")
                val binds = listOf(
                    "Вперёд" to "W", "Назад" to "S", "Влево" to "A", "Вправо" to "D",
                    "Прыжок" to "Пробел", "Присесть" to "Shift",
                    "Оружие 1" to "1", "Оружие 2" to "2", "Оружие 3" to "3", "Оружие 4" to "4",
                    "Граната 1" to "5", "Граната 2" to "6", "Граната 3" to "7", "Граната 4" to "8",
                    "Таблица игроков" to "Tab", "Настройки игры" to "Esc",
                    "Метка" to "V", "Чат" to "T", "Установка / обезвреживание" to "E",
                    "Меню ROCKET" to "Right Shift"
                )
                binds.forEach { (action, defaultKey) ->
                    val key = prefs.getString("key_" + action, defaultKey) ?: defaultKey
                    body.addView(button("$action  ·  $key", small = false) { editKey(action, defaultKey) })
                }
                body.addView(gap(8))
                body.addView(button("СБРОСИТЬ РАСКЛАДКУ") {
                    binds.forEach { (action, _) -> prefs.edit().remove("key_" + action).apply() }
                    renderTab(); toast("Раскладка сброшена")
                })
                card("МЫШЬ", "Чувствительность и скрытие курсора зависят от Android и поддержки игры. Обычный оверлей не может гарантированно захватить мышь в другом приложении.")
                toggle("Показывать подсказку по управлению", "controls_hint", true)
            }
            "Интерфейс" -> {
                card("НАСТРОЙКИ ИНТЕРФЕЙСА", "Настрой внешний вид и поведение панели управления.")
                toggle("Показывать статусную подсказку", "status_hint", true)
                toggle("Крупные кнопки", "large_buttons", false)
                toggle("Скрывать декоративные детали", "minimal_ui", false)
                body.addView(label("Текущая тема: " + (prefs.getString("visual_theme", "Neon") ?: "Neon"), 14, Color.WHITE))
                body.addView(button("СБРОСИТЬ ВИД") { prefs.edit().remove("visual_theme").remove("large_buttons").remove("minimal_ui").apply(); renderTab() })
            }
        }
    }

    private fun editKey(action: String, defaultKey: String) {
        val input = EditText(this).apply {
            setText(prefs.getString("key_" + action, defaultKey) ?: defaultKey)
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
        }
        AlertDialog.Builder(this)
            .setTitle("Клавиша: $action")
            .setMessage("Введи название клавиши, например Q, F или Right Shift.")
            .setView(input)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить") { _, _ ->
                val value = input.text.toString().trim().take(20)
                if (value.isNotEmpty()) {
                    prefs.edit().putString("key_" + action, value).apply()
                    renderTab()
                    toast("Клавиша сохранена")
                }
            }.show()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
            currentTab = "Управление"
            renderTab()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun saveConfig(slot: Int) {
        val keys = listOf("profile","visual_theme","ratio","ui_scale","key_Вперёд","key_Назад","key_Влево","key_Вправо","key_Прыжок","key_Присесть","key_Оружие 1","key_Оружие 2","key_Оружие 3","key_Оружие 4","key_Граната 1","key_Граната 2","key_Граната 3","key_Граната 4","key_Таблица игроков","key_Настройки игры","key_Метка","key_Чат","key_Установка / обезвреживание","key_Меню ROCKET","compact_panel","bubble_label","glow","transitions","compact_cards","tap_effect","active_glow","open_animation","ui_sound","reduce_motion","low_detail","compact_mode","status_hint","large_buttons","minimal_ui")
        val data = keys.associateWith { key -> prefs.all[key]?.toString() ?: "" }
        prefs.edit().putString("cfg_$slot", data.entries.joinToString("|") { it.key + "=" + it.value }).apply()
    }
    private fun loadConfig(slot: Int) {
        val raw = prefs.getString("cfg_$slot", null) ?: run { toast("Слот пуст"); return }
        raw.split("|").forEach { part ->
            val pair = part.split("=", limit=2)
            if (pair.size == 2 && pair[1].isNotEmpty()) {
                val key = pair[0]; val value = pair[1]; val edit = prefs.edit()
                when {
                    key in listOf("compact_panel","bubble_label","glow","transitions","compact_cards","tap_effect","active_glow","open_animation","ui_sound","reduce_motion","low_detail","compact_mode","status_hint","large_buttons","minimal_ui") -> edit.putBoolean(key, value.toBoolean())
                    key == "ui_scale" -> edit.putInt(key, value.toIntOrNull() ?: 100)
                    else -> edit.putString(key, value)
                }
                edit.apply()
            }
        }
    }
    private fun toggle(title: String, key: String, default: Boolean) {
        val sw = Switch(this).apply { text = title; textSize = 14f; setTextColor(Color.WHITE); isChecked = prefs.getBoolean(key, default); setPadding(8,10,8,10)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() } }
        body.addView(sw)
    }
    private fun card(title: String, desc: String) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(15,13,15,13); background = bg(Color.rgb(25,27,42), 20f, Color.rgb(58,48,84)) }
        box.addView(label(title, 14, purple)); box.addView(label(desc, 13, Color.LTGRAY))
        body.addView(box, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = 10 })
    }
    private fun label(value: String, size: Int, color: Int) = TextView(this).apply { text=value; textSize=size.toFloat(); setTextColor(color); setPadding(2,5,2,5) }
    private fun button(value: String, small: Boolean = false, action: () -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        textSize = if (small) 11f else 13f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        includeFontPadding = true
        minHeight = if (small) 48 else 60
        minimumHeight = if (small) 48 else 60
        setPadding(16, 14, 16, 14)
        maxLines = 2
        background = bg(if (small) Color.rgb(54,43,78) else Color.rgb(83,55,139), 15f, Color.rgb(112,82,164))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(if (small) -2 else -1, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(3, 5, 3, 5)
        }
    }
    private fun bg(color: Int, radius: Float, stroke: Int) = GradientDrawable().apply { setColor(color); cornerRadius=radius; setStroke(1,stroke) }
    private fun gap(h: Int) = View(this).apply { layoutParams=LinearLayout.LayoutParams(1,h) }
    private fun toast(value: String) = Toast.makeText(this,value,Toast.LENGTH_SHORT).show()
    private fun launchOverlay() { val i=Intent(this,OverlayService::class.java); if(Build.VERSION.SDK_INT>=26) startForegroundService(i) else startService(i) }
}
