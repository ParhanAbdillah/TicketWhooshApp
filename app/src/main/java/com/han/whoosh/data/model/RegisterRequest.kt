package com.han.whoosh.data.model

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("full_name")
    val full_name: String,
    val email: String,
    val phone: String,
    val password: String,
    @SerializedName("password_confirmation")
    val password_confirmation: String
)
