package com.penlibray.api.domain.auth

data class UserId(val value: String) {
    // 필요하다면 이곳에 유효성 검사 로직 등을 추가할 수 있습니다.
    init {
//        require(value > 0) { "User ID must be positive" }
    }
}