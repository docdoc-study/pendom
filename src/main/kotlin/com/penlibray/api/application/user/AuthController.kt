package com.penlibray.api.application.user

import com.penlibray.api.domain.auth.AuthResponse
import com.penlibray.api.domain.auth.AuthService
import com.penlibray.api.domain.auth.LoginRequest
import com.penlibray.api.domain.auth.SignupRequest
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

    @PostMapping("/anonymous")
    @ResponseStatus(HttpStatus.CREATED)
    fun createAnonymousToken(): AuthResponse {
        return authService.createAnonymousToken()
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    fun signup(): AuthResponse {
        return authService.signup(SignupRequest())
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequestDto): AuthResponse {
        return authService.login(LoginRequest(accountId = request.accountId))
    }
}

data class LoginRequestDto(
    @field:NotBlank(message = "accountId는 필수입니다.")
    val accountId: String
)