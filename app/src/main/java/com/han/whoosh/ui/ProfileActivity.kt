package com.han.whoosh.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.han.whoosh.MainActivity
import com.han.whoosh.R
import com.han.whoosh.data.api.ApiClient
import com.han.whoosh.data.model.User
import com.han.whoosh.ui.auth.LoginActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfileAvatar: ImageView
    private lateinit var txtProfileName: TextView
    private lateinit var txtProfileEmail: TextView
    private lateinit var menuLogout: CardView
    private lateinit var menuPersonalData: CardView
    private lateinit var menuHelpCenter: CardView
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var loadingLayout: FrameLayout

    // User data for popup
    private var currentUser: User? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            imgProfileAvatar.setImageURI(it)
            // Save to SharedPreferences so it persists
            getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
                .edit()
                .putString("profile_image_uri", it.toString())
                .apply()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        initViews()
        setupBottomNavigation()
        setupClickListeners()
        loadUserProfile()
        loadSavedProfileImage()
    }

    private fun initViews() {
        imgProfileAvatar = findViewById(R.id.img_profile_avatar)
        txtProfileName = findViewById(R.id.txt_profile_name)
        txtProfileEmail = findViewById(R.id.txt_profile_email)
        menuLogout = findViewById(R.id.menu_logout)
        menuPersonalData = findViewById(R.id.menu_personal_data)
        menuHelpCenter = findViewById(R.id.menu_help_center)
        bottomNav = findViewById(R.id.bottom_nav)
        loadingLayout = findViewById(R.id.loading_layout)
    }

    private fun loadSavedProfileImage() {
        val savedUri = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
            .getString("profile_image_uri", null)
        if (savedUri != null) {
            try {
                imgProfileAvatar.setImageURI(Uri.parse(savedUri))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupBottomNavigation() {
        bottomNav.selectedItemId = R.id.nav_profile

        bottomNav.setOnItemSelectedListener { item ->
            val iconView = bottomNav.findViewById<View>(item.itemId)
            iconView?.animate()
                ?.scaleX(1.2f)?.scaleY(1.2f)
                ?.setDuration(100)
                ?.withEndAction {
                    iconView.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }?.start()

            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_ticket -> {
                    startActivity(Intent(this, TicketListActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    })
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    // Already here
                    true
                }
                else -> false
            }
        }
    }

    private fun setupClickListeners() {
        imgProfileAvatar.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Ganti Foto Profil")
                .setMessage("Pilih foto baru dari galeri Anda?")
                .setPositiveButton("Pilih Foto") { _, _ ->
                    pickImageLauncher.launch("image/*")
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        menuLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        menuPersonalData.setOnClickListener {
            showPersonalDataDialog()
        }

        menuHelpCenter.setOnClickListener {
            Toast.makeText(this, "Menghubungi Customer Service Whoosh...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showPersonalDataDialog() {
        if (currentUser == null) {
            Toast.makeText(this, "Data belum termuat sepenuhnya", Toast.LENGTH_SHORT).show()
            return
        }

        val message = """
            Nama Lengkap: ${currentUser?.full_name}
            Email: ${currentUser?.email}
            No. HP: ${currentUser?.phone ?: "Belum diatur"}
            Role: ${currentUser?.role ?: "User"}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Data Pribadi & Kontak")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Keluar Akun")
            .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
            .setPositiveButton("Keluar") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun performLogout() {
        // Clear SharedPreferences
        getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
            .edit().clear().apply()

        Toast.makeText(this, "Berhasil keluar", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finishAffinity()
    }

    private fun loadUserProfile() {
        val sharedPref = getSharedPreferences("WhooshTicketPrefs", Context.MODE_PRIVATE)
        val token = sharedPref.getString("access_token", null)

        if (token == null) {
            performLogout()
            return
        }

        loadingLayout.visibility = View.VISIBLE

        ApiClient.instance.getUser("Bearer $token").enqueue(object : Callback<User> {
            override fun onResponse(call: Call<User>, response: Response<User>) {
                loadingLayout.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    currentUser = user
                    txtProfileName.text = user.full_name
                    txtProfileEmail.text = user.email
                } else if (response.code() == 401) {
                    performLogout()
                } else {
                    txtProfileName.text = "Pengguna"
                    txtProfileEmail.text = "Gagal memuat data"
                }
            }

            override fun onFailure(call: Call<User>, t: Throwable) {
                loadingLayout.visibility = View.GONE
                txtProfileName.text = "Pengguna"
                txtProfileEmail.text = "Koneksi terputus"
            }
        })
    }
}
