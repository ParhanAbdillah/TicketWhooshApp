package com.han.whoosh.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast
import android.content.Context
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.AuthResponse
import com.han.whoosh.data.model.LoginRequest
import com.han.whoosh.MainActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.han.whoosh.R

class LoginActivity : AppCompatActivity() {

    private lateinit var inputLayoutEmail: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var inputLayoutPassword: TextInputLayout
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var progressLogin: ProgressBar
    private lateinit var txtRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize Views
        inputLayoutEmail = findViewById(R.id.input_layout_email)
        etEmail = findViewById(R.id.et_email)
        inputLayoutPassword = findViewById(R.id.input_layout_password)
        etPassword = findViewById(R.id.et_password)
        btnLogin = findViewById(R.id.btn_login)
        progressLogin = findViewById(R.id.progress_login)
        txtRegister = findViewById(R.id.txt_register)

        setupListeners()
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (validateInput(email, password)) {
                showLoading(true)
                loginKeLaravel(email, password)
            }
        }

        txtRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun validateInput(email: String, pass: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            inputLayoutEmail.error = "Email tidak boleh kosong"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputLayoutEmail.error = "Format email tidak valid"
            isValid = false
        } else {
            inputLayoutEmail.error = null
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

        return isValid
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            btnLogin.text = ""
            btnLogin.isEnabled = false
            progressLogin.visibility = View.VISIBLE
        } else {
            btnLogin.text = "LOGIN"
            btnLogin.isEnabled = true
            progressLogin.visibility = View.GONE
        }
    }

    private fun loginKeLaravel(email: String, pass: String) {
        val request = LoginRequest(email, pass)
        ApiClient.instance.login(request).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    if (authResponse.token != null) {
                        // Simpan token ke SharedPreferences
                        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
                        with (sharedPref.edit()) {
                            putString("access_token", authResponse.token)
                            apply()
                        }
                        
                        Toast.makeText(this@LoginActivity, "Login Berhasil", Toast.LENGTH_SHORT).show()
                        
                        // Pindah ke MainActivity
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    if (response.code() == 401) {
                        inputLayoutPassword.error = "Email atau Password salah"
                        inputLayoutEmail.error = "Email atau Password salah"
                        Toast.makeText(this@LoginActivity, "Email atau Password salah!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@LoginActivity, "Login Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                showLoading(false)
                Toast.makeText(this@LoginActivity, "Error: Koneksi Terputus", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
