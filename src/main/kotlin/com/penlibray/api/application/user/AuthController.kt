package com.penlibray.api.application.user

import com.penlibray.api.domain.auth.AuthResponse
import com.penlibray.api.domain.auth.AuthService
import com.penlibray.api.domain.auth.LoginRequest
import com.penlibray.api.domain.auth.SignupRequest
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    fun signup(@Valid @RequestBody request: SignupRequestDto): AuthResponse {
        return authService.signup(
            SignupRequest(
                email = request.email,
                password = request.password,
                name = request.name
            )
        )
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequestDto): AuthResponse {
        return authService.login(
            LoginRequest(
                email = request.email,
                password = request.password
            )
        )
    }
}

data class SignupRequestDto(
    @field:Email(message = "올바른 이메일 형식이 아닙니다.")
    @field:NotBlank(message = "이메일은 필수입니다.")
    val email: String,

    @field:NotBlank(message = "비밀번호는 필수입니다.")
    @field:Size(min = 8, message = "비밀번호는 최소 8자 이상이어야 합니다.")
    val password: String,

    @field:NotBlank(message = "이름은 필수입니다.")
    val name: String
)

data class LoginRequestDto(
    @field:Email(message = "올바른 이메일 형식이 아닙니다.")
    @field:NotBlank(message = "이메일은 필수입니다.")
    val email: String,

    @field:NotBlank(message = "비밀번호는 필수입니다.")
    val password: String
)