package com.xynn.island

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val btnOverlay = Button(this).apply {
            text = "1. Izinkan Overlay"
            setOnClickListener {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                ))
            }
        }

        val btnNotif = Button(this).apply {
            text = "2. Izinkan Notifikasi"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        val btnStart = Button(this).apply {
            text = "3. Nyalakan XYNN ISLAND"
            setOnClickListener {
                startForegroundService(Intent(this@MainActivity, IslandService::class.java))
            }
        }

        layout.addView(btnOverlay)
        layout.addView(btnNotif)
        layout.addView(btnStart)
        setContentView(layout)
    }
}
