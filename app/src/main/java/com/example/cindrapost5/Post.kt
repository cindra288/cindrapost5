package com.example.cindrapost5

import android.net.Uri
data class Post(
    val profileImageUri: Uri,
    val username: String,
    var postImageUri: Uri,
    var caption: String
)
