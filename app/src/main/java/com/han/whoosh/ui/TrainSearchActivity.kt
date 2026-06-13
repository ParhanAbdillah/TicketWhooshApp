package com.han.whoosh.ui

import android.animation.ObjectAnimator
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.WindowCompat
import com.google.android.material.button.MaterialButton
import com.han.whoosh.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TrainSearchActivity : AppCompatActivity() {

    private lateinit var txtDate: TextView
    private lateinit var spinnerOrigin: Spinner
    private lateinit var spinnerDestination: Spinner
    private lateinit var spinnerPassengerCount: Spinner
    private lateinit var btnSearch: MaterialButton
    private lateinit var btnSwap: View
    private lateinit var layoutDatePicker: LinearLayout
    private lateinit var toolbar: Toolbar

    private val stations = listOf("Halim", "Karawang", "Padalarang", "Tegalluar")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Agar status bar dihormati dan toolbar tidak tertutup notch/kamera
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContentView(R.layout.activity_train_search)

        // Inisialisasi semua views
        toolbar          = findViewById(R.id.toolbar)
        txtDate          = findViewById(R.id.txt_date)
        spinnerOrigin    = findViewById(R.id.spinner_origin)
        spinnerDestination = findViewById(R.id.spinner_destination)
        spinnerPassengerCount = findViewById(R.id.spinner_passenger_count)
        btnSearch        = findViewById(R.id.btn_search)
        btnSwap          = findViewById(R.id.btn_swap)
        layoutDatePicker = findViewById(R.id.layout_date_picker)

        setupToolbar()
        setupSpinners()
        setupDatePicker()
        setupSwapButton()
        setupSearchButton()
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            stations
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerOrigin.adapter = adapter
        spinnerDestination.adapter = adapter
        spinnerDestination.setSelection(3) // Default tujuan: Tegalluar

        val passengerCounts = listOf("1", "2", "3", "4")
        val countAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            passengerCounts
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spinnerPassengerCount.adapter = countAdapter
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale("id", "ID"))

        // Set tanggal hari ini sebagai default
        txtDate.text = sdf.format(calendar.time)
        txtDate.setTextColor(getColor(android.R.color.black))

        layoutDatePicker.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    txtDate.text = sdf.format(calendar.time)
                    txtDate.setTextColor(getColor(android.R.color.black))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).also {
                it.datePicker.minDate = System.currentTimeMillis() - 1000
                it.show()
            }
        }
    }

    private fun setupSwapButton() {
        btnSwap.setOnClickListener {
            // Animasi rotate 180 derajat
            ObjectAnimator.ofFloat(btnSwap, "rotation", 0f, 180f).apply {
                duration = 300
                interpolator = OvershootInterpolator()
                start()
            }

            val originPos = spinnerOrigin.selectedItemPosition
            val destPos   = spinnerDestination.selectedItemPosition
            spinnerOrigin.setSelection(destPos)
            spinnerDestination.setSelection(originPos)
        }
    }

    private fun setupSearchButton() {
        btnSearch.setOnClickListener {
            val origin      = spinnerOrigin.selectedItem?.toString() ?: ""
            val destination = spinnerDestination.selectedItem?.toString() ?: ""
            val date        = txtDate.text.toString()

            if (origin == destination) {
                Toast.makeText(this, "⚠️ Stasiun asal dan tujuan tidak boleh sama!", Toast.LENGTH_SHORT).show()
                // Animasi shake pada tombol
                ObjectAnimator.ofFloat(btnSearch, "translationX", 0f, 15f, -15f, 10f, -10f, 0f).apply {
                    duration = 400
                    start()
                }
                return@setOnClickListener
            }

            // Animasi scale tekan
            btnSearch.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).withEndAction {
                btnSearch.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }.start()

            val passengerCountStr = spinnerPassengerCount.selectedItem?.toString() ?: "1"
            val passengerCount = passengerCountStr.toIntOrNull() ?: 1

            // Navigasi ke ScheduleActivity
            val intent = Intent(this, ScheduleListActivity::class.java).apply {
                putExtra("EXTRA_ORIGIN", origin)
                putExtra("EXTRA_DESTINATION", destination)
                putExtra("EXTRA_DATE", date)
                putExtra("EXTRA_PASSENGER_COUNT", passengerCount)
            }
            startActivity(intent)
        }
    }
}
