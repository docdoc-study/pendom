package com.penlibray.api.infrastructure.jpa

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<UserJpaEntity, String> {
    fun findByAccountId(accountId: String): UserJpaEntity?
    fun existsByAccountId(accountId: String): Boolean
}