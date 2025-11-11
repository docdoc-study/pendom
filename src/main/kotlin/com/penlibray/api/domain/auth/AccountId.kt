package com.penlibray.api.domain.auth

import java.util.*

/**
 * AccountId - 사용자 계정 식별자
 *
 * 이메일처럼 사용되는 비즈니스 식별자입니다.
 * - anonymous_xxx: 익명 사용자
 * - user_xxx: 정식 회원
 */
@JvmInline
value class AccountId(val value: String) {
    companion object {
        fun generate(type: TokenType): AccountId {
            val uuid = UUID.randomUUID().toString().replace("-", "")
            return AccountId("${type.prefix}$uuid")
        }

        fun from(value: String): AccountId {
            return AccountId(value)
        }
    }

    fun getType(): TokenType {
        return when {
            value.startsWith(TokenType.ANONYMOUS.prefix) -> TokenType.ANONYMOUS
            value.startsWith(TokenType.USER.prefix) -> TokenType.USER
            else -> throw IllegalArgumentException("Invalid account format")
        }
    }

    fun isAnonymous(): Boolean = getType() == TokenType.ANONYMOUS
    fun isUser(): Boolean = getType() == TokenType.USER
}