package com.example.socialspace

import androidx.lifecycle.ViewModel

class SocialViewModel : ViewModel() {
    private val repository: SocialRepository = InMemorySocialRepository()
    enum class Screen { FEED, CREATE, PROFILE, EDIT }
    var screen = Screen.FEED
    var draft = ""
    var editName = ""
    var editBio = ""
    fun feed() = repository.feed()
    fun profile() = repository.profile()
    fun publish() { repository.createPost(draft); draft = ""; screen = Screen.FEED }
    fun toggleLike(postId: String) = repository.toggleLike(postId)
    fun startEdit() { val user = profile(); editName = user.displayName; editBio = user.bio; screen = Screen.EDIT }
    fun saveProfile() { repository.updateProfile(editName, editBio); screen = Screen.PROFILE }
}
