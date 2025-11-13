package com.penlibray.api.domain.user

import com.penlibray.api.domain.auth.AccountId
import com.penlibray.api.domain.auth.UserId

/**
 * UserProfile - 사용자 프로필 도메인 모델
 *
 * 사용자의 프로필 정보를 관리합니다.
 * auth 컨텍스트와 분리하여 프로필 관련 비즈니스 로직에 집중합니다.
 */
data class UserProfile(
    val id: UserId,
    val accountId: AccountId,
    val name: String,
    val description: String,
    val profileImageUrl: String?
) {
    companion object {
        fun create(
            id: UserId,
            accountId: AccountId,
            name: String,
            description: String = "",
            profileImageUrl: String? = null
        ): UserProfile {
            return UserProfile(
                id = id,
                accountId = accountId,
                name = name,
                description = description,
                profileImageUrl = profileImageUrl
            )
        }
    }

    /**
     * 프로필 업데이트 비즈니스 로직
     *
     * null이 아닌 값만 업데이트합니다.
     * 여기에 나중에 검증 로직(욕설 필터링, 이름 길이 제한 등)을 추가할 수 있습니다.
     */
    fun update(
        name: String? = null,
        description: String? = null,
        profileImageUrl: String? = null
    ): UserProfile {
        // TODO: 비즈니스 규칙 검증
        // - 이름 길이 제한 (예: 2-20자)
        // - 욕설 필터링
        // - 프로필 이미지 URL 유효성 검증

        return this.copy(
            name = name ?: this.name,
            description = description ?: this.description,
            profileImageUrl = profileImageUrl ?: this.profileImageUrl
        )
    }

    /**
     * 프로필 공개 여부 확인 등의 비즈니스 로직을 여기에 추가 가능
     */
    fun isValid(): Boolean {
        return name.isNotBlank()
    }
}