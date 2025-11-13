package com.penlibray.api.domain.auth

import com.penlibray.api.domain.exception.DuplicateTokenException
import com.penlibray.api.domain.exception.InvalidCredentialsException
import com.penlibray.api.infrastructure.jpa.UserJpaEntity
import com.penlibray.api.infrastructure.jpa.UserRepository
import com.penlibray.api.infrastructure.security.JwtTokenProvider
import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val jwtTokenProvider: JwtTokenProvider
) {

    // 익명 토큰 생성
    fun createAnonymousToken(): AuthResponse {
        val accountId = AccountId.generate(TokenType.ANONYMOUS)

        val user = User(
            id = null,
            accountId = accountId,
            name = generateRandomName(),
            description = "",
            profileImageUrl = null
        )

        val savedUser = userRepository.save(UserJpaEntity.from(user))
        val token = jwtTokenProvider.generateToken(savedUser.accountId, TokenType.ANONYMOUS)

        return AuthResponse(
            token = token,
            accountId = savedUser.accountId,
            name = savedUser.name
        )
    }

    // 회원가입
    fun signup(request: SignupRequest): AuthResponse {
        val accountId = AccountId.generate(TokenType.USER)

        if (userRepository.existsByAccountId(accountId.value)) {
            throw DuplicateTokenException()
        }

        val user = User(
            id = null,
            accountId = accountId,
            name = generateRandomName(),
            description = "",
            profileImageUrl = null
        )

        val savedUser = userRepository.save(UserJpaEntity.from(user))
        val token = jwtTokenProvider.generateToken(savedUser.accountId, TokenType.USER)

        return AuthResponse(
            token = token,
            accountId = savedUser.accountId,
            name = savedUser.name
        )
    }

    // 로그인 (accountId로 로그인)
    fun login(request: LoginRequest): AuthResponse {
        val userEntity = userRepository.findByAccountId(request.accountId)
            ?: throw InvalidCredentialsException()

        val accountId = AccountId.from(userEntity.accountId)
        val token = jwtTokenProvider.generateToken(userEntity.accountId, accountId.getType())

        return AuthResponse(
            token = token,
            accountId = userEntity.accountId,
            name = userEntity.name
        )
    }

    private fun generateRandomName(): String {
        // TODO: 랜덤 이름 생성 로직 구현
        return "익명${(1000..9999).random()}"
    }
}

data class SignupRequest(
    val dummy: String = "" // 현재는 받을 파라미터 없음
)

data class LoginRequest(
    val accountId: String
)

@Schema(description = "인증 응답")
data class AuthResponse(
    @field:Schema(
        description = "JWT 토큰",
        example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
    )
    val token: String,

    @field:Schema(
        description = "계정 식별자 (anonymous_xxx 또는 user_xxx)",
        example = "user_abc123def456"
    )
    val accountId: String,

    @field:Schema(
        description = "사용자 이름",
        example = "익명1234"
    )
    val name: String
)