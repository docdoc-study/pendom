package com.penlibray.api.domain.auth

enum class TokenType(val prefix: String, val expirationDays: Long?) {
    ANONYMOUS("anonymous_", 7),  // 7일 만료
    USER("user_", null)          // 만료 없음
}