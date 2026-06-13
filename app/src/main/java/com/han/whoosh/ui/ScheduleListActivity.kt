package com.han.whoosh.ui

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.han.whoosh.R
import com.han.whoosh.data.model.ScheduleResponse

class ScheduleListActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var txtOrigin: TextView
    private lateinit var txtDestination: TextView
    private lateinit var txtDate: TextView
    private lateinit var txtScheduleCount: TextView
    private lateinit var rvSchedules: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_list)

        btnBack = findViewById(R.id.btn_back)
        txtOrigin = findViewById(R.id.txt_origin)
        txtDestination = findViewById(R.id.txt_destination)
        txtDate = findViewById(R.id.txt_date)
        txtScheduleCount = findViewById(R.id.txt_schedule_count)
        rvSchedules = findViewById(R.id.rv_schedules)

        // Ambil data dari Intent
        val origin = intent.getStringExtra("EXTRA_ORIGIN") ?: ""
        val destination = intent.getStringExtra("EXTRA_DESTINATION") ?: ""
        val date = intent.getStringExtra("EXTRA_DATE") ?: ""
        val passengerCount = intent.getIntExtra("EXTRA_PASSENGER_COUNT", 1)

        // Set Header
        txtOrigin.text = origin
        txtDestination.text = destination
        txtDate.text = date

        // Set tombol back
        btnBack.setOnClickListener {
            onBackPressed()
        }

        setupRecyclerView("$origin -> $destination", date, passengerCount)
    }

    private fun setupRecyclerView(route: String, date: String, passengerCount: Int) {
        rvSchedules.layoutManager = LinearLayoutManager(this)

        // Dummy Data untuk jadwal kereta (ID disesuaikan dengan DB jika memungkinkan, default 1-4)
        val dummySchedules = listOf(
            ScheduleResponse(1, "Whoosh G123", "08:00", "08:45", "45 Menit", 300000),
            ScheduleResponse(2, "Whoosh G125", "10:30", "11:15", "45 Menit", 300000),
            ScheduleResponse(3, "Whoosh G127", "13:00", "13:45", "45 Menit", 300000),
            ScheduleResponse(4, "Whoosh G129", "15:45", "16:30", "45 Menit", 300000),
            ScheduleResponse(1, "Whoosh G131", "18:20", "19:05", "45 Menit", 300000)
        )

        txtScheduleCount.text = "Menampilkan ${dummySchedules.size} keberangkatan tersedia"

        val adapter = ScheduleAdapter(dummySchedules, route, date, passengerCount)
        rvSchedules.adapter = adapter
    }
}
