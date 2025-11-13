package com.penlibray.api.domain.user

import com.penlibray.api.domain.exception.InvalidCredentialsException
import org.springframework.stereotype.Service

@Service
class UserProfileService(
    private val userProfileRepository: UserProfileRepository
) {

    fun updateProfile(accountId: String, request: UpdateProfileRequest): UserProfileResponse {
        // 1. 도메인 모델 조회
        val currentProfile = userProfileRepository.findByAccountId(accountId)
            ?: throw InvalidCredentialsException()

        // 2. 도메인 모델의 비즈니스 로직 실행 (검증, 업데이트)
        val updatedProfile = currentProfile.update(
            name = request.name,
            description = request.description,
            profileImageUrl = request.profileImageUrl
        )

        // 3. 도메인 모델 저장
        val savedProfile = userProfileRepository.save(updatedProfile)

        // 4. 응답 반환
        return UserProfileResponse.from(savedProfile)
    }

    fun getProfile(accountId: String): UserProfileResponse {
        val userProfile = userProfileRepository.findByAccountId(accountId)
            ?: throw InvalidCredentialsException()

        return UserProfileResponse.from(userProfile)
    }
}

data class UpdateProfileRequest(
    val name: String? = null,
    val description: String? = null,
    val profileImageUrl: String? = null
)

data class UserProfileResponse(
    val accountId: String,
    val name: String,
    val description: String,
    val profileImageUrl: String?
) {
    companion object {
        fun from(userProfile: UserProfile): UserProfileResponse {
            return UserProfileResponse(
                accountId = userProfile.accountId.value,
                name = userProfile.name,
                description = userProfile.description,
                profileImageUrl = userProfile.profileImageUrl
            )
        }
    }
}