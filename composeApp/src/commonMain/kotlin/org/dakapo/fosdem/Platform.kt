package org.dakapo.fosdem

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform