package com.penlibray.api.domain.auth

import com.penlibray.api.domain.exception.DuplicateEmailException
import com.penlibray.api.domain.exception.InvalidCredentialsException
import com.penlibray.api.infrastructure.jpa.UserJpaEntity
import com.penlibray.api.infrastructure.jpa.UserRepository
import com.penlibray.api.infrastructure.security.JwtTokenProvider
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider
) {

    fun signup(request: SignupRequest): AuthResponse {
        if (userRepository.existsByEmail(request.email)) {
            throw DuplicateEmailException()
        }

        val encodedPassword = passwordEncoder.encode(request.password)
        val user = User(
            email = request.email,
            password = encodedPassword,
            name = request.name
        )

        val savedUser = userRepository.save(UserJpaEntity.from(user))
        val token = jwtTokenProvider.generateToken(savedUser.email)

        return AuthResponse(
            token = token,
            email = savedUser.email,
            name = savedUser.name
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val userEntity = userRepository.findByEmail(request.email)
            ?: throw InvalidCredentialsException()

        if (!passwordEncoder.matches(request.password, userEntity.password)) {
            throw InvalidCredentialsException()
        }

        val token = jwtTokenProvider.generateToken(userEntity.email)

        return AuthResponse(
            token = token,
            email = userEntity.email,
            name = userEntity.name
        )
    }
}

data class SignupRequest(
    val email: String,
    val password: String,
    val name: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val email: String,
    val name: String
)