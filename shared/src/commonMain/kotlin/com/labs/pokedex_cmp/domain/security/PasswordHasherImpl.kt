package com.labs.pokedex_cmp.domain.security

expect fun passwordHex(input: String): String

class PasswordHasherImpl : PasswordHasher {

    override fun hash(raw: String): String {
        return passwordHex(raw)
    }

    override fun verify(raw: String, hashed: String): Boolean {
        return passwordHex(input = raw) == hashed
    }
}