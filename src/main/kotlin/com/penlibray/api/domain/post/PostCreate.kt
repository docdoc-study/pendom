package com.penlibray.api.domain.post

import com.penlibray.api.domain.auth.AccountId

/**
 * PostCreate - 게시물 생성 도메인 모델
 *
 * 게시물 생성 시 필요한 정보와 비즈니스 로직을 담당합니다.
 * description에서 #태그를 추출하여 관리합니다.
 */
data class PostCreate(
    val accountId: AccountId,
    val title: String,
    val description: String,
    val contentUrl: String // 이미지/쇼츠 URL
) {
    init {
        require(title.isNotBlank()) { "제목은 필수입니다." }
        require(description.isNotBlank()) { "내용은 필수입니다." }
        require(contentUrl.isNotBlank()) { "컨텐츠 URL은 필수입니다." }
    }

    /**
     * description에서 #태그를 추출합니다.
     * 예: "좋은 날씨 #서울 #여행 #맛집" -> ["서울", "여행", "맛집"]
     */
    fun extractTags(): List<String> {
        val hashTagPattern = "#([\\p{L}\\p{N}_]+)".toRegex()
        return hashTagPattern.findAll(description)
            .map { it.groupValues[1] }
            .toList()
            .distinct()
    }

    /**
     * 게시물 생성 검증
     */
    fun validate(): PostCreate {
        require(title.length <= 200) { "제목은 200자 이하여야 합니다." }
        require(description.length <= 5000) { "내용은 5000자 이하여야 합니다." }
        require(contentUrl.startsWith("http://") || contentUrl.startsWith("https://")) {
            "유효한 URL 형식이어야 합니다."
        }
        return this
    }
}