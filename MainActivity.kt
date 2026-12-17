package com.iky.core

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var selected: Spinner
    private val games = mutableListOf<Pair<String, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(15, 20, 32))
        }
        fun heading(text: String, size: Float) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(Color.WHITE)
        }
        layout.addView(heading("IKY CORE", 28f))
        layout.addView(heading("Game tools • Android 10+", 14f))
        status = heading("Status: siap", 14f)
        layout.addView(status)
        val list = loadLaunchableApps()
        games.addAll(list)
        selected = Spinner(this)
        selected.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            games.map { it.first })
        layout.addView(heading("Pilih game / aplikasi", 16f))
        layout.addView(selected)
        addButton(layout, "BUKA APLIKASI TERPILIH") { launchSelected() }
        addButton(layout, "AKTIFKAN FLOATING PANEL") { enableOverlay() }
        addButton(layout, "IZINKAN FLOATING PANEL") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")))
        }
        addButton(layout, "IZINKAN KONTROL KECERAHAN") {
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:$packageName")))
        }
        addButton(layout, "SIMPAN PROFIL GAME") { saveProfile() }
        addButton(layout, "PULIHKAN KECERAHAN") { restoreBrightness() }
        addButton(layout, "PENGATURAN APLIKASI") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")))
        }
        val scroll = ScrollView(this).apply { addView(layout) }
        setContentView(scroll)
        refreshStatus()
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val b = Button(this).apply { text = label; setOnClickListener { action() } }
        parent.addView(b)
    }

    private fun loadLaunchableApps(): List<Pair<String, String>> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { it.loadLabel(pm).toString() to it.activityInfo.packageName }
            .distinctBy { it.second }.sortedBy { it.first.lowercase() }
    }

    private fun launchSelected() {
        if (games.isEmpty()) { status.text = "Tidak ada aplikasi yang bisa dibuka"; return }
        val pkg = games[selected.selectedItemPosition].second
        val launch = packageManager.getLaunchIntentForPackage(pkg)
        if (launch != null) startActivity(launch) else status.text = "Aplikasi tidak bisa diluncurkan"
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            status.text = "Izin overlay belum diberikan"
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        startService(Intent(this, FloatingPanelService::class.java))
        status.text = "Floating panel aktif"
    }

    private fun saveProfile() {
        if (games.isEmpty()) return
        val pkg = games[selected.selectedItemPosition].second
        getSharedPreferences("profiles", MODE_PRIVATE).edit()
            .putString("last_game", pkg).apply()
        status.text = "Profil tersimpan: $pkg"
    }

    private fun restoreBrightness() {
        if (!Settings.System.canWrite(this)) {
            status.text = "Izin ubah pengaturan belum diberikan"
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName")))
            return
        }
        val prefs = getSharedPreferences("system", MODE_PRIVATE)
        if (prefs.contains("brightness")) {
            Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS,
                prefs.getInt("brightness", 128))
            status.text = "Kecerahan awal dipulihkan"
        } else status.text = "Belum ada nilai awal tersimpan"
    }

    private fun refreshStatus() {
        status.text = "Overlay: " + if (Settings.canDrawOverlays(this)) "diizinkan" else "belum diizinkan"
    }
}
