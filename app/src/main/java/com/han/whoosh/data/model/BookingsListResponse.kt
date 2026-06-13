package com.han.whoosh.data.model

import com.google.gson.annotations.SerializedName

data class BookingsListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<BookingListItem>
)

data class BookingListItem(
    @SerializedName("id") val id: Int,
    @SerializedName("booking_code") val bookingCode: String,
    @SerializedName("total_price") val totalPrice: Double,
    @SerializedName("status") val status: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("schedule") val schedule: BookingScheduleItem,
    @SerializedName("passengers") val passengers: List<BookingPassengerItem>
)

data class BookingScheduleItem(
    @SerializedName("id") val id: Int,
    @SerializedName("departure_time") val departureTime: String,
    @SerializedName("arrival_time") val arrivalTime: String,
    @SerializedName("price") val price: Double,
    @SerializedName("departure_station") val departureStation: BookingStationItem?,
    @SerializedName("arrival_station") val arrivalStation: BookingStationItem?,
    @SerializedName("train") val train: BookingTrainItem?
)

data class BookingStationItem(
    @SerializedName("station_name") val stationName: String,
    @SerializedName("code") val code: String
)

data class BookingTrainItem(
    @SerializedName("train_name") val trainName: String,
    @SerializedName("train_code") val trainCode: String
)

data class BookingPassengerItem(
    @SerializedName("id") val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("id_number") val idNumber: String,
    @SerializedName("seat") val seat: BookingSeatItem?
)

data class BookingSeatItem(
    @SerializedName("seat_number") val seatNumber: String
)
