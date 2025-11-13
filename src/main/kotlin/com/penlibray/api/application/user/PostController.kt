package com.penlibray.api.application.user

import com.penlibray.api.domain.post.PostCreateRequest
import com.penlibray.api.domain.post.PostCreateResponse
import com.penlibray.api.domain.post.PostReadService
import com.penlibray.api.domain.post.PostSaveService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@Tag(name = "Post", description = "게시물 API")
@RestController
@RequestMapping("/api/posts")
class PostSaveController(
    private val postSaveService: PostSaveService,
    private val postReadService: PostReadService
) {

    @Operation(
        summary = "게시물 생성",
        description = "새로운 게시물을 생성합니다. description에서 #태그를 자동으로 추출합니다.",
        security = [SecurityRequirement(name = "Bearer Authentication")]
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createPost(
        @Valid @RequestBody request: PostCreateRequestDto,
        authentication: Authentication
    ): PostCreateResponse {
        val accountId = authentication.name
        return postSaveService.createPost(
            accountId = accountId,
            request = PostCreateRequest(
                title = request.title,
                description = request.description,
                contentUrl = request.contentUrl
            )
        )
    }

    @Operation(
        summary = "내 게시물 목록 조회",
        description = "현재 인증된 사용자의 게시물을 조회합니다. tags 파라미터로 필터링 가능 (예: ?tags=서울,여행)",
        security = [SecurityRequirement(name = "Bearer Authentication")]
    )
    @GetMapping("/my/{tag}")
    fun getMyPosts(
        @PathVariable tag: String,
        authentication: Authentication
    ): List<PostCreateResponse> {
        val accountId = authentication.name
        return postReadService.getPostsByUser(accountId, tag)
    }


    @Operation(
        summary = "태그로 게시물 검색",
        description = "특정 태그를 포함한 게시물을 검색합니다."
    )
    @Deprecated(message = "UI상 사용하는 곳 없음...")
    @GetMapping("/tags/{tag}")
    fun getPostsByTag(@PathVariable tag: String): List<PostCreateResponse> {
        return postReadService.getPostsByTag(tag)
    }

    @Deprecated(message = "UI상 사용하는 곳 없음...")
    @Operation(
        summary = "게시물 조회",
        description = "게시물 ID로 게시물을 조회합니다."
    )
    @GetMapping("/{postId}")
    fun getPost(@PathVariable postId: String): PostCreateResponse {
        return postReadService.getPost(postId)
    }
}

@Schema(description = "게시물 생성 요청")
data class PostCreateRequestDto(
    @field:NotBlank(message = "제목은 필수입니다.")
    @field:Schema(description = "게시물 제목", example = "서울 여행 후기")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다.")
    @field:Schema(description = "게시물 내용 (#태그 포함 가능)", example = "오늘 서울 여행 다녀왔어요! #서울 #여행 #맛집")
    val description: String,

    @field:NotBlank(message = "컨텐츠 URL은 필수입니다.")
    @field:Schema(description = "이미지 또는 쇼츠 URL", example = "https://example.com/image.jpg")
    val contentUrl: String
)