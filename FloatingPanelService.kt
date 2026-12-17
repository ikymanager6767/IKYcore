package com.iky.core

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.*
import android.widget.*
import android.graphics.Color

class FloatingPanelService : Service() {
    private var window: WindowManager? = null
    private var panel: View? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if (panel == null) showPanel()
        return START_STICKY
    }

    private fun showPanel() {
        window = getSystemService(WINDOW_SERVICE) as WindowManager
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 10, 14, 10)
            setBackgroundColor(Color.rgb(22, 30, 48))
        }
        val header = TextView(this).apply {
            text = "IKY CORE  •  geser"; textSize = 14f; setTextColor(Color.WHITE)
            setPadding(8, 8, 8, 8)
        }
        box.addView(header)
        val open = Button(this).apply {
            text = "Buka IKY CORE"
            setOnClickListener {
                val i = packageManager.getLaunchIntentForPackage(packageName)
                i?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); if (i != null) startActivity(i)
            }
        }
        box.addView(open)
        box.addView(Button(this).apply { text = "TUTUP PANEL"; setOnClickListener { stopSelf() } })
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.LEFT; x = 12; y = 120 }
        header.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0f; var sy = 0f; var wx = 0; var wy = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; wx=params.x; wy=params.y; return true }
                    MotionEvent.ACTION_MOVE -> { params.x=wx+(e.rawX-sx).toInt(); params.y=wy+(e.rawY-sy).toInt(); window?.updateViewLayout(box, params); return true }
                }
                return false
            }
        })
        panel = box
        window?.addView(box, params)
    }

    override fun onDestroy() {
        panel?.let { try { window?.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
