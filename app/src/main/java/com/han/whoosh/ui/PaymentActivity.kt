package com.han.whoosh.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import android.os.CountDownTimer
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.han.whoosh.MainActivity
import com.han.whoosh.R

class PaymentActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var webView: WebView
    private lateinit var loadingLayout: FrameLayout
    private lateinit var tvCountdown: TextView

    private var paymentUrl: String = ""
    private var bookingCode: String = ""
    private var countDownTimer: CountDownTimer? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        paymentUrl = intent.getStringExtra("EXTRA_PAYMENT_URL") ?: ""
        bookingCode = intent.getStringExtra("EXTRA_BOOKING_CODE") ?: ""

        if (paymentUrl.isEmpty()) {
            Toast.makeText(this, "URL Pembayaran tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        btnBack = findViewById(R.id.btn_back)
        webView = findViewById(R.id.web_view)
        loadingLayout = findViewById(R.id.loading_layout)
        tvCountdown = findViewById(R.id.tv_countdown)

        btnBack.setOnClickListener {
            showCancelConfirmationDialog()
        }

        setupWebView()
        startCountdownTimer()
    }

    private fun startCountdownTimer() {
        // 10 minutes = 600,000 milliseconds
        countDownTimer = object : CountDownTimer(600000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                tvCountdown.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                tvCountdown.text = "00:00"
                showTimeOutDialog()
            }
        }.start()
    }

    private fun showTimeOutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Waktu Habis")
            .setMessage("Waktu pembayaran Anda (10 menit) telah habis. Pesanan dibatalkan otomatis.")
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(intent)
                finish()
            }
            .show()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                loadingLayout.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                loadingLayout.visibility = View.GONE

                // Memantau status pembayaran sukses dari URL redirect
                if (url != null && (url.contains("payment/simulate/complete") || url.contains("payment-success") || url.contains("complete") || url.contains("ngrok-free.dev"))) {
                    showSuccessDialog()
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: ""
                if (url.contains("payment/simulate/complete") || url.contains("payment-success") || url.contains("complete") || url.contains("ngrok-free.dev")) {
                    showSuccessDialog()
                    return true
                }
                return super.shouldOverrideUrlLoading(view, request)
            }
        }

        webView.loadUrl(paymentUrl)
    }

    private fun showSuccessDialog() {
        try {
            val intent = Intent(this, TicketDetailActivity::class.java).apply {
                putExtra("EXTRA_BOOKING_CODE", bookingCode)
                putExtra("IS_FROM_SUCCESS", true)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Pembayaran Berhasil! (Screen error: ${e.message})", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun showCancelConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Batal Bayar?")
            .setMessage("Jika keluar sekarang, pemesanan Anda tetap disimpan sementara (pending) tetapi kursi belum terbayar sepenuhnya.")
            .setPositiveButton("Ya, Keluar") { _, _ ->
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            showCancelConfirmationDialog()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
