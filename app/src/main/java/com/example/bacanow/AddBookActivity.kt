package com.example.bacanow

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddBookActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_book)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bottomNav = findViewById<LinearLayout>(R.id.bottom_nav)

        // Check if we are in "Edit Mode"
        val isEdit = intent.getBooleanExtra("IS_EDIT", false)

        val topBar = findViewById<LinearLayout>(R.id.top_bar)
        // TextView is the 2nd child of top_bar (ImageView, TextView, View)
        val tvTitle = topBar.getChildAt(1) as TextView
        
        val btnSave = findViewById<Button>(R.id.btn_save)
        val tvAddCover = findViewById<TextView>(R.id.tv_add_cover)
        val ivCoverIcon = findViewById<ImageView>(R.id.iv_cover_icon)
        val ivExistingCover = findViewById<ImageView>(R.id.iv_existing_cover)
        val vCoverOverlay = findViewById<View>(R.id.v_cover_overlay)
        
        val etJudul = findViewById<EditText>(R.id.et_judul)
        val etPenulis = findViewById<EditText>(R.id.et_penulis)
        val etDeskripsi = findViewById<EditText>(R.id.et_deskripsi)

        if (isEdit) {
            tvTitle.text = "Edit Book"
            btnSave.text = "Update"
            tvAddCover.text = "Ganti Cover"
            ivCoverIcon.setImageResource(R.drawable.ic_edit) // Use pencil icon
            
            // Show existing cover with overlay
            ivExistingCover.visibility = View.VISIBLE
            ivExistingCover.setImageResource(R.drawable.img_dont_believe) // Placeholder for example
            vCoverOverlay.visibility = View.VISIBLE
            
            // Pre-fill data
            etJudul.setText("Too Late")
            etPenulis.setText("Colleen Hoover")
            etDeskripsi.setText("The story follows the life...")
            
            // Update Bottom Nav to show "Edit" active
            // Index 2 is Add, Index 3 is Edit
            (bottomNav.getChildAt(2) as ImageView).setColorFilter(getColor(R.color.gray))
            (bottomNav.getChildAt(3) as ImageView).setColorFilter(getColor(R.color.blue_logo))
        }

        // Handle Back Button
        val ivBack = findViewById<ImageView>(R.id.iv_back)
        ivBack.setOnClickListener {
            finish()
        }

        // Handle Cancel Button (Batal)
        val btnCancel = findViewById<Button>(R.id.btn_cancel)
        btnCancel.setOnClickListener {
            finish()
        }

        // Handle Save Button (Simpan/Update)
        btnSave.setOnClickListener {
            if (isEdit) {
                Toast.makeText(this, "Book Updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Book Saved!", Toast.LENGTH_SHORT).show()
            }
            finish()
        }

        // Bottom Navigation Logic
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

        // 3. Add Icon -> Self (Add Mode) - Refresh if needed, or stay
        bottomNav.getChildAt(2).setOnClickListener {
            if (isEdit) {
                // If in edit mode, go to clean add mode?
                // For simplicity, just reload AddBookActivity
                val intent = Intent(this, AddBookActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

        // 4. Edit Icon -> Self (Edit Mode) - or stay
        bottomNav.getChildAt(3).setOnClickListener {
             // Already in Edit mode (via Detail) or want to go to Detail?
             // Since we repurposed this button to mean "Edit Book", clicking it while editing does nothing.
        }
    }
}