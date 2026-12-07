package com.ugurbuga.pulse.core.data.local

import java.util.prefs.Preferences

actual object LocalSettingsStorage {
    private val prefs = Preferences.userRoot().node("pulse_user_prefs")

    actual fun getString(key: String, defaultValue: String): String {
        return prefs.get(key, defaultValue)
    }

    actual fun putString(key: String, value: String) {
        try {
            prefs.put(key, value)
            prefs.flush()
        } catch (_: Exception) {
        }
    }
}
