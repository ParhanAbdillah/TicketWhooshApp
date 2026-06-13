package com.han.whoosh

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.User
import com.han.whoosh.ui.TrainSearchActivity
import com.google.gson.Gson
import com.han.whoosh.ui.auth.LoginActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var txtUserName: TextView
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var btnMenuTrain: View

    // Home ticket views
    private lateinit var cardLatestTicket: View
    private lateinit var txtHomeDepDate: TextView
    private lateinit var txtHomeDepTime: TextView
    private lateinit var txtHomeDepStation: TextView
    private lateinit var txtHomeArrDate: TextView
    private lateinit var txtHomeArrTime: TextView
    private lateinit var txtHomeArrStation: TextView
    private lateinit var txtHomeTrainName: TextView
    private lateinit var txtHomePassengers: TextView
    private lateinit var txtHomeEmptyTickets: TextView
    private lateinit var txtHomeSeeAll: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi views
        txtUserName = findViewById(R.id.txt_user_name)
        bottomNav   = findViewById(R.id.bottom_nav)
        btnMenuTrain = findViewById(R.id.btn_menu_train)

        // Home ticket views init
        cardLatestTicket = findViewById(R.id.card_latest_ticket)
        txtHomeDepDate = findViewById(R.id.txt_home_dep_date)
        txtHomeDepTime = findViewById(R.id.txt_home_dep_time)
        txtHomeDepStation = findViewById(R.id.txt_home_dep_station)
        txtHomeArrDate = findViewById(R.id.txt_home_arr_date)
        txtHomeArrTime = findViewById(R.id.txt_home_arr_time)
        txtHomeArrStation = findViewById(R.id.txt_home_arr_station)
        txtHomeTrainName = findViewById(R.id.txt_home_train_name)
        txtHomePassengers = findViewById(R.id.txt_home_passengers)
        txtHomeEmptyTickets = findViewById(R.id.txt_home_empty_tickets)
        txtHomeSeeAll = findViewById(R.id.txt_home_see_all)

        setupMenuClick()
        setupBottomNavigation()
        loadUserProfile()
    }

    override fun onResume() {
        super.onResume()
        // Muat ulang daftar tiket terbaru ketika kembali ke dashboard
        loadBookedTickets()
    }

    private fun loadBookedTickets() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null)

        if (token == null) return

        ApiClient.instance.getMyBookings("Bearer $token").enqueue(object : Callback<com.han.whoosh.data.model.BookingsListResponse> {
            override fun onResponse(
                call: Call<com.han.whoosh.data.model.BookingsListResponse>,
                response: Response<com.han.whoosh.data.model.BookingsListResponse>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val bookings = response.body()!!.data
                    if (bookings.isNotEmpty()) {
                        val latestBooking = bookings.first() // Ambil yang paling baru
                        bindLatestTicket(latestBooking)
                    } else {
                        showEmptyTicketState()
                    }
                } else {
                    showEmptyTicketState()
                }
            }

            override fun onFailure(call: Call<com.han.whoosh.data.model.BookingsListResponse>, t: Throwable) {
                showEmptyTicketState()
            }
        })
    }

    private fun bindLatestTicket(item: com.han.whoosh.data.model.BookingListItem) {
        cardLatestTicket.visibility = View.VISIBLE
        txtHomeEmptyTickets.visibility = View.GONE

        val depDate = item.schedule.departureTime.split(" ").firstOrNull() ?: ""
        val depTime = item.schedule.departureTime.split(" ").lastOrNull()?.substring(0, 5) ?: "08:00"
        val depStation = item.schedule.departureStation?.let { "${it.stationName} (${it.code})" } ?: "Halim (HLM)"
        
        val arrDate = item.schedule.arrivalTime.split(" ").firstOrNull() ?: ""
        val arrTime = item.schedule.arrivalTime.split(" ").lastOrNull()?.substring(0, 5) ?: "08:30"
        val arrStation = item.schedule.arrivalStation?.let { "${it.stationName} (${it.code})" } ?: "Tegalluar (TGL)"

        txtHomeDepDate.text = depDate
        txtHomeDepTime.text = depTime
        txtHomeDepStation.text = depStation

        txtHomeArrDate.text = arrDate
        txtHomeArrTime.text = arrTime
        txtHomeArrStation.text = arrStation

        txtHomeTrainName.text = item.schedule.train?.trainName ?: "Whoosh Speed Rail"
        txtHomePassengers.text = "${item.passengers.size} orang"

        // Klik tiket di home langsung buka detail tiket
        cardLatestTicket.setOnClickListener {
            val intent = Intent(this, com.han.whoosh.ui.TicketDetailActivity::class.java).apply {
                putExtra("EXTRA_BOOKING_JSON", Gson().toJson(item))
            }
            startActivity(intent)
        }

        // Klik see all buka list tiket
        txtHomeSeeAll.setOnClickListener {
            startActivity(Intent(this, com.han.whoosh.ui.TicketListActivity::class.java))
        }
    }

    private fun showEmptyTicketState() {
        cardLatestTicket.visibility = View.GONE
        txtHomeEmptyTickets.visibility = View.VISIBLE
        
        txtHomeSeeAll.setOnClickListener {
            startActivity(Intent(this, com.han.whoosh.ui.TicketListActivity::class.java))
        }
    }

    private fun setupMenuClick() {
        btnMenuTrain.setOnClickListener {
            // Animasi click
            it.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                startActivity(Intent(this, TrainSearchActivity::class.java))
            }.start()
        }
    }

    // ─── Setup Bottom Navigation ──────────────────────────────────────────────
    private fun setupBottomNavigation() {
        // Set item Home sebagai aktif saat pertama kali
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            // Animasi scale pada icon yang dipilih
            val iconView = bottomNav.findViewById<View>(item.itemId)
            iconView?.animate()
                ?.scaleX(1.2f)?.scaleY(1.2f)
                ?.setDuration(100)
                ?.withEndAction {
                    iconView.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }?.start()

            when (item.itemId) {
                R.id.nav_home -> {
                    // Scroll ke atas
                    findViewById<View>(R.id.scroll_content)?.scrollTo(0, 0)
                    true
                }
                R.id.nav_ticket -> {
                    startActivity(Intent(this, com.han.whoosh.ui.TicketListActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, com.han.whoosh.ui.ProfileActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                    overridePendingTransition(0, 0)
                    true
                }
                else -> false
            }
        }
    }

    // ─── Load Profil User dari API ────────────────────────────────────────────
    private fun loadUserProfile() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null)

        if (token == null) {
            navigateToLogin()
            return
        }

        ApiClient.instance.getUser("Bearer $token").enqueue(object : Callback<User> {
            override fun onResponse(call: Call<User>, response: Response<User>) {
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    txtUserName.text = user.full_name

                    // Animasi fade-in nama user
                    txtUserName.alpha = 0f
                    txtUserName.animate().alpha(1f).setDuration(600).start()

                } else if (response.code() == 401) {
                    navigateToLogin()
                }
            }

            override fun onFailure(call: Call<User>, t: Throwable) {
                // Koneksi gagal, tetap tampilkan dashboard
                txtUserName.text = "Pengguna"
            }
        })
    }

    // ─── Paksa keluar ke halaman Login ────────────────────────────────────────
    private fun navigateToLogin() {
        getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
            .edit().clear().apply()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Jika di menu home, keluar app; jika di menu lain, kembali ke home
        if (bottomNav.selectedItemId != R.id.nav_home) {
            bottomNav.selectedItemId = R.id.nav_home
        } else {
            super.onBackPressed()
            finishAffinity()
        }
    }
}