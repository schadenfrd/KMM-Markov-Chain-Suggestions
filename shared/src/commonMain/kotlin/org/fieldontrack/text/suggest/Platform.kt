package org.fieldontrack.text.suggest

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform