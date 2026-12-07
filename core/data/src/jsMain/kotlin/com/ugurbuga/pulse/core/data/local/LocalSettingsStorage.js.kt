package com.ugurbuga.pulse.core.data.local

import kotlinx.browser.window

actual object LocalSettingsStorage {
    actual fun getString(key: String, defaultValue: String): String {
        return try {
            window.localStorage.getItem(key) ?: defaultValue
        } catch (_: Exception) {
            defaultValue
        }
    }

    actual fun putString(key: String, value: String) {
        try {
            window.localStorage.setItem(key, value)
        } catch (_: Exception) {
        }
    }
}
