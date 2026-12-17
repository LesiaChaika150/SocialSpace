package com.example.socialspace

interface SocialRepository {
    fun feed(): List<FeedItem>
    fun profile(): User
    fun createPost(content: String): Post
    fun toggleLike(postId: String)
    fun updateProfile(name: String, bio: String): User
}

// Temporary data source for chapters 1–4. No disk or network access.
class InMemorySocialRepository : SocialRepository {
    private val currentUserId = "u1"
    private val users = linkedMapOf(
        "u1" to User("u1", "Марія", "Люблю технології та подорожі."),
        "u2" to User("u2", "Олена", ""),
        "u3" to User("u3", "Андрій", "")
    )
    private val posts = mutableListOf(
        Post("p1", "u2", "Сьогодні почала вивчати Kotlin. Цікаво створювати власні застосунки!", 1734436800000L),
        Post("p2", "u3", "Мій перший допис у SocialSpace. Вітаю всіх!", 1734433200000L)
    )
    private val likes = mutableSetOf(Like("u3", "p1"), Like("u2", "p2"))
    override fun feed(): List<FeedItem> = posts.sortedByDescending { it.createdAt }.map { post ->
        FeedItem(post, users.getValue(post.authorId), likes.count { it.postId == post.id }, Like(currentUserId, post.id) in likes)
    }
    override fun profile(): User = users.getValue(currentUserId)
    override fun createPost(content: String): Post {
        val post = Post(ModelRules.newId(), currentUserId, ModelRules.validatePost(content), System.currentTimeMillis())
        posts.add(post)
        return post
    }
    override fun toggleLike(postId: String) {
        require(posts.any { it.id == postId }) { "Публікацію не знайдено" }
        val like = Like(currentUserId, postId)
        if (!likes.add(like)) likes.remove(like)
    }
    override fun updateProfile(name: String, bio: String): User {
        val (n, b) = ModelRules.validateProfile(name, bio)
        return profile().copy(displayName = n, bio = b).also { users[currentUserId] = it }
    }
}
