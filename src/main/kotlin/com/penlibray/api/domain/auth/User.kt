package com.penlibray.api.domain.auth

data class User(
    val id: UserId? = null,        // DB 내부 PK
    val accountId: AccountId,      // 계정 식별자 (email처럼 사용)
    val name: String,

    val description: String, //유저 상태 메시지
    val profileImageUrl: String? = null // 유저 프로필 이미지
)