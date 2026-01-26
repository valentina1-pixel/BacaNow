package com.example.bacanow

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = AppDatabase.getDatabase(this)
        val sharedPrefs = getSharedPreferences("BacaNowPrefs", Context.MODE_PRIVATE)

        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)

        // Listener untuk tombol Login
        findViewById<Button>(R.id.btn_login).setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                lifecycleScope.launch {
                    val user = db.userDao().getUserByEmail(email)
                    if (user != null && user.password == password) {
                        with(sharedPrefs.edit()) {
                            putInt("LOGGED_IN_USER_ID", user.id)
                            apply()
                        }
                        
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        // --- PERBAIKAN DI SINI: MENAMBAHKAN putExtra ---
                        intent.putExtra("USER_EMAIL", user.email)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, "Email atau password salah.", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Harap isi semua kolom.", Toast.LENGTH_SHORT).show()
            }
        }

        // Listener untuk teks "Sign Up"
        findViewById<TextView>(R.id.tv_signup).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Listener untuk ikon sosial media
        findViewById<ImageView>(R.id.iv_facebook).setOnClickListener {
            openUrl("https://www.facebook.com")
        }
        findViewById<ImageView>(R.id.iv_google).setOnClickListener {
            openUrl("https://www.google.com")
        }
        findViewById<ImageView>(R.id.iv_twitter).setOnClickListener {
            openUrl("https://www.twitter.com")
        }
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse(url)
        startActivity(intent)
    }
}