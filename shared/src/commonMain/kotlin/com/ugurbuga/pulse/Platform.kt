package com.ugurbuga.pulse

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform