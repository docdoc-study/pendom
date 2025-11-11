package com.penlibray.api.domain.exception

open class BusinessException(
    override val message: String,
    val errorCode: ErrorCode
) : RuntimeException(message)

class DuplicateTokenException(message: String = "이미 존재하는 token입니다.") :
    BusinessException(message, ErrorCode.DUPLICATE_EMAIL)

class InvalidCredentialsException(message: String = "이메일 또는 비밀번호가 일치하지 않습니다.") :
    BusinessException(message, ErrorCode.INVALID_CREDENTIALS)

class UserNotFoundException(message: String = "사용자를 찾을 수 없습니다.") :
    BusinessException(message, ErrorCode.USER_NOT_FOUND)