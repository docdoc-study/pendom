package com.penlibray.api.infrastructure.jpa

import com.penlibray.api.domain.post.PostCreate
import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "posts")
class PostJpaEntity(
    @Id
    val id: String = UUID.randomUUID().toString(),

    @Column(nullable = false)
    val accountId: String,

    @Column(nullable = false, length = 200)
    var title: String,

    @Column(nullable = false, length = 5000)
    var description: String,

    @Column(nullable = false)
    var contentUrl: String,

    @ElementCollection
    @CollectionTable(name = "post_tags", joinColumns = [JoinColumn(name = "post_id")])
    @Column(name = "tag")
    var tags: MutableList<String> = mutableListOf(),

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun from(postCreate: PostCreate): PostJpaEntity {
            val tags = postCreate.extractTags()
            return PostJpaEntity(
                accountId = postCreate.accountId.value,
                title = postCreate.title,
                description = postCreate.description,
                contentUrl = postCreate.contentUrl,
                tags = tags.toMutableList()
            )
        }
    }
}