package com.unshort.blocker

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var counterText: TextView
    private lateinit var toggleSwitch: SwitchCompat
    private lateinit var settingsButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        counterText = findViewById(R.id.counterText)
        toggleSwitch = findViewById(R.id.toggleSwitch)
        settingsButton = findViewById(R.id.settingsButton)

        val prefs = getSharedPreferences(ShortsBlockerService.PREFS_NAME, Context.MODE_PRIVATE)
        toggleSwitch.isChecked = prefs.getBoolean(ShortsBlockerService.KEY_ENABLED, true)

        toggleSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(ShortsBlockerService.KEY_ENABLED, isChecked).apply()
            updateUI()
        }

        settingsButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val prefs = getSharedPreferences(ShortsBlockerService.PREFS_NAME, Context.MODE_PRIVATE)
        val isEnabledByUser = prefs.getBoolean(ShortsBlockerService.KEY_ENABLED, true)
        val blockedCount = prefs.getInt(ShortsBlockerService.KEY_BLOCKED_COUNT, 0)
        val serviceActive = isAccessibilityServiceEnabled()

        statusText.text = when {
            !serviceActive -> "Status: Accessibility Permission Required"
            !isEnabledByUser -> "Status: Paused"
            else -> "Status: Active (Blocking Shorts)"
        }

        counterText.text = "Shorts Blocked: $blockedCount"
        settingsButton.text = if (serviceActive) "Accessibility Settings" else "Grant Accessibility Permission"
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponent = ComponentName(this, ShortsBlockerService::class.java)
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val componentName = ComponentName.unflattenFromString(splitter.next())
            if (componentName == expectedComponent) return true
        }
        return false
    }
}