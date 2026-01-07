package com.example.bacanow

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class BookListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_book_list)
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

        // Book Item Clicks -> DetailBookActivity
        val bookItem1 = findViewById<LinearLayout>(R.id.book_item_1)
        bookItem1.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        val bookItem2 = findViewById<LinearLayout>(R.id.book_item_2)
        bookItem2.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        val bookItem3 = findViewById<LinearLayout>(R.id.book_item_3)
        bookItem3.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        // Bottom Navigation Logic
        val bottomNav = findViewById<LinearLayout>(R.id.bottom_nav)

        // 1. Home Icon -> DashboardActivity
        bottomNav.getChildAt(0).setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }

        // 2. Book Icon -> Already here, do nothing

        // 3. Add Icon -> AddBookActivity
        bottomNav.getChildAt(2).setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }
    }
}