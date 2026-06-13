package com.han.whoosh.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.han.whoosh.R
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.BookingListItem
import com.han.whoosh.data.model.BookingsListResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TicketListActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var rvTickets: RecyclerView
    private lateinit var progressLoading: ProgressBar
    private lateinit var txtEmptyState: TextView

    private val ticketsList = mutableListOf<BookingListItem>()
    private lateinit var adapter: TicketAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ticket_list)

        btnBack = findViewById(R.id.btn_back)
        rvTickets = findViewById(R.id.rv_tickets)
        progressLoading = findViewById(R.id.progress_loading)
        txtEmptyState = findViewById(R.id.txt_empty_state)
        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_nav)

        // Set item Ticket sebagai aktif saat pertama kali
        bottomNav.selectedItemId = R.id.nav_ticket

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
                    startActivity(Intent(this, com.han.whoosh.MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_ticket -> {
                    // Already here
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }

        btnBack.setOnClickListener {
            onBackPressed()
        }

        setupRecyclerView()
        loadTicketsFromApi()
    }

    private fun setupRecyclerView() {
        rvTickets.layoutManager = LinearLayoutManager(this)
        adapter = TicketAdapter(ticketsList) { bookingItem ->
            val intent = Intent(this, TicketDetailActivity::class.java).apply {
                putExtra("EXTRA_BOOKING_JSON", Gson().toJson(bookingItem))
            }
            startActivity(intent)
        }
        rvTickets.adapter = adapter
    }

    private fun loadTicketsFromApi() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null)

        if (token == null) {
            Toast.makeText(this, "Sesi habis. Silakan login ulang.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        progressLoading.visibility = View.VISIBLE
        txtEmptyState.visibility = View.GONE

        ApiClient.instance.getMyBookings("Bearer $token").enqueue(object : Callback<BookingsListResponse> {
            override fun onResponse(call: Call<BookingsListResponse>, response: Response<BookingsListResponse>) {
                progressLoading.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val bookingsResponse = response.body()!!
                    if (bookingsResponse.success) {
                        ticketsList.clear()
                        ticketsList.addAll(bookingsResponse.data)
                        adapter.notifyDataSetChanged()

                        if (ticketsList.isEmpty()) {
                            txtEmptyState.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(this@TicketListActivity, "Gagal mengambil tiket", Toast.LENGTH_SHORT).show()
                        txtEmptyState.visibility = View.VISIBLE
                    }
                } else {
                    Toast.makeText(this@TicketListActivity, "Gagal mengambil data dari server", Toast.LENGTH_SHORT).show()
                    txtEmptyState.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<BookingsListResponse>, t: Throwable) {
                progressLoading.visibility = View.GONE
                Toast.makeText(this@TicketListActivity, "Error: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
                txtEmptyState.visibility = View.VISIBLE
            }
        })
    }
}

class TicketAdapter(
    private val items: List<BookingListItem>,
    private val onItemClick: (BookingListItem) -> Unit
) : RecyclerView.Adapter<TicketAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTrainName: TextView = view.findViewById(R.id.txt_train_name)
        val txtStatus: TextView = view.findViewById(R.id.txt_status)
        val txtDepTime: TextView = view.findViewById(R.id.txt_dep_time)
        val txtDepStation: TextView = view.findViewById(R.id.txt_dep_station)
        val txtArrTime: TextView = view.findViewById(R.id.txt_arr_time)
        val txtArrStation: TextView = view.findViewById(R.id.txt_arr_station)
        val txtDate: TextView = view.findViewById(R.id.txt_date)
        val txtBookingCode: TextView = view.findViewById(R.id.txt_booking_code)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ticket, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.txtTrainName.text = item.schedule.train?.trainName ?: "Whoosh Speed Rail"
        holder.txtDepTime.text = item.schedule.departureTime.split(" ").lastOrNull()?.substring(0, 5) ?: "08:00"
        holder.txtDepStation.text = item.schedule.departureStation?.stationName ?: "Jakarta"
        holder.txtArrTime.text = item.schedule.arrivalTime.split(" ").lastOrNull()?.substring(0, 5) ?: "08:45"
        holder.txtArrStation.text = item.schedule.arrivalStation?.stationName ?: "Bandung"
        
        // Format tanggal berangkat
        val rawDate = item.schedule.departureTime.split(" ").firstOrNull() ?: ""
        holder.txtDate.text = rawDate
        holder.txtBookingCode.text = item.bookingCode

        // Status styling
        val statusUpper = item.status.uppercase()
        holder.txtStatus.text = statusUpper
        if (statusUpper == "PAID" || statusUpper == "COMPLETED") {
            holder.txtStatus.setBackgroundResource(R.drawable.bg_pill_white) // Hijau/Putih sukses style
            holder.txtStatus.setTextColor(Color.parseColor("#2E7D32"))
            holder.txtStatus.text = "LUNAS"
        } else if (statusUpper == "PENDING") {
            holder.txtStatus.setBackgroundResource(R.drawable.bg_pill_dark_red)
            holder.txtStatus.setTextColor(Color.WHITE)
            holder.txtStatus.text = "BELUM BAYAR"
        } else {
            holder.txtStatus.setBackgroundColor(Color.GRAY)
            holder.txtStatus.setTextColor(Color.WHITE)
            holder.txtStatus.text = "BATAL"
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount() = items.size
}
