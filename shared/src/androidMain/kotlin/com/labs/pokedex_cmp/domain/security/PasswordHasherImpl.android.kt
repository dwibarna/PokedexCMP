package com.labs.pokedex_cmp.domain.security

import java.security.MessageDigest

actual fun passwordHex(input: String): String {
    return MessageDigest.getInstance("SHA-256").digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
}