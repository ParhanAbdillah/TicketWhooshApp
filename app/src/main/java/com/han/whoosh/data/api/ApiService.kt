package com.han.whoosh.data.api

import com.han.whoosh.data.model.AuthResponse
import com.han.whoosh.data.model.BookingRequest
import com.han.whoosh.data.model.BookingResponse
import com.han.whoosh.data.model.LoginRequest
import com.han.whoosh.data.model.RegisterRequest
import com.han.whoosh.data.model.User
import com.han.whoosh.data.model.SeatsResponse
import com.han.whoosh.data.model.BookingsListResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("api/register")
    fun register(@Body request: RegisterRequest): Call<AuthResponse>

    @POST("api/login")
    fun login(@Body request: LoginRequest): Call<AuthResponse>

    // Ambil profil user aktif menggunakan Bearer Token
    @GET("api/user")
    fun getUser(@Header("Authorization") token: String): Call<User>

    // Ambil status kursi untuk jadwal tertentu
    @GET("api/seats/{schedule_id}")
    fun getSeatsStatus(
        @Header("Authorization") token: String,
        @Path("schedule_id") scheduleId: Int
    ): Call<SeatsResponse>

    // Kirim data pemesanan tiket ke server Laravel
    @POST("api/tickets/book")
    fun createBooking(
        @Header("Authorization") token: String,
        @Body request: BookingRequest
    ): Call<BookingResponse>

    // Ambil daftar tiket/booking milik user
    @GET("api/bookings")
    fun getMyBookings(
        @Header("Authorization") token: String
    ): Call<BookingsListResponse>

}
