package com.penlibray.api.domain.post

import com.penlibray.api.domain.auth.AccountId
import com.penlibray.api.infrastructure.jpa.PostJpaEntity
import com.penlibray.api.infrastructure.jpa.PostRepository
import org.springframework.stereotype.Service

@Service
class PostSaveService(
    private val postRepository: PostRepository
) {

    /**
     * 게시물을 생성합니다.
     */
    fun createPost(accountId: String, request: PostCreateRequest): PostCreateResponse {
        // 1. 도메인 모델 생성 및 검증
        val postCreate = PostCreate(
            accountId = AccountId.from(accountId),
            title = request.title,
            description = request.description,
            contentUrl = request.contentUrl
        ).validate()

        // 2. JPA Entity로 변환 및 저장
        val postEntity = PostJpaEntity.from(postCreate)
        val savedPost = postRepository.save(postEntity)

        // 3. 응답 반환
        return PostCreateResponse.from(savedPost)
    }
}

data class PostCreateRequest(
    val title: String,
    val description: String,
    val contentUrl: String
)

data class PostCreateResponse(
    val id: String,
    val accountId: String,
    val title: String,
    val description: String,
    val contentUrl: String,
    val tags: List<String>,
    val createdAt: String
) {
    companion object {
        fun from(entity: PostJpaEntity): PostCreateResponse {
            return PostCreateResponse(
                id = entity.id,
                accountId = entity.accountId,
                title = entity.title,
                description = entity.description,
                contentUrl = entity.contentUrl,
                tags = entity.tags,
                createdAt = entity.createdAt.toString()
            )
        }
    }
}