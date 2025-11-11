package com.penlibray.api.infrastructure.exception

import com.penlibray.api.domain.exception.BusinessException
import com.penlibray.api.domain.exception.ErrorCode
import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.LocalDateTime

/**
 * Global Exception Handler
 *
 * 모든 컨트롤러에서 발생하는 예외를 중앙에서 처리합니다.
 *
 * ## 사용 예시
 *
 * ### 비즈니스 예외 발생
 * ```kotlin
 * @Service
 * class UserService {
 *     fun signup(email: String) {
 *         if (userRepository.existsByEmail(email)) {
 *             throw DuplicateEmailException() // Global에서 자동으로 처리됨
 *         }
 *     }
 * }
 * ```
 *
 * ### 컨트롤러별 특수한 처리가 필요한 경우 (Local Exception Handler 사용)
 * ```kotlin
 * @RestController
 * class FileUploadController {
 *
 *     @PostMapping("/upload")
 *     fun uploadFile(@RequestParam file: MultipartFile) { ... }
 *
 *     // 파일 업로드에만 특화된 예외 처리
 *     @ExceptionHandler(MaxUploadSizeExceededException::class)
 *     fun handleFileSizeError(e: MaxUploadSizeExceededException): ResponseEntity<FileErrorResponse> {
 *         return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
 *             .body(FileErrorResponse(
 *                 message = "파일 크기는 10MB를 초과할 수 없습니다.",
 *                 maxSize = "10MB",
 *                 uploadedSize = e.actualSize
 *             ))
 *     }
 * }
 * ```
 *
 * ## 원칙
 * - Global: 공통 예외, 표준화된 응답 필요한 경우
 * - Local: 특정 컨트롤러에만 해당되는 특수한 처리가 필요한 경우
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(e: BusinessException): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            code = e.errorCode.name,
            message = e.message,
            timestamp = LocalDateTime.now()
        )
        return ResponseEntity.status(e.errorCode.status).body(errorResponse)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(e: MethodArgumentNotValidException): ResponseEntity<ValidationErrorResponse> {
        val errors = e.bindingResult.allErrors.associate { error ->
            val fieldName = (error as FieldError).field
            val errorMessage = error.defaultMessage ?: "유효하지 않은 값입니다."
            fieldName to errorMessage
        }

        val errorResponse = ValidationErrorResponse(
            code = ErrorCode.INVALID_INPUT_VALUE.name,
            message = "입력값 검증에 실패했습니다.",
            errors = errors,
            timestamp = LocalDateTime.now()
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(e: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            code = ErrorCode.INVALID_INPUT_VALUE.name,
            message = e.message ?: "잘못된 요청입니다.",
            timestamp = LocalDateTime.now()
        )
        return ResponseEntity.badRequest().body(errorResponse)
    }

    @ExceptionHandler(Exception::class)
    fun handleException(e: Exception): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            code = ErrorCode.INTERNAL_SERVER_ERROR.name,
            message = "서버 오류가 발생했습니다.",
            timestamp = LocalDateTime.now()
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
    }
}

@Schema(description = "에러 응답")
data class ErrorResponse(
    @field:Schema(
        description = "에러 코드",
        example = "INVALID_CREDENTIALS"
    )
    val code: String,

    @field:Schema(
        description = "에러 메시지",
        example = "이메일 또는 비밀번호가 일치하지 않습니다."
    )
    val message: String,

    @field:Schema(
        description = "발생 시간",
        example = "2025-11-11T10:30:00"
    )
    val timestamp: LocalDateTime
)

@Schema(description = "유효성 검증 에러 응답")
data class ValidationErrorResponse(
    @field:Schema(
        description = "에러 코드",
        example = "INVALID_INPUT_VALUE"
    )
    val code: String,

    @field:Schema(
        description = "에러 메시지",
        example = "입력값 검증에 실패했습니다."
    )
    val message: String,

    @field:Schema(
        description = "필드별 에러 메시지",
        example = """{"email": "올바른 이메일 형식이 아닙니다.", "password": "비밀번호는 최소 8자 이상이어야 합니다."}"""
    )
    val errors: Map<String, String>,

    @field:Schema(
        description = "발생 시간",
        example = "2025-11-11T10:30:00"
    )
    val timestamp: LocalDateTime
)