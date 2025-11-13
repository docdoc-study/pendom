package com.penlibray.api.domain.user

/**
 * UserProfileRepository - 사용자 프로필 저장소 인터페이스
 *
 * 도메인 모델(UserProfile)을 직접 다루는 Repository 인터페이스입니다.
 * 실제 구현체는 infrastructure 계층에 위치하여 JPA Entity 변환을 처리합니다.
 */
interface UserProfileRepository {
    /**
     * accountId로 사용자 프로필을 조회합니다.
     *
     * @param accountId 계정 식별자
     * @return 사용자 프로필, 없으면 null
     */
    fun findByAccountId(accountId: String): UserProfile?

    /**
     * 사용자 프로필을 저장합니다.
     *
     * @param userProfile 저장할 사용자 프로필
     * @return 저장된 사용자 프로필
     */
    fun save(userProfile: UserProfile): UserProfile
}