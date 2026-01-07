package com.example.bacanow

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Navigate to BookListActivity when the Book icon in bottom nav is clicked
        val bottomNav = findViewById<LinearLayout>(R.id.bottom_nav)
        
        // 1. Home (index 0) -> Already here
        
        // 2. Book Icon (index 1) -> BookListActivity
        val btnBookNav = bottomNav.getChildAt(1)
        btnBookNav.setOnClickListener {
            val intent = Intent(this, BookListActivity::class.java)
            startActivity(intent)
        }

        // 3. Add Icon (index 2) -> AddBookActivity
        val btnAddNav = bottomNav.getChildAt(2)
        btnAddNav.setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            startActivity(intent)
        }
        
        // 4. Edit Icon (index 3) -> DetailBookActivity (User request)
        val btnEditNav = bottomNav.getChildAt(3)
        btnEditNav.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        // Featured Book -> DetailBookActivity
        val cvFeatured = findViewById<CardView>(R.id.cv_featured)
        cvFeatured.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        // Popular Now Items -> DetailBookActivity
        val popularItem1 = findViewById<LinearLayout>(R.id.popular_item_1)
        popularItem1.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        val popularItem2 = findViewById<LinearLayout>(R.id.popular_item_2)
        popularItem2.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        val popularItem3 = findViewById<LinearLayout>(R.id.popular_item_3)
        popularItem3.setOnClickListener {
            val intent = Intent(this, DetailBookActivity::class.java)
            startActivity(intent)
        }

        // Recent Book -> BookListActivity
        val tvRecentBook = findViewById<TextView>(R.id.tv_recent_book)
        tvRecentBook.setOnClickListener {
            val intent = Intent(this, BookListActivity::class.java)
            startActivity(intent)
        }
    }
}