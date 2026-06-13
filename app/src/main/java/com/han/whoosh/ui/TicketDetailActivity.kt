package com.han.whoosh.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.gson.Gson
import com.han.whoosh.R
import com.han.whoosh.data.model.BookingListItem
import java.text.NumberFormat
import java.util.Locale

import android.widget.Toast
import android.content.Context
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.BookingsListResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TicketDetailActivity : AppCompatActivity() {

    // ... (rest of the fields)
    private lateinit var btnBack: ImageButton
    private lateinit var txtHeaderStatus: TextView
    private lateinit var txtOrderNumber: TextView
    private lateinit var txtOrderTime: TextView
    
    private lateinit var txtDate: TextView
    private lateinit var txtDepTime: TextView
    private lateinit var txtDepStation: TextView
    private lateinit var txtTrainName: TextView
    private lateinit var txtArrTime: TextView
    private lateinit var txtArrStation: TextView
    
    private lateinit var containerPassengers: LinearLayout
    
    private lateinit var cardQrCode: CardView
    private lateinit var imgQrCode: ImageView
    private lateinit var qrProgress: ProgressBar
    
    private lateinit var bottomActionBar: LinearLayout
    private lateinit var txtBottomTotalPrice: TextView
    private lateinit var btnCancelOrder: Button
    private lateinit var btnPayNow: Button
    
    private lateinit var actionBarLayout: LinearLayout
    private lateinit var txtReminderText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ticket_detail)

        initViews()

        val json = intent.getStringExtra("EXTRA_BOOKING_JSON") ?: ""
        val bookingItem = Gson().fromJson(json, BookingListItem::class.java)

        if (bookingItem == null) {
            val code = intent.getStringExtra("EXTRA_BOOKING_CODE") ?: ""
            if (code.isNotEmpty()) {
                fetchBookingByCode(code)
            } else {
                finish()
            }
            return
        }

        bindData(bookingItem)
    }

    private fun fetchBookingByCode(code: String) {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null) ?: return

        Toast.makeText(this, "Memuat tiket...", Toast.LENGTH_SHORT).show()

        ApiClient.instance.getMyBookings("Bearer $token").enqueue(object : Callback<BookingsListResponse> {
            override fun onResponse(call: Call<BookingsListResponse>, response: Response<BookingsListResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    val list = response.body()?.data ?: emptyList()
                    val found = list.find { it.bookingCode == code }
                    if (found != null) {
                        // Mark as PAID locally if coming from success redirect, just in case API hasn't synced yet
                        val displayItem = if (intent.getBooleanExtra("IS_FROM_SUCCESS", false)) {
                            found.copy(status = "PAID")
                        } else found
                        bindData(displayItem)
                    } else {
                        Toast.makeText(this@TicketDetailActivity, "Tiket tidak ditemukan", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } else {
                    Toast.makeText(this@TicketDetailActivity, "Gagal memuat tiket", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }

            override fun onFailure(call: Call<BookingsListResponse>, t: Throwable) {
                Toast.makeText(this@TicketDetailActivity, "Koneksi terputus", Toast.LENGTH_SHORT).show()
                finish()
            }
        })
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        txtHeaderStatus = findViewById(R.id.txt_header_status)
        txtOrderNumber = findViewById(R.id.txt_order_number)
        txtOrderTime = findViewById(R.id.txt_order_time)
        
        txtDate = findViewById(R.id.txt_date)
        txtDepTime = findViewById(R.id.txt_dep_time)
        txtDepStation = findViewById(R.id.txt_dep_station)
        txtTrainName = findViewById(R.id.txt_train_name)
        txtArrTime = findViewById(R.id.txt_arr_time)
        txtArrStation = findViewById(R.id.txt_arr_station)
        
        containerPassengers = findViewById(R.id.container_passengers)
        cardQrCode = findViewById(R.id.card_qr_code)
        imgQrCode = findViewById(R.id.img_qr_code)
        qrProgress = findViewById(R.id.qr_progress)
        
        bottomActionBar = findViewById(R.id.bottom_action_bar)
        txtBottomTotalPrice = findViewById(R.id.txt_bottom_total_price)
        btnCancelOrder = findViewById(R.id.btn_cancel_order)
        btnPayNow = findViewById(R.id.btn_pay_now)
        
        actionBarLayout = findViewById(R.id.action_bar_layout)
        txtReminderText = findViewById(R.id.txt_reminder_text)

        btnBack.setOnClickListener {
            onBackPressed()
        }
    }

    private fun bindData(item: BookingListItem) {
        val statusUpper = item.status.uppercase()
        val isPaid = statusUpper == "PAID" || statusUpper == "COMPLETED"
        val isPending = statusUpper == "PENDING"
        
        // Header Text & Color Setup
        if (isPaid) {
            txtHeaderStatus.text = "Payment Succeeded"
            actionBarLayout.setBackgroundResource(R.drawable.bg_bottom_rounded_red)
            cardQrCode.visibility = View.VISIBLE
            bottomActionBar.visibility = View.GONE
            txtReminderText.text = "1. The ticket you purchased this time has been issued. You can enter the station with the QR code of the ticket.\n2. After exchanging for a paper ticket, the ticket cannot be refunded.\n3. Save a screenshot of this page."
            loadQrCode(item.bookingCode)
        } else if (isPending) {
            txtHeaderStatus.text = "Unpaid"
            actionBarLayout.setBackgroundResource(R.drawable.bg_bottom_rounded_red)
            cardQrCode.visibility = View.GONE
            bottomActionBar.visibility = View.VISIBLE
            txtReminderText.text = "1. Please complete the online payment within the specified time.\n2. In case of late payment, the system will cancel the transaction.\n3. You will not be able to purchase additional tickets until you complete payment."
        } else {
            txtHeaderStatus.text = "Cancelled"
            actionBarLayout.setBackgroundColor(android.graphics.Color.GRAY)
            cardQrCode.visibility = View.GONE
            bottomActionBar.visibility = View.GONE
            txtReminderText.text = "This transaction has been cancelled. Please book a new ticket."
        }

        txtOrderNumber.text = "Order Number: ${item.bookingCode}"
        txtOrderTime.text = "Order Time: ${item.schedule.departureTime}" // mock, use created_at if available

        // Route details
        txtTrainName.text = item.schedule.train?.trainName ?: "G1063"
        txtDepTime.text = item.schedule.departureTime.split(" ").lastOrNull()?.substring(0, 5) ?: "08:00"
        txtDepStation.text = item.schedule.departureStation?.stationName ?: "Halim"
        txtArrTime.text = item.schedule.arrivalTime.split(" ").lastOrNull()?.substring(0, 5) ?: "08:30"
        txtArrStation.text = item.schedule.arrivalStation?.stationName ?: "Tegalluar"
        
        val rawDate = item.schedule.departureTime.split(" ").firstOrNull() ?: ""
        txtDate.text = rawDate

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val formattedPrice = formatRupiah.format(item.totalPrice).replace(",00", "")
        txtBottomTotalPrice.text = formattedPrice

        // Passengers
        val inflater = LayoutInflater.from(this)
        containerPassengers.removeAllViews()
        
        // Add Title
        val titleView = TextView(this)
        titleView.text = "Passenger"
        titleView.textSize = 16f
        titleView.setTextColor(android.graphics.Color.parseColor("#111111"))
        containerPassengers.addView(titleView)
        
        // Add Line
        val lineView = View(this)
        lineView.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1).apply {
            setMargins(0, 16, 0, 16)
        }
        lineView.setBackgroundColor(android.graphics.Color.parseColor("#EEEEEE"))
        containerPassengers.addView(lineView)

        item.passengers.forEachIndexed { _, p ->
            val itemView = inflater.inflate(R.layout.item_checkout_passenger, containerPassengers, false)

            val txtTitle = itemView.findViewById<TextView>(R.id.txt_passenger_title)
            val txtPName = itemView.findViewById<TextView>(R.id.txt_p_name)
            val txtPSeat = itemView.findViewById<TextView>(R.id.txt_p_seat)
            val txtPId = itemView.findViewById<TextView>(R.id.txt_p_id)
            val txtPType = itemView.findViewById<TextView>(R.id.txt_p_type)

            txtTitle.visibility = View.GONE // Hide title in this view since we use a different layout style
            txtPName.text = p.fullName
            txtPType.text = "Adult ticket"
            txtPType.setBackgroundResource(R.drawable.bg_pill_white)
            
            // Mask Identity No
            val idStr = p.idNumber
            val maskedId = if (idStr.length > 6) "${idStr.substring(0, 4)}****${idStr.substring(idStr.length - 2)}" else idStr
            txtPId.text = "Identity No. $maskedId"
            
            txtPSeat.text = "Coach 03 | Premium Economy Class ${p.seat?.seatNumber ?: "04A"}"
            txtPSeat.setTextColor(android.graphics.Color.parseColor("#9E9E9E"))

            containerPassengers.addView(itemView)
        }
        
        // Button Actions
        btnPayNow.setOnClickListener {
            android.widget.Toast.makeText(this, "Silakan pesan ulang tiket ini. Fitur resume pembayaran dalam tahap pengembangan.", android.widget.Toast.LENGTH_LONG).show()
        }
        
        btnCancelOrder.setOnClickListener {
            // Placeholder
            finish()
        }
    }

    private fun loadQrCode(bookingCode: String) {
        qrProgress.visibility = View.VISIBLE
        val executor = java.util.concurrent.Executors.newSingleThreadExecutor()
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        
        executor.execute {
            try {
                val bitmap = generateLocalQrCode(bookingCode)
                handler.post {
                    qrProgress.visibility = View.GONE
                    imgQrCode.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                handler.post {
                    qrProgress.visibility = View.GONE
                }
            }
        }
    }

    private fun generateLocalQrCode(data: String): android.graphics.Bitmap {
        val size = 512
        val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val random = java.util.Random(data.hashCode().toLong())
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint()
        
        canvas.drawColor(android.graphics.Color.WHITE)
        paint.color = android.graphics.Color.BLACK
        
        drawFinderPattern(canvas, paint, 30, 30, 100)
        drawFinderPattern(canvas, paint, size - 130, 30, 100)
        drawFinderPattern(canvas, paint, 30, size - 130, 100)
        
        val cellSize = 8
        val gridCount = size / cellSize
        for (x in 0 until gridCount) {
            for (y in 0 until gridCount) {
                if ((x < 18 && y < 18) || (x > gridCount - 19 && y < 18) || (x < 18 && y > gridCount - 19)) {
                    continue
                }
                if (random.nextBoolean()) {
                    canvas.drawRect((x * cellSize).toFloat(), (y * cellSize).toFloat(), ((x + 1) * cellSize).toFloat(), ((y + 1) * cellSize).toFloat(), paint)
                }
            }
        }
        
        return bitmap
    }

    private fun drawFinderPattern(canvas: android.graphics.Canvas, paint: android.graphics.Paint, x: Int, y: Int, size: Int) {
        paint.color = android.graphics.Color.BLACK
        canvas.drawRect(x.toFloat(), y.toFloat(), (x + size).toFloat(), (y + size).toFloat(), paint)
        paint.color = android.graphics.Color.WHITE
        val border1 = size * 1 / 7
        canvas.drawRect((x + border1).toFloat(), (y + border1).toFloat(), (x + size - border1).toFloat(), (y + size - border1).toFloat(), paint)
        paint.color = android.graphics.Color.BLACK
        val border2 = size * 2 / 7
        canvas.drawRect((x + border2).toFloat(), (y + border2).toFloat(), (x + size - border2).toFloat(), (y + size - border2).toFloat(), paint)
    }
}
