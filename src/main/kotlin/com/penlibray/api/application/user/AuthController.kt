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

    @Operation(summary = "익명 토큰 생성", description = "익명 사용자를 위한 토큰을 생성합니다.")
    @PostMapping("/anonymous")
    @ResponseStatus(HttpStatus.CREATED)
    fun createAnonymousToken(): AuthResponse {
        return authService.createAnonymousToken()
    }

    @Operation(summary = "회원가입", description = "새로운 사용자를 등록합니다.")
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    fun signup(): AuthResponse {
        return authService.signup(SignupRequest())
    }

    @Operation(summary = "로그인", description = "accountId로 로그인합니다.")
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequestDto): AuthResponse {
        return authService.login(LoginRequest(accountId = request.accountId))
    }
}

data class LoginRequestDto(
    @field:NotBlank(message = "accountId는 필수입니다.")
    val accountId: String
)