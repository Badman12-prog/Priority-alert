package com.priorityalert

import android.app.Activity
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var notifStatus: TextView
    private lateinit var dndStatus: TextView
    private lateinit var overlayStatus: TextView
    private lateinit var keywordInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }
        scroll.addView(root)

        val header = TextView(this).apply {
            text = "Priority Alert Setup"
            textSize = 24f
            setPadding(0, 0, 0, 32)
        }
        root.addView(header)

        // 1. Notification Access
        notifStatus = TextView(this).apply { textSize = 16f }
        val notifBtn = Button(this).apply {
            text = "1. Grant Notification Access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        root.addView(notifStatus)
        root.addView(notifBtn)

        // 2. Do Not Disturb Access
        dndStatus = TextView(this).apply {
            textSize = 16f
            setPadding(0, 24, 0, 0)
        }
        val dndBtn = Button(this).apply {
            text = "2. Grant Do Not Disturb Access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            }
        }
        root.addView(dndStatus)
        root.addView(dndBtn)

        // 3. Draw Over Other Apps Access
        overlayStatus = TextView(this).apply {
            textSize = 16f
            setPadding(0, 24, 0, 0)
        }
        val overlayBtn = Button(this).apply {
            text = "3. Grant Display Over Apps"
            setOnClickListener {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        }
        root.addView(overlayStatus)
        root.addView(overlayBtn)

        // 4. Keywords Input
        val kwLabel = TextView(this).apply {
            text = "\nPriority Keywords (comma-separated):"
            textSize = 16f
            setPadding(0, 32, 0, 8)
        }
        root.addView(kwLabel)

        val prefs = getSharedPreferences("rules", Context.MODE_PRIVATE)
        keywordInput = EditText(this).apply {
            hint = "e.g. urgent, mom, boss, emergency"
            setText(prefs.getString("keywords", ""))
        }
        root.addView(keywordInput)

        val saveBtn = Button(this).apply {
            text = "Save Keywords"
            setOnClickListener {
                val text = keywordInput.text.toString()
                prefs.edit().putString("keywords", text).apply()
                Toast.makeText(this@MainActivity, "Keywords saved!", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(saveBtn)

        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        updateStatuses()
    }

    private fun updateStatuses() {
        val notifGranted = isNotificationServiceEnabled()
        notifStatus.text = if (notifGranted) "Notification Access: GRANTED" else "Notification Access: REQUIRED"
        notifStatus.setTextColor(if (notifGranted) Color.parseColor("#2E7D32") else Color.RED)

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val dndGranted = nm.isNotificationPolicyAccessGranted
        dndStatus.text = if (dndGranted) "Do Not Disturb Override: GRANTED" else "Do Not Disturb Override: REQUIRED"
        dndStatus.setTextColor(if (dndGranted) Color.parseColor("#2E7D32") else Color.RED)

        val overlayGranted = Settings.canDrawOverlays(this)
        overlayStatus.text = if (overlayGranted) "Overlay Banner Permission: GRANTED" else "Overlay Banner Permission: REQUIRED"
        overlayStatus.setTextColor(if (overlayGranted) Color.parseColor("#2E7D32") else Color.RED)
    }

    private fun isNotificationServiceEnabled(): Boolean {
        val cn = ComponentName(this, AlertListenerService::class.java)
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return !TextUtils.isEmpty(flat) && flat.contains(cn.flattenToString())
    }
}
