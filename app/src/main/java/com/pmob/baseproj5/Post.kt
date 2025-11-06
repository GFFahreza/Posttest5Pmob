package com.pmob.baseproj5

import android.net.Uri

data class Post(
    val id: Int,
    val username: String,
    val userAvatar: Int = 0,
    var postImage: Int = 0,
    val caption: String,
    val timestamp: String,
    var isLiked: Boolean = false,
    var likeCount: Int = 0,
    // Support for real images from gallery/camera
    var imageUri: Uri? = null,
    var avatarUri: Uri? = null
)