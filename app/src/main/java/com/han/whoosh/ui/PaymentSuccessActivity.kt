package com.han.whoosh.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.han.whoosh.MainActivity
import com.han.whoosh.R

class PaymentSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_success)

        val bookingCode = intent.getStringExtra("EXTRA_BOOKING_CODE") ?: "WOOSH-XXXX"
        val txtBookingCode = findViewById<TextView>(R.id.txt_booking_code)
        txtBookingCode.text = bookingCode

        val btnViewTicket = findViewById<Button>(R.id.btn_view_ticket)
        val btnHome = findViewById<Button>(R.id.btn_home)

        btnViewTicket.setOnClickListener {
            val intent = Intent(this, TicketListActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }

        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
        finish()
    }
}
