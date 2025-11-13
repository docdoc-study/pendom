package com.penlibray.api.domain.post

import com.penlibray.api.infrastructure.jpa.PostRepository
import org.springframework.stereotype.Service

@Service
class PostReadService(
    private val postRepository: PostRepository
) {

    /**
     * 게시물을 조회합니다.
     */
    fun getPost(postId: String): PostCreateResponse {
        val postEntity = postRepository.findById(postId)
            .orElseThrow { IllegalArgumentException("게시물을 찾을 수 없습니다.") }

        return PostCreateResponse.from(postEntity)
    }

    /**
     * 사용자의 게시물을 조회합니다.
     * tags가 null이면 모든 게시물, 태그 리스트가 있으면 해당 태그를 포함한 게시물만 조회
     */
    fun getPostsByUser(accountId: String, tag: String? = null): List<PostCreateResponse> {
        val posts = if (tag.isNullOrEmpty()) {
            postRepository.findByAccountId(accountId)
        } else {
            postRepository.findByAccountIdAndTags(accountId, tag)
        }
        return posts.map { PostCreateResponse.from(it) }
    }

    /**
     * 태그로 게시물을 검색합니다.
     */
    fun getPostsByTag(tag: String): List<PostCreateResponse> {
        val posts = postRepository.findByTagsContaining(tag)
        return posts.map { PostCreateResponse.from(it) }
    }
}