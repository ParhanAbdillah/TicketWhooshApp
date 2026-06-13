package com.han.whoosh.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.han.whoosh.R
import java.text.NumberFormat
import java.util.Locale

class SeatSelectionActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var gridSeats: GridLayout
    private lateinit var txtSelectedSeat: TextView
    private lateinit var txtPassengerCount: TextView
    private lateinit var btnNext: MaterialButton
    private lateinit var layoutClassSelector: LinearLayout
    private lateinit var txtSeatClass: TextView
    private lateinit var txtBottomClass: TextView
    private lateinit var txtSelectedCount: TextView
    private lateinit var carriageButtons: List<TextView>
    private lateinit var txtPassengerName: TextView

    private val selectedSeatViews = mutableListOf<TextView>()
    private val selectedSeatNames = mutableListOf<String>()
    private var selectedCarriage: String = "06"
    private var seatList: List<com.han.whoosh.data.model.SeatItem> = emptyList()

    // Variabel untuk menangkap data intent sebelumnya
    private var route: String = ""
    private var date: String = ""
    private var scheduleId: Int = 1
    private var trainName: String = ""
    private var departureTime: String = ""
    private var arrivalTime: String = ""
    private var price: Int = 0
    private var passengerCount: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seat_selection)

        // Tangkap data
        route         = intent.getStringExtra("EXTRA_ROUTE") ?: ""
        date          = intent.getStringExtra("EXTRA_DATE") ?: ""
        scheduleId    = intent.getIntExtra("EXTRA_SCHEDULE_ID", 1)
        trainName     = intent.getStringExtra("EXTRA_TRAIN_NAME") ?: ""
        departureTime = intent.getStringExtra("EXTRA_DEPARTURE_TIME") ?: ""
        arrivalTime   = intent.getStringExtra("EXTRA_ARRIVAL_TIME") ?: ""
        price         = intent.getIntExtra("EXTRA_PRICE", 0)
        passengerCount = intent.getIntExtra("EXTRA_PASSENGER_COUNT", 1)

        initViews()
        setupListeners()
        fetchUserProfile()
    }

    override fun onResume() {
        super.onResume()
        fetchSeatsFromApi()
    }

    private fun fetchUserProfile() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", android.content.Context.MODE_PRIVATE)
        val token = "Bearer " + (sharedPref.getString("access_token", "") ?: "")
        
        com.han.whoosh.data.api.ApiClient.instance.getUser(token).enqueue(object : retrofit2.Callback<com.han.whoosh.data.model.User> {
            override fun onResponse(
                call: retrofit2.Call<com.han.whoosh.data.model.User>,
                response: retrofit2.Response<com.han.whoosh.data.model.User>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    txtPassengerName.text = user.full_name
                }
            }

            override fun onFailure(call: retrofit2.Call<com.han.whoosh.data.model.User>, t: Throwable) {
                // Keep default placeholder or show generic text
                txtPassengerName.text = "Akun Saya"
            }
        })
    }

    private fun fetchSeatsFromApi() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", android.content.Context.MODE_PRIVATE)
        val token = "Bearer " + (sharedPref.getString("access_token", "") ?: "")
        
        com.han.whoosh.data.api.ApiClient.instance.getSeatsStatus(token, scheduleId).enqueue(object : retrofit2.Callback<com.han.whoosh.data.model.SeatsResponse> {
            override fun onResponse(
                call: retrofit2.Call<com.han.whoosh.data.model.SeatsResponse>,
                response: retrofit2.Response<com.han.whoosh.data.model.SeatsResponse>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val seatsResponse = response.body()!!
                    if (seatsResponse.success) {
                        seatList = seatsResponse.data
                        setupSeatGrid()
                    } else {
                        android.widget.Toast.makeText(this@SeatSelectionActivity, "Gagal memuat data kursi", android.widget.Toast.LENGTH_SHORT).show()
                    }
                } else {
                    android.widget.Toast.makeText(this@SeatSelectionActivity, "Gagal memuat data kursi: ${response.code()}", android.widget.Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<com.han.whoosh.data.model.SeatsResponse>, t: Throwable) {
                android.widget.Toast.makeText(this@SeatSelectionActivity, "Error: ${t.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        gridSeats = findViewById(R.id.grid_seats)
        txtSelectedSeat = findViewById(R.id.txt_selected_seat)
        txtPassengerCount = findViewById(R.id.txt_passenger_count)
        btnNext = findViewById(R.id.btn_next)
        
        layoutClassSelector = findViewById(R.id.layout_class_selector)
        txtSeatClass = findViewById(R.id.txt_seat_class)
        txtBottomClass = findViewById(R.id.txt_bottom_class)
        txtSelectedCount = findViewById(R.id.txt_selected_count)
        txtPassengerName = findViewById(R.id.txt_passenger_name)

        // Carriage buttons initialization
        carriageButtons = listOf(
            findViewById(R.id.btn_carriage_01),
            findViewById(R.id.btn_carriage_02),
            findViewById(R.id.btn_carriage_03),
            findViewById(R.id.btn_carriage_04),
            findViewById(R.id.btn_carriage_05),
            findViewById(R.id.btn_carriage_06),
            findViewById(R.id.btn_carriage_07),
            findViewById(R.id.btn_carriage_08)
        )

        txtPassengerCount.text = "$passengerCount Dewasa"
        
        // Setup initial default class: Premium Economy
        applyClassCarriageLogic("Premium Economy")
    }

    private fun applyClassCarriageLogic(seatClass: String) {
        // Logika Gerbong:
        // Premium Economy: 02, 03, 04, 05, 06, 07
        // Business Class: 08
        // First Class: 01
        
        val allowedCarriages = when (seatClass) {
            "First Class" -> listOf("01")
            "Business Class" -> listOf("08")
            "Premium Economy" -> listOf("02", "03", "04", "05", "06", "07")
            else -> listOf("02", "03", "04", "05", "06", "07")
        }

        // Tampilkan hanya gerbong yang sesuai dengan kelasnya
        carriageButtons.forEach { button ->
            if (allowedCarriages.contains(button.text.toString())) {
                button.visibility = View.VISIBLE
            } else {
                button.visibility = View.GONE
            }
        }

        // Auto-select gerbong pertama yang tersedia untuk kelas tersebut
        selectedCarriage = allowedCarriages.first()
        updateCarriageSelection()
        
        // Regenerate layout untuk mensimulasikan denah kelas yang baru
        setupSeatGrid()
    }

    private fun setupSeatGrid() {
        gridSeats.removeAllViews()
        val currentClass = txtSeatClass.text.toString()
        
        val rows: Int
        val cols: Int
        val colNames: List<String>
        
        when (currentClass) {
            "First Class" -> {
                rows = 6
                cols = 4 // A, C, (Lorong), F
                colNames = listOf("A", "C", "", "F")
                gridSeats.columnCount = 4
            }
            "Business Class" -> {
                rows = 8
                cols = 5 // A, C, (Lorong), D, F
                colNames = listOf("A", "C", "", "D", "F")
                gridSeats.columnCount = 5
            }
            else -> { // Premium Economy
                rows = 10
                cols = 6 // A, B, C, (Lorong), D, F
                colNames = listOf("A", "B", "C", "", "D", "F")
                gridSeats.columnCount = 6
            }
        }

        for (r in 1..rows) {
            for (c in 0 until cols) {
                if (colNames[c].isEmpty()) {
                    // Lorong (aisle)
                    val space = View(this).apply {
                        layoutParams = GridLayout.LayoutParams().apply {
                            width = (24 * resources.displayMetrics.density).toInt()
                            height = (48 * resources.displayMetrics.density).toInt()
                        }
                    }
                    gridSeats.addView(space)
                    continue
                }

                val seatName = "$r${colNames[c]}"
                // Cari status kursi dari database (seatList)
                val seatItem = seatList.find { it.seatNumber.equals(seatName, ignoreCase = true) }
                val isOccupied = seatItem?.let { !it.isAvailable } ?: false

                val seatView = TextView(this).apply {
                    text = seatName
                    gravity = Gravity.CENTER
                    textSize = 12f
                    
                    if (isOccupied) {
                        setTextColor(Color.TRANSPARENT) // Sembunyikan teks karena ikon silang ada di background
                        setBackgroundResource(R.drawable.ic_seat_modern_occupied)
                    } else {
                        setTextColor(Color.parseColor("#D32F2F")) // Merah Crimson untuk tersedia
                        setBackgroundResource(R.drawable.ic_seat_modern_available)
                    }
                    
                    val size = (42 * resources.displayMetrics.density).toInt()
                    val margin = (4 * resources.displayMetrics.density).toInt()
                    
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = size
                        height = size
                        setMargins(margin, margin, margin, margin)
                    }

                    if (!isOccupied) {
                        setOnClickListener {
                            onSeatClicked(this, seatName)
                        }
                    }
                }
                gridSeats.addView(seatView)
            }
        }
    }

    private fun onSeatClicked(view: TextView, seatName: String) {
        if (selectedSeatNames.contains(seatName)) {
            // Batalkan pilihan
            selectedSeatNames.remove(seatName)
            selectedSeatViews.remove(view)
            view.setBackgroundResource(R.drawable.ic_seat_modern_available)
            view.setTextColor(Color.parseColor("#D32F2F")) // Reset to Crimson Red
        } else {
            // Pilih kursi baru
            if (selectedSeatNames.size >= passengerCount) {
                android.widget.Toast.makeText(this, "Anda hanya memesan $passengerCount kursi", android.widget.Toast.LENGTH_SHORT).show()
                return
            }
            selectedSeatNames.add(seatName)
            selectedSeatViews.add(view)
            view.setBackgroundResource(R.drawable.ic_seat_modern_selected)
            view.setTextColor(Color.WHITE) // Set to White when selected
        }

        updateBottomPanel()
    }

    private fun updateBottomPanel() {
        txtSelectedSeat.text = if (selectedSeatNames.isEmpty()) "-" else selectedSeatNames.joinToString(", ")
        btnNext.isEnabled = selectedSeatNames.size == passengerCount
        txtSelectedCount.text = selectedSeatNames.size.toString()

        val totalPrice = price * passengerCount
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val formattedPrice = formatRupiah.format(totalPrice).replace(",00", "")
        
        btnNext.text = "Pesan Tiket - $formattedPrice"
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            onBackPressed()
        }

        carriageButtons.forEach { button ->
            button.setOnClickListener {
                selectedCarriage = button.text.toString()
                updateCarriageSelection()
                // Regenerate seat grid randomly to simulate new carriage seat map
                setupSeatGrid()
                selectedSeatNames.clear()
                selectedSeatViews.clear()
                updateBottomPanel()
            }
        }

        val showClassSelectorDialog = {
            val classes = arrayOf("First Class", "Business Class", "Premium Economy")
            android.app.AlertDialog.Builder(this)
                .setTitle("Pilih Kelas Kursi")
                .setItems(classes) { _, which ->
                    val selectedClass = classes[which]
                    txtSeatClass.text = selectedClass
                    
                    txtBottomClass.text = selectedClass.split(" ").firstOrNull() ?: selectedClass
                    
                    val basePrice = intent.getIntExtra("EXTRA_PRICE", 0)
                    price = when (selectedClass) {
                        "First Class" -> basePrice * 2
                        "Business Class" -> (basePrice * 1.5).toInt()
                        "Premium Economy" -> basePrice
                        else -> basePrice 
                    }

                    // Mengosongkan kursi yang sudah dipilih (Auto Reset)
                    selectedSeatNames.clear()
                    selectedSeatViews.clear()
                    
                    // Set logic gerbong (otomatis regenerasi grid)
                    applyClassCarriageLogic(selectedClass)

                    updateBottomPanel()
                }
                .show()
        }

        layoutClassSelector.setOnClickListener { showClassSelectorDialog() }
        txtSeatClass.setOnClickListener { showClassSelectorDialog() }

        btnNext.setOnClickListener {
            val intent = Intent(this, PassengerInputActivity::class.java).apply {
                putExtra("EXTRA_ROUTE", route)
                putExtra("EXTRA_DATE", date)
                putExtra("EXTRA_SCHEDULE_ID", scheduleId)
                putExtra("EXTRA_TRAIN_NAME", trainName)
                putExtra("EXTRA_DEPARTURE_TIME", departureTime)
                putExtra("EXTRA_ARRIVAL_TIME", arrivalTime)
                putExtra("EXTRA_PRICE", price)
                putExtra("EXTRA_PASSENGER_COUNT", passengerCount)
                putStringArrayListExtra("EXTRA_SEATS", ArrayList(selectedSeatNames))
            }
            startActivity(intent)
        }
    }

    private fun updateCarriageSelection() {
        carriageButtons.forEach { button ->
            if (button.text == selectedCarriage) {
                button.setBackgroundResource(R.drawable.bg_carriage_selected)
                button.setTextColor(Color.WHITE)
            } else {
                button.setBackgroundResource(R.drawable.bg_carriage_unselected)
                button.setTextColor(Color.parseColor("#D32F2F"))
            }
        }
    }
}
