package com.example.socialspace

fun main() {
    val repo = InMemorySocialRepository()
    check(repo.feed().size == 2)
    val old = repo.feed().first()
    repo.toggleLike(old.post.id)
    check(repo.feed().first().likedByMe && repo.feed().first().likeCount == old.likeCount + 1)
    repo.toggleLike(old.post.id)
    check(!repo.feed().first().likedByMe && repo.feed().first().likeCount == old.likeCount)
    val post = repo.createPost("  Тестовий допис  ")
    check(post.content == "Тестовий допис" && repo.feed().first().post.id == post.id)
    check(runCatching { repo.createPost("  ") }.isFailure)
    check(runCatching { repo.createPost("x".repeat(501)) }.isFailure)
    check(repo.updateProfile("  Ірина  ", "Опис").displayName == "Ірина")
    check(repo.feed().first().author.displayName == "Ірина")
    check(runCatching { repo.updateProfile("", "") }.isFailure)
    check(runCatching { repo.updateProfile("x", "x".repeat(161)) }.isFailure)
    check(runCatching { repo.toggleLike("unknown") }.isFailure)
    println("PASS: 11 model/repository checks")
}
