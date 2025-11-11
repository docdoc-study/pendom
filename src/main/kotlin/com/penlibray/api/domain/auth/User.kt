package com.penlibray.api.domain.auth

data class User(
    val id: Long? = null,
    val email: String,
    val password: String,
    val name: String
)