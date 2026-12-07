package com.ugurbuga.pulse.core.data.local

expect object LocalSettingsStorage {
    fun getString(key: String, defaultValue: String = ""): String
    fun putString(key: String, value: String)
}
