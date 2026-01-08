package com.example.bacanow

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import kotlinx.coroutines.launch

class AddBookActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private lateinit var ivExistingCover: ImageView
    private lateinit var vCoverOverlay: View

    // Launcher untuk membuka galeri
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val uri = data?.data
            if (uri != null) {
                try {
                    val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    contentResolver.takePersistableUriPermission(uri, takeFlags)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                
                selectedImageUri = uri
                ivExistingCover.setImageURI(uri)
                ivExistingCover.visibility = View.VISIBLE
                vCoverOverlay.visibility = View.VISIBLE // Tampilkan overlay saat gambar dipilih
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_book)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = AppDatabase.getDatabase(this)
        val bottomNav = findViewById<LinearLayout>(R.id.bottom_nav)

        // --- Find Views ---
        val tvTitle = (findViewById<LinearLayout>(R.id.top_bar).getChildAt(1) as TextView)
        val btnSave = findViewById<Button>(R.id.btn_save)
        val cvAddCover = findViewById<CardView>(R.id.cv_add_cover)
        val tvAddCover = findViewById<TextView>(R.id.tv_add_cover)
        val ivCoverIcon = findViewById<ImageView>(R.id.iv_cover_icon)
        
        ivExistingCover = findViewById(R.id.iv_existing_cover)
        vCoverOverlay = findViewById(R.id.v_cover_overlay)
        
        val etJudul = findViewById<EditText>(R.id.et_judul)
        val etPenulis = findViewById<EditText>(R.id.et_penulis)
        val etDeskripsi = findViewById<EditText>(R.id.et_deskripsi)

        // --- Listener Buka Galeri ---
        cvAddCover.setOnClickListener {
            openGallery()
        }

        // --- Check Edit Mode ---
        val isEdit = intent.getBooleanExtra("IS_EDIT", false)
        val bookId = intent.getIntExtra("EDIT_BOOK_ID", -1)

        if (isEdit) {
            tvTitle.text = "Edit Book"
            btnSave.text = "Update"
            tvAddCover.text = "Ganti Cover"
            // --- PERBAIKAN WARNA TEKS JADI PUTIH ---
            tvAddCover.setTextColor(ContextCompat.getColor(this, R.color.white))
            ivCoverIcon.setColorFilter(ContextCompat.getColor(this, R.color.white))
            ivCoverIcon.setImageResource(R.drawable.ic_edit)
            
            val title = intent.getStringExtra("EDIT_BOOK_TITLE")
            val author = intent.getStringExtra("EDIT_BOOK_AUTHOR")
            val desc = intent.getStringExtra("EDIT_BOOK_DESC")
            val imgUriString = intent.getStringExtra("EDIT_BOOK_IMAGE_URI")

            etJudul.setText(title)
            etPenulis.setText(author)
            etDeskripsi.setText(desc)
            
            ivExistingCover.visibility = View.VISIBLE
            vCoverOverlay.visibility = View.VISIBLE // Tampilkan overlay gelap agar teks putih terbaca
            if (imgUriString != null) {
                selectedImageUri = Uri.parse(imgUriString)
                ivExistingCover.setImageURI(selectedImageUri)
            } else {
                ivExistingCover.setImageResource(R.drawable.img_dont_believe)
            }

            (bottomNav.getChildAt(2) as ImageView).setColorFilter(getColor(R.color.gray))
            (bottomNav.getChildAt(3) as ImageView).setColorFilter(getColor(R.color.blue_logo))
        }

        // --- Listeners Lain ---
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }
        findViewById<Button>(R.id.btn_cancel).setOnClickListener { finish() }

        btnSave.setOnClickListener {
            val title = etJudul.text.toString()
            val author = etPenulis.text.toString()
            val desc = etDeskripsi.text.toString()

            if (title.isNotEmpty() && author.isNotEmpty()) {
                lifecycleScope.launch {
                    val uriString = selectedImageUri?.toString()

                    if (isEdit && bookId != -1) {
                        val updatedBook = Book(id = bookId, title = title, author = author, description = desc, imageUri = uriString)
                        db.bookDao().updateBook(updatedBook)
                        Toast.makeText(this@AddBookActivity, "Buku berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    } else {
                        val newBook = Book(title = title, author = author, description = desc, imageUri = uriString)
                        db.bookDao().insertBook(newBook)
                        Toast.makeText(this@AddBookActivity, "Buku berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    }
                    setResult(Activity.RESULT_OK)
                    finish()
                }
            } else {
                Toast.makeText(this, "Judul dan Penulis tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }
}