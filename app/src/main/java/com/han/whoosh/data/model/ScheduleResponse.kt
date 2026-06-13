package com.han.whoosh.data.model

import com.google.gson.annotations.SerializedName

data class ScheduleResponse(
    @SerializedName("id") val id: Int = 1,
    @SerializedName("train_name") val trainName: String,
    @SerializedName("departure_time") val departureTime: String,
    @SerializedName("arrival_time") val arrivalTime: String,
    @SerializedName("duration") val duration: String,
    @SerializedName("price") val price: Int
)
