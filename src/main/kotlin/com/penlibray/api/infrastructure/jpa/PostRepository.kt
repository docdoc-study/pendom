package com.penlibray.api.infrastructure.jpa

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface PostRepository : JpaRepository<PostJpaEntity, String> {
    fun findByAccountId(accountId: String): List<PostJpaEntity>
    fun findByTagsContaining(tag: String): List<PostJpaEntity>

    @Query("""
        SELECT DISTINCT p FROM PostJpaEntity p
        JOIN p.tags t
        WHERE p.accountId = :accountId
        AND (:tags IS NULL OR t IN :tags)
    """)
    fun findByAccountIdAndTags(
        @Param("accountId") accountId: String,
        @Param("tag") tags: String
    ): List<PostJpaEntity>
}