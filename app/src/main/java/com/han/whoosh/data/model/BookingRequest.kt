package com.han.whoosh.data.model

import com.google.gson.annotations.SerializedName

/**
 * Representasi satu penumpang di dalam request booking.
 * Perhatikan: seat_number di sini adalah NOMOR KURSI (String, misal: "A1"),
 * bukan seat_id dari database. Backend menggunakan nomor kursi untuk mencari seat_id.
 */
data class PassengerRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("id_number") val idNumber: String,
    @SerializedName("seat_number") val seatNumber: String
)

/**
 * Body request untuk endpoint POST /api/tickets/book
 * - scheduleId: ID jadwal kereta (dari data dummy: 1, 2, 3, dll)
 * - totalPrice: Total harga yang harus dibayar (harga x penumpang)
 * - passengers: List data tiap penumpang (nama, KTP, nomor kursi)
 */
data class BookingRequest(
    @SerializedName("schedule_id") val scheduleId: Int,
    @SerializedName("total_price") val totalPrice: Int,
    @SerializedName("passengers") val passengers: List<PassengerRequest>
)
