package com.penlibray.api.application.user

import com.penlibray.api.domain.auth.AuthResponse
import com.penlibray.api.domain.auth.AuthService
import com.penlibray.api.domain.auth.LoginRequest
import com.penlibray.api.domain.auth.SignupRequest
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@Tag(name = "Auth", description = "인증 API")
@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService
) {

    @Operation(summary = "익명 토큰 발급", description = "비로그인 사용자를 위한 익명 계정을 생성합니다 (7일 만료)")
    @PostMapping("/anonymous")
    @ResponseStatus(HttpStatus.CREATED)
    fun createAnonymousToken(): AuthResponse {
        return authService.createAnonymousToken()
    }

    @Operation(summary = "회원가입", description = "정식 회원 계정을 생성합니다 (만료 없음)")
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    fun signup(): AuthResponse {
        return authService.signup(SignupRequest())
    }

    @Operation(summary = "로그인", description = "AccountId로 로그인하여 JWT 토큰을 발급받습니다")
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequestDto): AuthResponse {
        return authService.login(LoginRequest(accountId = request.accountId))
    }
}

data class LoginRequestDto(
    @field:NotBlank(message = "accountId는 필수입니다.")
    val accountId: String
)