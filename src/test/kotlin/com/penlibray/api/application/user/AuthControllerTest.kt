package com.penlibray.api.application.user

import com.fasterxml.jackson.databind.ObjectMapper
import com.penlibray.api.domain.auth.AccountId
import com.penlibray.api.domain.auth.TokenType
import com.penlibray.api.domain.auth.User
import com.penlibray.api.infrastructure.jpa.UserJpaEntity
import com.penlibray.api.infrastructure.jpa.UserRepository
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.restdocs.AutoConfigureRestDocs
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document
import org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post
import org.springframework.restdocs.payload.JsonFieldType
import org.springframework.restdocs.payload.PayloadDocumentation.*
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@AutoConfigureRestDocs
@Transactional
class AuthControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var userRepository: UserRepository

    @BeforeEach
    fun setUp() {
        userRepository.deleteAll()
    }

    @Test
    fun `익명 토큰 발급 성공`() {
        mockMvc.postJson("/api/auth/anonymous") {
            expectStatus(201)
            expectJsonPath("$.token").exists()
            expectJsonPath("$.accountId").value(startsWith("anonymous_"))
            expectJsonPath("$.name").exists()

            documentAs("auth-anonymous") {
                responseFields(
                    "token" type JsonFieldType.STRING means "JWT 토큰",
                    "accountId" type JsonFieldType.STRING means "계정 식별자 (anonymous_xxx 형식)",
                    "name" type JsonFieldType.STRING means "랜덤 생성된 사용자 이름"
                )
            }
        }
    }

    @Test
    fun `회원가입 성공`() {
        mockMvc.postJson("/api/auth/signup") {
            expectStatus(201)
            expectJsonPath("$.token").exists()
            expectJsonPath("$.accountId").value(startsWith("user_"))
            expectJsonPath("$.name").exists()

            documentAs("auth-signup") {
                responseFields(
                    "token" type JsonFieldType.STRING means "JWT 토큰",
                    "accountId" type JsonFieldType.STRING means "계정 식별자 (user_xxx 형식)",
                    "name" type JsonFieldType.STRING means "랜덤 생성된 사용자 이름"
                )
            }
        }
    }

    @Test
    fun `로그인 성공`() {
        // Given
        val accountId = AccountId.generate(TokenType.USER)
        val user = User(
            id = null,
            accountId = accountId,
            name = "테스트유저"
        )
        userRepository.save(UserJpaEntity.from(user))

        // When & Then
        mockMvc.postJson("/api/auth/login", body = mapOf("accountId" to accountId.value)) {
            expectStatus(200)
            expectJsonPath("$.token").exists()
            expectJsonPath("$.accountId").value(accountId.value)
            expectJsonPath("$.name").value("테스트유저")

            documentAs("auth-login") {
                requestFields(
                    "accountId" type JsonFieldType.STRING means "계정 식별자 (anonymous_xxx 또는 user_xxx 형식)"
                )
                responseFields(
                    "token" type JsonFieldType.STRING means "JWT 토큰",
                    "accountId" type JsonFieldType.STRING means "계정 식별자",
                    "name" type JsonFieldType.STRING means "사용자 이름"
                )
            }
        }
    }

    @Test
    fun `로그인 실패 - 존재하지 않는 accountId`() {
        mockMvc.postJson("/api/auth/login", body = mapOf("accountId" to "user_nonexistent")) {
            expectStatus(400)
            expectJsonPath("$.code").value("INVALID_CREDENTIALS")
            expectJsonPath("$.message").exists()
            expectJsonPath("$.timestamp").exists()

            documentAs("auth-login-fail") {
                requestFields(
                    "accountId" type JsonFieldType.STRING means "존재하지 않는 계정 식별자"
                )
                responseFields(
                    "code" type JsonFieldType.STRING means "에러 코드",
                    "message" type JsonFieldType.STRING means "에러 메시지",
                    "timestamp" type JsonFieldType.STRING means "발생 시간"
                )
            }
        }
    }

    // DSL Extension Functions
    private fun MockMvc.postJson(
        url: String,
        body: Any? = null,
        block: TestResultDsl.() -> Unit
    ) {
        val resultActions = this.perform(
            post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .apply {
                    if (body != null) {
                        content(objectMapper.writeValueAsString(body))
                    }
                }
        )

        TestResultDsl(resultActions).apply(block)
    }
}

// DSL 클래스들
class TestResultDsl(private val resultActions: ResultActions) {

    fun expectStatus(status: Int) {
        resultActions.andExpect(status().`is`(status))
    }

    fun expectJsonPath(path: String) = JsonPathDsl(resultActions, path)

    fun documentAs(identifier: String, block: DocumentDsl.() -> Unit) {
        val docDsl = DocumentDsl()
        docDsl.apply(block)

        resultActions.andDo(
            document(
                identifier,
                *docDsl.build()
            )
        )
    }

    inner class JsonPathDsl(
        private val resultActions: ResultActions,
        private val path: String
    ) {
        fun exists() {
            resultActions.andExpect(jsonPath(path).exists())
        }

        fun value(matcher: org.hamcrest.Matcher<*>) {
            resultActions.andExpect(jsonPath(path).value(matcher))
        }

        fun value(value: Any) {
            resultActions.andExpect(jsonPath(path).value(value))
        }
    }
}

class DocumentDsl {
    private val snippets = mutableListOf<org.springframework.restdocs.snippet.Snippet>()

    fun requestFields(vararg fields: FieldDescriptorDsl) {
        snippets.add(
            requestFields(
                fields.map { it.toFieldDescriptor() }
            )
        )
    }

    fun responseFields(vararg fields: FieldDescriptorDsl) {
        snippets.add(
            responseFields(
                fields.map { it.toFieldDescriptor() }
            )
        )
    }

    fun build() = snippets.toTypedArray()
}

data class FieldDescriptorDsl(
    val path: String,
    val fieldType: JsonFieldType,
    val description: String
) {
    fun toFieldDescriptor() = fieldWithPath(path).type(fieldType).description(description)
}

// Infix functions for cleaner syntax
infix fun String.type(fieldType: JsonFieldType) = FieldDescriptorDslBuilder(this, fieldType)

class FieldDescriptorDslBuilder(private val path: String, private val fieldType: JsonFieldType) {
    infix fun means(description: String) = FieldDescriptorDsl(path, fieldType, description)
}