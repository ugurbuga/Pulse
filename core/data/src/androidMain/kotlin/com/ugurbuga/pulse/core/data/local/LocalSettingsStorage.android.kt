package com.ugurbuga.pulse.core.data.local

import android.content.Context
import android.content.SharedPreferences

actual object LocalSettingsStorage {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences("pulse_user_prefs", Context.MODE_PRIVATE)
    }

    actual fun getString(key: String, defaultValue: String): String {
        return prefs?.getString(key, defaultValue) ?: defaultValue
    }

    actual fun putString(key: String, value: String) {
        prefs?.edit()?.putString(key, value)?.apply()
    }
}
