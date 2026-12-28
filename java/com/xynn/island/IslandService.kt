package com.xynn.island

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class IslandService : Service() {

    companion object {
        var instance: IslandService? = null
    }

    private lateinit var wm: WindowManager
    private lateinit var island: TextView
    private lateinit var params: WindowManager.LayoutParams
    private val handler = Handler(Looper.getMainLooper())

    private val chargingReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_POWER_CONNECTED -> expand("⚡ Charging")
                Intent.ACTION_POWER_DISCONNECTED -> expand("🔌 Cabut Charger")
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        startForeground(1, makeNotification())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createIsland()
        registerReceiver(chargingReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        })
    }

    private fun makeNotification(): Notification {
        val channel = NotificationChannel(
            "xynn", "XYNN ISLAND", NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        return Notification.Builder(this, "xynn")
            .setContentTitle("XYNN ISLAND aktif")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }

    private fun createIsland() {
        island = TextView(this).apply {
            text = ""
            setTextColor(Color.WHITE)
            textSize = 14f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 100f
            }
            setPadding(32, 16, 32, 16)
        }

        params = WindowManager.LayoutParams(
            180, 64,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 24
        }

        wm.addView(island, params)
    }

    fun expand(text: String) {
        handler.post {
            island.text = text
            params.width = 560
            params.height = 96
            wm.updateViewLayout(island, params)
            handler.removeCallbacksAndMessages(null)
            handler.postDelayed({ shrink() }, 3000)
        }
    }

    private fun shrink() {
        island.text = ""
        params.width = 180
        params.height = 64
        wm.updateViewLayout(island, params)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        instance = null
        unregisterReceiver(chargingReceiver)
        wm.removeView(island)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
