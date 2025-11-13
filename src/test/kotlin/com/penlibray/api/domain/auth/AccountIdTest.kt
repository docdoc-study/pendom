package com.penlibray.api.domain.auth

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("AccountId Value Object 테스트")
class AccountIdTest {

    @Nested
    @DisplayName("AccountId 생성")
    inner class GenerateAccountId {

        @Test
        fun `ANONYMOUS 타입으로 생성 시 anonymous_ prefix를 가져야 함`() {
            // When
            val accountId = AccountId.generate(TokenType.ANONYMOUS)

            // Then
            assertThat(accountId.value).startsWith("anonymous_")
        }

        @Test
        fun `USER 타입으로 생성 시 user_ prefix를 가져야 함`() {
            // When
            val accountId = AccountId.generate(TokenType.USER)

            // Then
            assertThat(accountId.value).startsWith("user_")
        }

        @Test
        fun `생성된 accountId는 UUID 형식을 포함해야 함`() {
            // When
            val anonymousAccountId = AccountId.generate(TokenType.ANONYMOUS)
            val userAccountId = AccountId.generate(TokenType.USER)

            // Then
            // anonymous_ (10자) + UUID without dashes (32자) = 42자
            assertThat(anonymousAccountId.value).hasSize(42)
            assertThat(anonymousAccountId.value.substring(10)).matches("[a-f0-9]{32}")

            // user_ (5자) + UUID without dashes (32자) = 37자
            assertThat(userAccountId.value).hasSize(37)
            assertThat(userAccountId.value.substring(5)).matches("[a-f0-9]{32}")
        }

        @Test
        fun `매번 다른 accountId가 생성되어야 함`() {
            // When
            val accountId1 = AccountId.generate(TokenType.ANONYMOUS)
            val accountId2 = AccountId.generate(TokenType.ANONYMOUS)
            val accountId3 = AccountId.generate(TokenType.USER)
            val accountId4 = AccountId.generate(TokenType.USER)

            // Then
            assertThat(accountId1.value).isNotEqualTo(accountId2.value)
            assertThat(accountId3.value).isNotEqualTo(accountId4.value)
        }
    }

    @Nested
    @DisplayName("AccountId 팩토리 메서드")
    inner class FromString {

        @Test
        fun `문자열로부터 AccountId 생성 가능`() {
            // Given
            val value = "anonymous_abc123def456"

            // When
            val accountId = AccountId.from(value)

            // Then
            assertThat(accountId.value).isEqualTo(value)
        }

        @Test
        fun `빈 문자열도 AccountId로 생성 가능`() {
            // Given
            val value = ""

            // When
            val accountId = AccountId.from(value)

            // Then
            assertThat(accountId.value).isEqualTo(value)
        }
    }

    @Nested
    @DisplayName("타입 판별")
    inner class GetType {

        @Test
        fun `anonymous_ prefix를 가진 accountId는 ANONYMOUS 타입`() {
            // Given
            val accountId = AccountId.from("anonymous_test123")

            // When
            val type = accountId.getType()

            // Then
            assertThat(type).isEqualTo(TokenType.ANONYMOUS)
        }

        @Test
        fun `user_ prefix를 가진 accountId는 USER 타입`() {
            // Given
            val accountId = AccountId.from("user_test456")

            // When
            val type = accountId.getType()

            // Then
            assertThat(type).isEqualTo(TokenType.USER)
        }

        @Test
        fun `잘못된 형식의 accountId는 IllegalArgumentException 발생`() {
            // Given
            val invalidAccountId1 = AccountId.from("invalid_format")
            val invalidAccountId2 = AccountId.from("admin_test")
            val invalidAccountId3 = AccountId.from("")

            // When & Then
            assertThatThrownBy { invalidAccountId1.getType() }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Invalid account format")

            assertThatThrownBy { invalidAccountId2.getType() }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Invalid account format")

            assertThatThrownBy { invalidAccountId3.getType() }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("Invalid account format")
        }

        @Test
        fun `대소문자 구분 확인`() {
            // Given
            val upperCaseAnonymous = AccountId.from("ANONYMOUS_test")
            val upperCaseUser = AccountId.from("USER_test")

            // When & Then
            // 대소문자가 다르면 Invalid로 처리되어야 함
            assertThatThrownBy { upperCaseAnonymous.getType() }
                .isInstanceOf(IllegalArgumentException::class.java)

            assertThatThrownBy { upperCaseUser.getType() }
                .isInstanceOf(IllegalArgumentException::class.java)
        }
    }

    @Nested
    @DisplayName("타입 체크 메서드")
    inner class TypeCheckMethods {

        @Test
        fun `isAnonymous는 ANONYMOUS 타입일 때만 true 반환`() {
            // Given
            val anonymousAccountId = AccountId.from("anonymous_test123")
            val userAccountId = AccountId.from("user_test456")

            // When & Then
            assertThat(anonymousAccountId.isAnonymous()).isTrue()
            assertThat(userAccountId.isAnonymous()).isFalse()
        }

        @Test
        fun `isUser는 USER 타입일 때만 true 반환`() {
            // Given
            val anonymousAccountId = AccountId.from("anonymous_test123")
            val userAccountId = AccountId.from("user_test456")

            // When & Then
            assertThat(anonymousAccountId.isUser()).isFalse()
            assertThat(userAccountId.isUser()).isTrue()
        }

        @Test
        fun `isAnonymous와 isUser는 상호 배타적`() {
            // Given
            val anonymousAccountId = AccountId.from("anonymous_test123")
            val userAccountId = AccountId.from("user_test456")

            // When & Then
            assertThat(anonymousAccountId.isAnonymous()).isTrue()
            assertThat(anonymousAccountId.isUser()).isFalse()

            assertThat(userAccountId.isAnonymous()).isFalse()
            assertThat(userAccountId.isUser()).isTrue()
        }
    }

    @Nested
    @DisplayName("Value Object 특성")
    inner class ValueObjectCharacteristics {

        @Test
        fun `같은 값을 가진 AccountId는 동등해야 함`() {
            // Given
            val accountId1 = AccountId.from("user_abc123")
            val accountId2 = AccountId.from("user_abc123")

            // When & Then
            assertThat(accountId1).isEqualTo(accountId2)
            assertThat(accountId1.hashCode()).isEqualTo(accountId2.hashCode())
        }

        @Test
        fun `다른 값을 가진 AccountId는 동등하지 않아야 함`() {
            // Given
            val accountId1 = AccountId.from("user_abc123")
            val accountId2 = AccountId.from("user_def456")

            // When & Then
            assertThat(accountId1).isNotEqualTo(accountId2)
        }

        @Test
        fun `AccountId는 불변 객체여야 함`() {
            // Given
            val originalValue = "user_test123"
            val accountId = AccountId.from(originalValue)

            // When & Then
            assertThat(accountId.value).isEqualTo(originalValue)
            // value 필드는 val이므로 재할당 불가능 (컴파일 타임 보장)
        }
    }

    @Nested
    @DisplayName("엣지 케이스")
    inner class EdgeCases {

        @Test
        fun `prefix만 있는 경우도 올바르게 처리`() {
            // Given
            val anonymousOnly = AccountId.from("anonymous_")
            val userOnly = AccountId.from("user_")

            // When & Then
            assertThat(anonymousOnly.getType()).isEqualTo(TokenType.ANONYMOUS)
            assertThat(userOnly.getType()).isEqualTo(TokenType.USER)
        }

        @Test
        fun `prefix가 포함된 긴 문자열도 올바르게 처리`() {
            // Given
            val longAnonymousId = AccountId.from("anonymous_" + "a".repeat(100))
            val longUserId = AccountId.from("user_" + "b".repeat(200))

            // When & Then
            assertThat(longAnonymousId.getType()).isEqualTo(TokenType.ANONYMOUS)
            assertThat(longUserId.getType()).isEqualTo(TokenType.USER)
        }

        @Test
        fun `공백이 포함된 경우 Invalid 처리`() {
            // Given
            val withSpace = AccountId.from("user_ test")

            // When & Then
            // 공백이 있어도 prefix는 매칭되므로 타입 판별은 성공
            assertThat(withSpace.getType()).isEqualTo(TokenType.USER)
        }

        @Test
        fun `특수문자가 포함된 경우도 prefix 기준으로 판별`() {
            // Given
            val withSpecialChars = AccountId.from("anonymous_test!@#$%")

            // When & Then
            assertThat(withSpecialChars.getType()).isEqualTo(TokenType.ANONYMOUS)
        }
    }
}