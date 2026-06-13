package com.han.whoosh.data.model

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    val status: String,
    val message: String,
    val token: String?,
    val user: User?
)

data class User(
    val id: Int,
    @SerializedName("full_name")
    val full_name: String,
    val email: String,
    val phone: String?,
    val role: String?
)
