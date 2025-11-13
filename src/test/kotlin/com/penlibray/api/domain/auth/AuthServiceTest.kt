package com.penlibray.api.domain.auth

import com.penlibray.api.domain.exception.DuplicateTokenException
import com.penlibray.api.domain.exception.InvalidCredentialsException
import com.penlibray.api.infrastructure.jpa.UserJpaEntity
import com.penlibray.api.infrastructure.jpa.UserRepository
import com.penlibray.api.infrastructure.security.JwtTokenProvider
import io.mockk.*
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.*

@DisplayName("AuthService 도메인 테스트")
class AuthServiceTest {

    private val userRepository: UserRepository = mockk()
    private val jwtTokenProvider: JwtTokenProvider = mockk()
    private val authService = AuthService(userRepository, jwtTokenProvider)

    @AfterEach
    fun tearDown() {
        clearAllMocks()
    }

    @Nested
    @DisplayName("익명 토큰 생성")
    inner class CreateAnonymousToken {

        @Test
        fun `익명 사용자 생성 및 토큰 발급 성공`() {
            // Given
            val expectedAccountId = "anonymous_${UUID.randomUUID().toString().replace("-", "")}"
            val expectedName = "익명1234"
            val expectedToken = "mock_jwt_token_anonymous"

            val savedEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = expectedAccountId,
                name = expectedName
            )

            every { userRepository.save(any()) } returns savedEntity
            every { jwtTokenProvider.generateToken(expectedAccountId, TokenType.ANONYMOUS) } returns expectedToken

            // When
            val result = authService.createAnonymousToken()

            // Then
            assertThat(result.token).isEqualTo(expectedToken)
            assertThat(result.accountId).startsWith("anonymous_")
            assertThat(result.name).startsWith("익명")

            verify(exactly = 1) {
                userRepository.save(match {
                    it.accountId.startsWith("anonymous_") && it.name.startsWith("익명")
                })
            }
            verify(exactly = 1) { jwtTokenProvider.generateToken(expectedAccountId, TokenType.ANONYMOUS) }
        }

        @Test
        fun `익명 사용자는 anonymous_ prefix를 가진 accountId가 생성되어야 함`() {
            // Given
            val generatedAccountId = "anonymous_${UUID.randomUUID().toString().replace("-", "")}"
            val savedEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = generatedAccountId,
                name = "익명9999"
            )

            every { userRepository.save(any()) } returns savedEntity
            every { jwtTokenProvider.generateToken(any(), TokenType.ANONYMOUS) } returns "token"

            // When
            val result = authService.createAnonymousToken()

            // Then
            assertThat(result.accountId).startsWith("anonymous_")
            assertThat(result.accountId).hasSize(42) // "anonymous_" (10) + UUID without dashes (32)
        }

        @Test
        fun `랜덤 이름이 생성되어야 함`() {
            // Given
            val savedEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = "anonymous_test",
                name = "익명5678"
            )

            every { userRepository.save(any()) } returns savedEntity
            every { jwtTokenProvider.generateToken(any(), TokenType.ANONYMOUS) } returns "token"

            // When
            val result = authService.createAnonymousToken()

            // Then
            assertThat(result.name).matches("익명\\d{4}") // 익명 + 4자리 숫자
        }
    }

    @Nested
    @DisplayName("회원가입")
    inner class Signup {

        @Test
        fun `회원가입 성공`() {
            // Given
            val request = SignupRequest()
            val expectedAccountId = "user_${UUID.randomUUID().toString().replace("-", "")}"
            val expectedName = "익명5678"
            val expectedToken = "mock_jwt_token_user"

            val savedEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = expectedAccountId,
                name = expectedName
            )

            every { userRepository.existsByAccountId(any()) } returns false
            every { userRepository.save(any()) } returns savedEntity
            every { jwtTokenProvider.generateToken(expectedAccountId, TokenType.USER) } returns expectedToken

            // When
            val result = authService.signup(request)

            // Then
            assertThat(result.token).isEqualTo(expectedToken)
            assertThat(result.accountId).startsWith("user_")
            assertThat(result.name).startsWith("익명")

            verify(exactly = 1) { userRepository.existsByAccountId(any()) }
            verify(exactly = 1) {
                userRepository.save(match {
                    it.accountId.startsWith("user_") && it.name.startsWith("익명")
                })
            }
            verify(exactly = 1) { jwtTokenProvider.generateToken(expectedAccountId, TokenType.USER) }
        }

        @Test
        fun `회원가입 시 user_ prefix를 가진 accountId가 생성되어야 함`() {
            // Given
            val request = SignupRequest()
            val generatedAccountId = "user_${UUID.randomUUID().toString().replace("-", "")}"
            val savedEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = generatedAccountId,
                name = "익명1111"
            )

            every { userRepository.existsByAccountId(any()) } returns false
            every { userRepository.save(any()) } returns savedEntity
            every { jwtTokenProvider.generateToken(any(), TokenType.USER) } returns "token"

            // When
            val result = authService.signup(request)

            // Then
            assertThat(result.accountId).startsWith("user_")
            assertThat(result.accountId).hasSize(37) // "user_" (5) + UUID without dashes (32)
        }

        @Test
        fun `중복된 accountId 존재 시 DuplicateTokenException 발생`() {
            // Given
            val request = SignupRequest()
            every { userRepository.existsByAccountId(any()) } returns true

            // When & Then
            assertThatThrownBy { authService.signup(request) }
                .isInstanceOf(DuplicateTokenException::class.java)

            verify(exactly = 1) { userRepository.existsByAccountId(any()) }
            verify(exactly = 0) { userRepository.save(any()) }
            verify(exactly = 0) { jwtTokenProvider.generateToken(any(), any()) }
        }

        @Test
        fun `중복 체크 후 저장 전까지 다른 메서드가 호출되지 않아야 함`() {
            // Given
            val request = SignupRequest()
            every { userRepository.existsByAccountId(any()) } returns true

            // When
            try {
                authService.signup(request)
            } catch (e: DuplicateTokenException) {
                // Expected exception
            }

            // Then
            verifyOrder {
                userRepository.existsByAccountId(any())
            }
            verify(exactly = 0) { userRepository.save(any()) }
        }
    }

    @Nested
    @DisplayName("로그인")
    inner class Login {

        @Test
        fun `로그인 성공 - 정식 회원`() {
            // Given
            val accountId = "user_abc123def456"
            val request = LoginRequest(accountId = accountId)
            val expectedToken = "mock_jwt_token"

            val userEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = accountId,
                name = "테스트유저"
            )

            every { userRepository.findByAccountId(accountId) } returns userEntity
            every { jwtTokenProvider.generateToken(accountId, TokenType.USER) } returns expectedToken

            // When
            val result = authService.login(request)

            // Then
            assertThat(result.token).isEqualTo(expectedToken)
            assertThat(result.accountId).isEqualTo(accountId)
            assertThat(result.name).isEqualTo("테스트유저")

            verify(exactly = 1) { userRepository.findByAccountId(accountId) }
            verify(exactly = 1) { jwtTokenProvider.generateToken(accountId, TokenType.USER) }
        }

        @Test
        fun `로그인 성공 - 익명 사용자`() {
            // Given
            val accountId = "anonymous_xyz789abc012"
            val request = LoginRequest(accountId = accountId)
            val expectedToken = "mock_jwt_token_anonymous"

            val userEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = accountId,
                name = "익명1234"
            )

            every { userRepository.findByAccountId(accountId) } returns userEntity
            every { jwtTokenProvider.generateToken(accountId, TokenType.ANONYMOUS) } returns expectedToken

            // When
            val result = authService.login(request)

            // Then
            assertThat(result.token).isEqualTo(expectedToken)
            assertThat(result.accountId).isEqualTo(accountId)
            assertThat(result.name).isEqualTo("익명1234")

            verify(exactly = 1) { userRepository.findByAccountId(accountId) }
            verify(exactly = 1) { jwtTokenProvider.generateToken(accountId, TokenType.ANONYMOUS) }
        }

        @Test
        fun `존재하지 않는 accountId로 로그인 시 InvalidCredentialsException 발생`() {
            // Given
            val accountId = "user_nonexistent"
            val request = LoginRequest(accountId = accountId)

            every { userRepository.findByAccountId(accountId) } returns null

            // When & Then
            assertThatThrownBy { authService.login(request) }
                .isInstanceOf(InvalidCredentialsException::class.java)

            verify(exactly = 1) { userRepository.findByAccountId(accountId) }
            verify(exactly = 0) { jwtTokenProvider.generateToken(any(), any()) }
        }

        @Test
        fun `로그인 시 accountId의 타입에 따라 올바른 TokenType이 전달되어야 함`() {
            // Given
            val userAccountId = "user_test123"
            val anonymousAccountId = "anonymous_test456"

            val userEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = userAccountId,
                name = "정식유저"
            )

            val anonymousEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = anonymousAccountId,
                name = "익명유저"
            )

            every { userRepository.findByAccountId(userAccountId) } returns userEntity
            every { userRepository.findByAccountId(anonymousAccountId) } returns anonymousEntity
            every { jwtTokenProvider.generateToken(any(), any()) } returns "token"

            // When
            authService.login(LoginRequest(userAccountId))
            authService.login(LoginRequest(anonymousAccountId))

            // Then
            verify(exactly = 1) { jwtTokenProvider.generateToken(userAccountId, TokenType.USER) }
            verify(exactly = 1) { jwtTokenProvider.generateToken(anonymousAccountId, TokenType.ANONYMOUS) }
        }
    }

    @Nested
    @DisplayName("비즈니스 규칙 검증")
    inner class BusinessRules {

        @Test
        fun `익명 토큰과 회원가입은 서로 다른 prefix를 사용해야 함`() {
            // Given
            val anonymousEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = "anonymous_test",
                name = "익명"
            )

            val userEntity = UserJpaEntity(
                id = UUID.randomUUID().toString(),
                accountId = "user_test",
                name = "유저"
            )

            every { userRepository.save(any()) } returnsMany listOf(anonymousEntity, userEntity)
            every { userRepository.existsByAccountId(any()) } returns false
            every { jwtTokenProvider.generateToken(any(), any()) } returns "token"

            // When
            val anonymousResult = authService.createAnonymousToken()
            val userResult = authService.signup(SignupRequest())

            // Then
            assertThat(anonymousResult.accountId).startsWith("anonymous_")
            assertThat(userResult.accountId).startsWith("user_")
            assertThat(anonymousResult.accountId).isNotEqualTo(userResult.accountId)
        }

        @Test
        fun `생성된 모든 사용자는 이름을 가져야 함`() {
            // Given
            every { userRepository.save(any()) } answers {
                val entity = firstArg<UserJpaEntity>()
                assertThat(entity.name).isNotBlank()
                entity
            }
            every { userRepository.existsByAccountId(any()) } returns false
            every { jwtTokenProvider.generateToken(any(), any()) } returns "token"

            // When
            authService.createAnonymousToken()
            authService.signup(SignupRequest())

            // Then
            verify(exactly = 2) { userRepository.save(any()) }
        }
    }
}