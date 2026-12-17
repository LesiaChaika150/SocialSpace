package com.example.socialspace

import java.util.UUID

data class User(val id: String, val displayName: String, val bio: String)
data class Post(val id: String, val authorId: String, val content: String, val createdAt: Long)
data class Like(val userId: String, val postId: String)
data class FeedItem(val post: Post, val author: User, val likeCount: Int, val likedByMe: Boolean)

object ModelRules {
    const val MAX_POST = 500
    const val MAX_NAME = 40
    const val MAX_BIO = 160
    fun validatePost(text: String): String = text.trim().also {
        require(it.isNotEmpty() && it.length <= MAX_POST) { "Введіть від 1 до 500 символів" }
    }
    fun validateProfile(name: String, bio: String): Pair<String, String> {
        val n = name.trim(); val b = bio.trim()
        require(n.isNotEmpty() && n.length <= MAX_NAME) { "Ім’я: від 1 до 40 символів" }
        require(b.length <= MAX_BIO) { "Опис: до 160 символів" }
        return n to b
    }
    fun newId(): String = UUID.randomUUID().toString()
}
