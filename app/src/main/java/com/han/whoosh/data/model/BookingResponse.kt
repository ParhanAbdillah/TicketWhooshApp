package com.han.whoosh.data.model

import com.google.gson.annotations.SerializedName

/**
 * Response dari endpoint POST /api/tickets/book
 * - success: Boolean status apakah booking berhasil
 * - message: Pesan dari server (sukses atau pesan error)
 * - data: Detail booking yang baru dibuat (opsional, bisa null jika gagal)
 */
data class BookingResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: BookingData?
)

data class BookingData(
    @SerializedName("booking_code") val bookingCode: String,
    @SerializedName("total_price") val totalPrice: Double,
    @SerializedName("status") val status: String,
    @SerializedName("payment_url") val paymentUrl: String?
)
