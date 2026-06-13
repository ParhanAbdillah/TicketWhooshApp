package com.han.whoosh.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.han.whoosh.R
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.User
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PassengerInputActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var containerPassengers: LinearLayout
    private lateinit var btnNext: MaterialButton

    // Data dari intent sebelumnya
    private var route: String = ""
    private var date: String = ""
    private var scheduleId: Int = 1
    private var trainName: String = ""
    private var departureTime: String = ""
    private var arrivalTime: String = ""
    private var price: Int = 0
    private var passengerCount: Int = 1
    private var seats: ArrayList<String> = arrayListOf()

    private var primaryUserName: String = "Penumpang Utama"
    private var primaryUserId: String = "1234567890"

    // Simpan referensi ke view input dinamis
    private val dynamicNameInputs = mutableListOf<TextInputEditText>()
    private val dynamicIdInputs = mutableListOf<TextInputEditText>()
    private val dynamicTypeSpinners = mutableListOf<Spinner>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_passenger_input)

        // Tangkap data
        route         = intent.getStringExtra("EXTRA_ROUTE") ?: ""
        date          = intent.getStringExtra("EXTRA_DATE") ?: ""
        scheduleId    = intent.getIntExtra("EXTRA_SCHEDULE_ID", 1)
        trainName     = intent.getStringExtra("EXTRA_TRAIN_NAME") ?: ""
        departureTime = intent.getStringExtra("EXTRA_DEPARTURE_TIME") ?: ""
        arrivalTime   = intent.getStringExtra("EXTRA_ARRIVAL_TIME") ?: ""
        price         = intent.getIntExtra("EXTRA_PRICE", 0)
        passengerCount = intent.getIntExtra("EXTRA_PASSENGER_COUNT", 1)
        seats         = intent.getStringArrayListExtra("EXTRA_SEATS") ?: arrayListOf()

        initViews()
        setupListeners()
        loadPrimaryUserAndProceed()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        containerPassengers = findViewById(R.id.container_passengers)
        btnNext = findViewById(R.id.btn_next)
    }

    private fun loadPrimaryUserAndProceed() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null)

        if (token != null) {
            ApiClient.instance.getUser("Bearer $token").enqueue(object : Callback<User> {
                override fun onResponse(call: Call<User>, response: Response<User>) {
                    if (response.isSuccessful && response.body() != null) {
                        primaryUserName = response.body()!!.full_name
                    }
                    handlePassengerLogic()
                }

                override fun onFailure(call: Call<User>, t: Throwable) {
                    handlePassengerLogic()
                }
            })
        } else {
            handlePassengerLogic()
        }
    }

    private fun handlePassengerLogic() {
        // Tampilkan form untuk semua penumpang (mulai dari Penumpang 1)
        generateDynamicForms()
    }

    private fun generateDynamicForms() {
        val inflater = LayoutInflater.from(this)
        val passengerTypes = listOf("Dewasa", "Anak-anak")

        for (i in 0 until passengerCount) {
            val view = inflater.inflate(R.layout.item_passenger_input, containerPassengers, false)
            
            val txtTitle = view.findViewById<TextView>(R.id.txt_passenger_title)
            val etName = view.findViewById<TextInputEditText>(R.id.et_name)
            val etIdCard = view.findViewById<TextInputEditText>(R.id.et_id_card)
            val spinnerType = view.findViewById<Spinner>(R.id.spinner_passenger_type)

            if (i == 0) {
                txtTitle.text = "Penumpang 1 (Pemesan Utama)"
                etName.setText(primaryUserName)
            } else {
                txtTitle.text = "Penumpang ${i + 1}"
            }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                passengerTypes
            ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
            spinnerType.adapter = adapter

            dynamicNameInputs.add(etName)
            dynamicIdInputs.add(etIdCard)
            dynamicTypeSpinners.add(spinnerType)

            containerPassengers.addView(view)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnNext.setOnClickListener {
            if (validateDynamicInputs()) {
                val names = arrayListOf<String>()
                val ids = arrayListOf<String>()
                val types = arrayListOf<String>()

                for (i in 0 until dynamicNameInputs.size) {
                    names.add(dynamicNameInputs[i].text.toString().trim())
                    ids.add(dynamicIdInputs[i].text.toString().trim())
                    types.add(dynamicTypeSpinners[i].selectedItem.toString())
                }

                proceedToCheckout(names, ids, types)
            }
        }
    }

    private fun validateDynamicInputs(): Boolean {
        var isValid = true

        for (i in 0 until dynamicNameInputs.size) {
            val name = dynamicNameInputs[i].text.toString().trim()
            val id = dynamicIdInputs[i].text.toString().trim()

            if (name.isEmpty()) {
                dynamicNameInputs[i].error = "Nama tidak boleh kosong"
                isValid = false
            } else if (name.length < 3) {
                dynamicNameInputs[i].error = "Nama terlalu pendek"
                isValid = false
            }

            if (id.isEmpty()) {
                dynamicIdInputs[i].error = "Nomor identitas tidak boleh kosong"
                isValid = false
            } else if (id.length < 10) {
                dynamicIdInputs[i].error = "Identitas minimal 10 digit angka"
                isValid = false
            }
        }

        return isValid
    }

    private fun proceedToCheckout(names: ArrayList<String>, ids: ArrayList<String>, types: ArrayList<String>) {
        val intent = Intent(this, CheckoutActivity::class.java).apply {
            putExtra("EXTRA_ROUTE", route)
            putExtra("EXTRA_DATE", date)
            putExtra("EXTRA_SCHEDULE_ID", scheduleId)
            putExtra("EXTRA_TRAIN_NAME", trainName)
            putExtra("EXTRA_DEPARTURE_TIME", departureTime)
            putExtra("EXTRA_ARRIVAL_TIME", arrivalTime)
            putExtra("EXTRA_PRICE", price)
            putStringArrayListExtra("EXTRA_SEATS", seats)
            putStringArrayListExtra("EXTRA_PASSENGER_NAMES", names)
            putStringArrayListExtra("EXTRA_PASSENGER_IDS", ids)
            putStringArrayListExtra("EXTRA_PASSENGER_TYPES", types)
            putExtra("EXTRA_PASSENGER_COUNT", passengerCount)
        }
        startActivity(intent)
        // Kita juga bisa finish() agar user tidak back ke bypass form ini jika passenger == 1
        if (passengerCount == 1) {
            finish()
        }
    }
}
