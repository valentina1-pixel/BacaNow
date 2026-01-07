package com.example.bacanow

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetailBookActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_book)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Handle Back Button
        val ivBack = findViewById<ImageView>(R.id.iv_back)
        ivBack.setOnClickListener {
            finish()
        }

        // Handle Edit Button (Pencil Icon) -> Navigate to Edit (AddBookActivity with Edit Mode)
        val btnEdit = findViewById<Button>(R.id.btn_edit)
        btnEdit.setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            intent.putExtra("IS_EDIT", true)
            startActivity(intent)
        }

        // Handle Delete Button
        val btnDelete = findViewById<Button>(R.id.btn_delete)
        btnDelete.setOnClickListener {
            Toast.makeText(this, "Book Deleted", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Bottom Navigation Logic
        val bottomNav = findViewById<LinearLayout>(R.id.bottom_nav)

        // 1. Home Icon -> DashboardActivity
        bottomNav.getChildAt(0).setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }

        // 2. Book Icon -> BookListActivity
        bottomNav.getChildAt(1).setOnClickListener {
            val intent = Intent(this, BookListActivity::class.java)
            startActivity(intent)
        }

        // 3. Add Icon -> AddBookActivity
        bottomNav.getChildAt(2).setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }

        // 4. Edit Icon (Pencil) -> Just refresh or do nothing
        bottomNav.getChildAt(3).setOnClickListener {
             // Do nothing or refresh
        }
    }
}