package com.penlibray.api.infrastructure.jpa

import com.penlibray.api.domain.auth.AccountId
import com.penlibray.api.domain.auth.User
import com.penlibray.api.domain.auth.UserId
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
    val name: String,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): User {
        return User(
            id = UserId(id.toLong()),
            accountId = AccountId.from(accountId),
            name = name
        )
    }

    companion object {
        fun from(user: User): UserJpaEntity {
            return UserJpaEntity(
                id = user.id?.value?.toString() ?: UUID.randomUUID().toString(),
                accountId = user.accountId.value,
                name = user.name
            )
        }
    }
}