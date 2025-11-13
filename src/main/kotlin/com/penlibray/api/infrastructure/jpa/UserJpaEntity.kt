package com.penlibray.api.infrastructure.jpa

import com.penlibray.api.domain.auth.AccountId
import com.penlibray.api.domain.auth.User
import com.penlibray.api.domain.auth.UserId
import com.penlibray.api.domain.user.UserProfile
import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @Column(nullable = false, unique = true)
    val accountId: String,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var description: String = "",

    @Column(nullable = true)
    var profileImageUrl: String? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): User {
        return User(
            id = UserId(id),
            accountId = AccountId.from(accountId),
            name = name,
            description = description,
            profileImageUrl = profileImageUrl
        )
    }

    fun toUserProfile(): UserProfile {
        return UserProfile(
            id = UserId(id),
            accountId = AccountId.from(accountId),
            name = name,
            description = description,
            profileImageUrl = profileImageUrl
        )
    }

    /**
     * 도메인 모델을 Entity에 적용
     * 비즈니스 로직은 도메인 모델에서 처리하고, 여기서는 단순히 값을 설정만 함
     */
    fun applyUserProfile(userProfile: UserProfile) {
        this.name = userProfile.name
        this.description = userProfile.description
        this.profileImageUrl = userProfile.profileImageUrl
        this.updatedAt = LocalDateTime.now()
    }

    companion object {
        fun from(user: User): UserJpaEntity {
            return UserJpaEntity(
                id = user.id?.value?.toString() ?: UUID.randomUUID().toString(),
                accountId = user.accountId.value,
                name = user.name,
                description = user.description,
                profileImageUrl = user.profileImageUrl
            )
        }

        fun fromUserProfile(userProfile: UserProfile): UserJpaEntity {
            return UserJpaEntity(
                id = userProfile.id.value,
                accountId = userProfile.accountId.value,
                name = userProfile.name,
                description = userProfile.description,
                profileImageUrl = userProfile.profileImageUrl
            )
        }
    }
}