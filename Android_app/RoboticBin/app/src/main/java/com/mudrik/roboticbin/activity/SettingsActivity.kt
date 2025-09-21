package com.mudrik.roboticbin.activity

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.mudrik.roboticbin.R

class SettingsActivity : AppCompatActivity() {

    private lateinit var etBackendIp: EditText
    private lateinit var switchVibration: Switch
    private lateinit var switchSound: Switch
    private lateinit var rgToneType: RadioGroup
    private lateinit var rbAlarm: RadioButton
    private lateinit var rbRingtone: RadioButton
    private lateinit var btnSave: Button

    // SharedPreferences keys
    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_IP = "backend_ip"
        private const val KEY_VIBRATE = "vibration"
        private const val KEY_SOUND = "sound"
        private const val KEY_TONE_TYPE = "tone_type" // "alarm" or "ringtone"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        etBackendIp       = findViewById(R.id.etBackendIp)
        switchVibration   = findViewById(R.id.switchVibration)
        switchSound       = findViewById(R.id.switchSound)
        rgToneType        = findViewById(R.id.rgToneType)
        rbAlarm           = findViewById(R.id.rbAlarm)
        rbRingtone        = findViewById(R.id.rbRingtone)
        btnSave           = findViewById(R.id.btnSaveSettings)

        loadSettings()

        btnSave.setOnClickListener {
            saveSettings()
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        etBackendIp.setText(prefs.getString(KEY_IP, ""))
        switchVibration.isChecked = prefs.getBoolean(KEY_VIBRATE, true)
        switchSound.isChecked     = prefs.getBoolean(KEY_SOUND, true)
        when (prefs.getString(KEY_TONE_TYPE, "alarm")) {
            "alarm"    -> rbAlarm.isChecked = true
            "ringtone" -> rbRingtone.isChecked = true
        }
    }

    private fun saveSettings() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(KEY_IP, etBackendIp.text.toString().trim())
            putBoolean(KEY_VIBRATE, switchVibration.isChecked)
            putBoolean(KEY_SOUND, switchSound.isChecked)
            putString(KEY_TONE_TYPE,
                if (rbAlarm.isChecked) "alarm" else "ringtone"
            )
            apply()
        }
    }

    fun getBackendIp(): String =
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_IP, "")!!

    fun isVibrationEnabled(): Boolean =
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_VIBRATE, true)

    fun isSoundEnabled(): Boolean =
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SOUND, true)

    fun getToneType(): String =
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TONE_TYPE, "alarm")!!
}
