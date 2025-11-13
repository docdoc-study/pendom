package com.penlibray.api.application.user

import com.penlibray.api.domain.user.UpdateProfileRequest
import com.penlibray.api.domain.user.UserProfileResponse
import com.penlibray.api.domain.user.UserProfileService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@Tag(name = "User Profile", description = "유저 프로필 API")
@RestController
@RequestMapping("/api/users")
class UserProfileController(
    private val userProfileService: UserProfileService
) {

    @Operation(
        summary = "유저 프로필 수정",
        description = "현재 인증된 사용자의 프로필을 수정합니다.",
        security = [SecurityRequirement(name = "Bearer Authentication")]
    )
    @PatchMapping("/profile")
    fun updateProfile(
        @Valid @RequestBody request: UpdateProfileRequestDto,
        authentication: Authentication
    ): UserProfileResponse {
        val accountId = authentication.name
        return userProfileService.updateProfile(
            accountId = accountId,
            request = UpdateProfileRequest(
                name = request.name,
                description = request.description,
                profileImageUrl = request.profileImageUrl
            )
        )
    }

    @Operation(
        summary = "유저 프로필 조회",
        description = "현재 인증된 사용자의 프로필을 조회합니다.",
        security = [SecurityRequirement(name = "Bearer Authentication")]
    )
    @GetMapping("/profile")
    fun getProfile(authentication: Authentication): UserProfileResponse {
        val accountId = authentication.name
        return userProfileService.getProfile(accountId)
    }
}

@Schema(description = "프로필 수정 요청")
data class UpdateProfileRequestDto(
    @field:Schema(description = "이름 (선택)", example = "홍길동")
    val name: String? = null,

    @field:Schema(description = "상태 메시지 (선택)", example = "안녕하세요!")
    val description: String? = null,

    @field:Schema(description = "프로필 이미지 URL (선택)", example = "https://example.com/profile.jpg")
    val profileImageUrl: String? = null
)