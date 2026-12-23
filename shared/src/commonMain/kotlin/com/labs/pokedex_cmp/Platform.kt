package com.labs.pokedex_cmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
