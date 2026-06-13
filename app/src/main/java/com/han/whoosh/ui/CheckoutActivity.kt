package com.han.whoosh.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.han.whoosh.MainActivity
import com.han.whoosh.R
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.BookingRequest
import com.han.whoosh.data.model.BookingResponse
import com.han.whoosh.data.model.PassengerRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var txtOrigin: TextView
    private lateinit var txtDestination: TextView
    private lateinit var txtSeatsDuration: TextView
    private lateinit var txtDate: TextView
    private lateinit var txtTrainName: TextView
    private lateinit var txtDepartureTime: TextView
    private lateinit var txtArrivalTime: TextView
    private lateinit var txtDateArrival: TextView
    private lateinit var txtSeats: TextView
    private lateinit var txtBookingCode: TextView
    private lateinit var txtDateHeader: TextView
    private lateinit var txtTotalPrice: TextView
    private lateinit var txtPriceBreakdown: TextView
    private lateinit var containerPassengers: LinearLayout
    private lateinit var btnConfirmPay: MaterialButton
    private lateinit var loadingOverlay: FrameLayout

    // Data booking yang akan dikirim ke API
    private var scheduleId: Int = 1          // Dummy ID; ganti jika ada API jadwal nyata
    private var totalPrice: Int = 0
    private var passengerCount: Int = 1
    private val passengerRequestList = mutableListOf<PassengerRequest>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        initViews()
        setupData()
        setupListeners()
    }

    private fun initViews() {
        btnBack             = findViewById(R.id.btn_back)
        txtOrigin           = findViewById(R.id.txt_origin)
        txtDestination      = findViewById(R.id.txt_destination)
        txtSeatsDuration    = findViewById(R.id.txt_seats_duration)
        txtDate             = findViewById(R.id.txt_date)
        txtTrainName        = findViewById(R.id.txt_train_name)
        txtDepartureTime    = findViewById(R.id.txt_departure_time)
        txtArrivalTime      = findViewById(R.id.txt_arrival_time)
        txtDateArrival      = findViewById(R.id.txt_date_arrival)
        txtSeats            = findViewById(R.id.txt_seats)
        txtBookingCode      = findViewById(R.id.txt_booking_code)
        txtDateHeader       = findViewById(R.id.txt_date_header)
        txtTotalPrice       = findViewById(R.id.txt_total_price)
        txtPriceBreakdown   = findViewById(R.id.txt_price_breakdown)
        containerPassengers = findViewById(R.id.container_checkout_passengers)
        btnConfirmPay       = findViewById(R.id.btn_confirm_pay)
        loadingOverlay      = findViewById(R.id.loading_overlay)
    }

    private fun setupData() {
        // Ambil data dari Intent
        scheduleId = intent.getIntExtra("EXTRA_SCHEDULE_ID", 1)
        val route = intent.getStringExtra("EXTRA_ROUTE") ?: ""
        val date = intent.getStringExtra("EXTRA_DATE") ?: ""
        val trainName = intent.getStringExtra("EXTRA_TRAIN_NAME") ?: ""
        val departureTime = intent.getStringExtra("EXTRA_DEPARTURE_TIME") ?: ""
        val pricePerTicket = intent.getIntExtra("EXTRA_PRICE", 0)
        passengerCount = intent.getIntExtra("EXTRA_PASSENGER_COUNT", 1)

        val seats = intent.getStringArrayListExtra("EXTRA_SEATS") ?: arrayListOf()
        val names = intent.getStringArrayListExtra("EXTRA_PASSENGER_NAMES") ?: arrayListOf()
        val ids = intent.getStringArrayListExtra("EXTRA_PASSENGER_IDS") ?: arrayListOf()
        val types = intent.getStringArrayListExtra("EXTRA_PASSENGER_TYPES") ?: arrayListOf()

        // Hitung total harga
        totalPrice = pricePerTicket * passengerCount

        val arrivalTime = intent.getStringExtra("EXTRA_ARRIVAL_TIME") ?: ""

        // Tampilkan info kereta
        val parts = route.split("->").map { it.trim() }
        if (parts.size >= 2) {
            val originStr = parts[0]
            val destStr = parts[1]
            txtOrigin.text = if (originStr.contains("Halim", true)) "HLM" else "Pdl"
            txtDestination.text = if (destStr.contains("Tegalluar", true)) "TGL" else "Pdl"
        } else {
            txtOrigin.text = "HLM"
            txtDestination.text = "TGL"
        }
        
        txtSeatsDuration.text = "${seats.size} Seats • 45m"
        txtDate.text         = date
        txtDateArrival.text  = date
        txtDateHeader.text   = date
        txtTrainName.text    = trainName
        txtDepartureTime.text = if (departureTime.isNotEmpty()) departureTime else "--:--"
        txtArrivalTime.text  = if (arrivalTime.isNotEmpty()) arrivalTime else "--:--"
        txtSeats.text        = if (seats.isNotEmpty()) seats.joinToString(", ") else "-"
        txtBookingCode.text  = "№ PENDING"   // akan diupdate setelah API berhasil

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val priceFormatted = formatRupiah.format(pricePerTicket).replace(",00", "")
        val totalFormatted = formatRupiah.format(totalPrice).replace(",00", "")

        txtTotalPrice.text = totalFormatted
        if (passengerCount > 1) {
            txtPriceBreakdown.text = "$passengerCount × $priceFormatted = $totalFormatted"
            txtPriceBreakdown.visibility = View.VISIBLE
        } else {
            txtPriceBreakdown.visibility = View.GONE
        }

        // Render kartu penumpang secara dinamis + build passengerRequestList untuk API
        val inflater = LayoutInflater.from(this)
        passengerRequestList.clear()
        for (i in 0 until passengerCount) {
            val itemView = inflater.inflate(R.layout.item_checkout_passenger, containerPassengers, false)

            val txtTitle = itemView.findViewById<TextView>(R.id.txt_passenger_title)
            val txtPName = itemView.findViewById<TextView>(R.id.txt_p_name)
            val txtPSeat = itemView.findViewById<TextView>(R.id.txt_p_seat)
            val txtPId = itemView.findViewById<TextView>(R.id.txt_p_id)
            val txtPType = itemView.findViewById<TextView>(R.id.txt_p_type)

            val name = if (i < names.size) names[i] else "-"
            val seat = if (i < seats.size) seats[i] else "-"
            val id   = if (i < ids.size)   ids[i]   else "-"
            val type = if (i < types.size) types[i] else "-"

            txtTitle.text = "Penumpang ${i + 1}${if (i == 0) " (Anda)" else ""}"
            txtPName.text = name
            txtPSeat.text = seat
            txtPId.text   = id
            txtPType.text = type

            containerPassengers.addView(itemView)

            // Tambahkan ke list untuk dikirim ke API
            passengerRequestList.add(PassengerRequest(
                fullName   = name,
                idNumber   = id,
                seatNumber = seat
            ))
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnConfirmPay.setOnClickListener {
            submitBooking()
        }
    }

    private fun submitBooking() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null)

        if (token == null) {
            Toast.makeText(this, "Sesi habis. Silakan login ulang.", Toast.LENGTH_SHORT).show()
            return
        }

        // Tampilkan loading
        loadingOverlay.visibility = View.VISIBLE
        btnConfirmPay.isEnabled = false

        val bookingRequest = BookingRequest(
            scheduleId = scheduleId,
            totalPrice = totalPrice,
            passengers = passengerRequestList
        )

        ApiClient.instance.createBooking("Bearer $token", bookingRequest)
            .enqueue(object : Callback<BookingResponse> {
                override fun onResponse(call: Call<BookingResponse>, response: Response<BookingResponse>) {
                    loadingOverlay.visibility = View.GONE
                    btnConfirmPay.isEnabled = true

                    if (response.isSuccessful && response.body()?.success == true) {
                        val bookingCode = response.body()?.data?.bookingCode ?: "WH-XXXXXX"
                        val paymentUrl = response.body()?.data?.paymentUrl ?: ""
                        
                        val intent = Intent(this@CheckoutActivity, PaymentActivity::class.java).apply {
                            putExtra("EXTRA_BOOKING_CODE", bookingCode)
                            putExtra("EXTRA_PAYMENT_URL", paymentUrl)
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        var errorMsg = response.body()?.message
                        if (errorMsg == null && response.errorBody() != null) {
                            try {
                                val errorJson = JSONObject(response.errorBody()!!.string())
                                errorMsg = errorJson.getString("message")
                            } catch (e: Exception) {
                                // Ignore json parse error
                            }
                        }
                        errorMsg = errorMsg ?: "Terjadi kesalahan (kode ${response.code()})"
                        showErrorDialog(errorMsg)
                    }
                }

                override fun onFailure(call: Call<BookingResponse>, t: Throwable) {
                    loadingOverlay.visibility = View.GONE
                    btnConfirmPay.isEnabled = true
                    showErrorDialog("Gagal terhubung ke server: ${t.localizedMessage}")
                }
            })
    }

    private fun showSuccessDialog(bookingCode: String) {
        // Perbarui nomor booking di header layar
        txtBookingCode.text = "№ $bookingCode"

        AlertDialog.Builder(this)
            .setTitle("🎉 Booking Berhasil!")
            .setMessage("Kode booking Anda:\n\n$bookingCode\n\nKursi telah dikunci. Selamat menikmati perjalanan bersama Whoosh!")
            .setCancelable(false)
            .setPositiveButton("Kembali ke Beranda") { _, _ ->
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
            .show()
    }

    private fun showErrorDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("⚠️ Booking Gagal")
            .setMessage(message)
            .setPositiveButton("Coba Lagi", null)
            .show()
    }
}
