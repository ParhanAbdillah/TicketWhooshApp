package com.han.whoosh.data.model

import com.google.gson.annotations.SerializedName

data class SeatsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<SeatItem>
)

data class SeatItem(
    @SerializedName("seat_id") val seatId: Int,
    @SerializedName("seat_number") val seatNumber: String,
    @SerializedName("class") val seatClass: String,
    @SerializedName("is_available") val isAvailable: Boolean
)
