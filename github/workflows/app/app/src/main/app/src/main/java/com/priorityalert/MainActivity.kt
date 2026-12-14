package com.priorityalert

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("rules", Context.MODE_PRIVATE)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 96, 48, 48)

        fun addText(message: String, size: Float) {
            val tv = TextView(this)
            tv.text = message
            tv.textSize = size
            tv.setPadding(0, 24, 0, 8)
            layout.addView(tv)
        }

        fun addButton(label: String, action: () -> Unit) {
            val b = Button(this)
            b.text = label
            b.setOnClickListener { action() }
            layout.addView(b)
        }

        addText("Priority Alert", 28f)
        addText("Step 1: give the app these three permissions.", 16f)

        addButton("1. Allow reading notifications") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        addButton("2. Allow Do Not Disturb access") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
        addButton("3. Allow showing over other apps") {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        }

        addText("Step 2: type the names or words that count as urgent, separated by commas.", 16f)

        val input = EditText(this)
        input.hint = "mom, urgent, emergency, meeting"
        input.setText(prefs.getString("keywords", ""))
        layout.addView(input)

        addButton("Save") {
            prefs.edit().putString("keywords", input.text.toString()).apply()
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        }

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }
}
