package com.han.whoosh.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.han.whoosh.R
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.AuthResponse
import com.han.whoosh.data.model.RegisterRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var inputLayoutName: TextInputLayout
    private lateinit var etName: TextInputEditText
    private lateinit var inputLayoutEmail: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var inputLayoutPhone: TextInputLayout
    private lateinit var etPhone: TextInputEditText
    private lateinit var inputLayoutPassword: TextInputLayout
    private lateinit var etPassword: TextInputEditText
    private lateinit var inputLayoutConfirmPassword: TextInputLayout
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var btnRegister: MaterialButton
    private lateinit var progressRegister: ProgressBar
    private lateinit var txtLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        inputLayoutName = findViewById(R.id.input_layout_name)
        etName = findViewById(R.id.et_name)
        inputLayoutEmail = findViewById(R.id.input_layout_email)
        etEmail = findViewById(R.id.et_email)
        inputLayoutPhone = findViewById(R.id.input_layout_phone)
        etPhone = findViewById(R.id.et_phone)
        inputLayoutPassword = findViewById(R.id.input_layout_password)
        etPassword = findViewById(R.id.et_password)
        inputLayoutConfirmPassword = findViewById(R.id.input_layout_confirm_password)
        etConfirmPassword = findViewById(R.id.et_confirm_password)
        btnRegister = findViewById(R.id.btn_register)
        progressRegister = findViewById(R.id.progress_register)
        txtLogin = findViewById(R.id.txt_login)

        setupListeners()
    }

    private fun setupListeners() {
        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (validateInput(name, email, phone, password, confirmPassword)) {
                showLoading(true)
                registerKeLaravel(name, email, phone, password, confirmPassword)
            }
        }

        txtLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun validateInput(
        name: String, email: String, phone: String,
        pass: String, confirmPass: String
    ): Boolean {
        var isValid = true

        if (name.isEmpty()) {
            inputLayoutName.error = "Nama tidak boleh kosong"
            isValid = false
        } else if (name.length < 3) {
            inputLayoutName.error = "Nama minimal 3 karakter"
            isValid = false
        } else {
            inputLayoutName.error = null
        }

        if (email.isEmpty()) {
            inputLayoutEmail.error = "Email tidak boleh kosong"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputLayoutEmail.error = "Format email tidak valid"
            isValid = false
        } else {
            inputLayoutEmail.error = null
        }

        if (phone.isEmpty()) {
            inputLayoutPhone.error = "No. Telepon tidak boleh kosong"
            isValid = false
        } else if (phone.length < 10 || !phone.all { it.isDigit() }) {
            inputLayoutPhone.error = "No. Telepon tidak valid (minimal 10 angka)"
            isValid = false
        } else {
            inputLayoutPhone.error = null
        }

        if (pass.isEmpty()) {
            inputLayoutPassword.error = "Password tidak boleh kosong"
            isValid = false
        } else if (pass.length < 8) {
            inputLayoutPassword.error = "Password minimal 8 karakter"
            isValid = false
        } else {
            inputLayoutPassword.error = null
        }

        if (confirmPass.isEmpty()) {
            inputLayoutConfirmPassword.error = "Konfirmasi password tidak boleh kosong"
            isValid = false
        } else if (pass != confirmPass) {
            inputLayoutConfirmPassword.error = "Password tidak cocok"
            isValid = false
        } else {
            inputLayoutConfirmPassword.error = null
        }

        return isValid
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            btnRegister.text = ""
            btnRegister.isEnabled = false
            progressRegister.visibility = View.VISIBLE
        } else {
            btnRegister.text = "DAFTAR SEKARANG"
            btnRegister.isEnabled = true
            progressRegister.visibility = View.GONE
        }
    }

    private fun registerKeLaravel(
        name: String, email: String, phone: String,
        pass: String, confirmPass: String
    ) {
        // full_name sesuai kolom di database Laravel
        val request = RegisterRequest(
            full_name = name,
            email = email,
            phone = phone,
            password = pass,
            password_confirmation = confirmPass
        )

        ApiClient.instance.register(request).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    Toast.makeText(this@RegisterActivity, "Registrasi Berhasil! Silakan login.", Toast.LENGTH_LONG).show()
                    val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.message()
                    Toast.makeText(this@RegisterActivity, "Gagal: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                showLoading(false)
                Toast.makeText(this@RegisterActivity, "Error koneksi: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
