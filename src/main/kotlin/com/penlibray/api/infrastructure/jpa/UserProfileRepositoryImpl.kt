package com.penlibray.api.infrastructure.jpa

import com.penlibray.api.domain.user.UserProfile
import com.penlibray.api.domain.user.UserProfileRepository
import org.springframework.stereotype.Repository

/**
 * UserProfileRepositoryImpl - 사용자 프로필 저장소 구현체
 *
 * 도메인 모델(UserProfile)과 인프라 모델(UserJpaEntity) 간의 변환을 담당합니다.
 * 서비스 계층은 이 구현체를 통해 도메인 모델로만 작업할 수 있습니다.
 */
@Repository
class UserProfileRepositoryImpl(
    private val userRepository: UserRepository
) : UserProfileRepository {

    override fun findByAccountId(accountId: String): UserProfile? {
        val userEntity = userRepository.findByAccountId(accountId)
            ?: return null

        return userEntity.toUserProfile()
    }

    override fun save(userProfile: UserProfile): UserProfile {
        // 기존 Entity를 찾아서 업데이트
        val existingEntity = userRepository.findByAccountId(userProfile.accountId.value)
            ?: throw IllegalStateException("User not found: ${userProfile.accountId.value}")

        // 도메인 모델을 Entity에 적용
        existingEntity.applyUserProfile(userProfile)

        // Entity 저장
        val savedEntity = userRepository.save(existingEntity)

        // 저장된 Entity를 다시 도메인 모델로 변환
        return savedEntity.toUserProfile()
    }
}