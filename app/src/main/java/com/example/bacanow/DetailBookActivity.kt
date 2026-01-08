package com.example.bacanow

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import kotlinx.coroutines.launch

class DetailBookActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TITLE = "EXTRA_TITLE"
        const val EXTRA_AUTHOR = "EXTRA_AUTHOR"
        const val EXTRA_IMAGE_RES_ID = "EXTRA_IMAGE_RES_ID"
        const val EXTRA_IMAGE_URI = "EXTRA_IMAGE_URI"
        const val EXTRA_DESC = "EXTRA_DESC"
        const val EXTRA_BOOK_ID = "EXTRA_BOOK_ID"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_book)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = AppDatabase.getDatabase(this)

        // Ambil data dari Intent
        val title = intent.getStringExtra(EXTRA_TITLE)
        val author = intent.getStringExtra(EXTRA_AUTHOR)
        val imageResId = intent.getIntExtra(EXTRA_IMAGE_RES_ID, 0)
        val imageUriString = intent.getStringExtra(EXTRA_IMAGE_URI)
        val description = intent.getStringExtra(EXTRA_DESC)
        val bookId = intent.getIntExtra(EXTRA_BOOK_ID, -1)

        // Hubungkan ke View
        val ivBookCover = findViewById<ImageView>(R.id.iv_book_cover)
        val tvBookTitle = findViewById<TextView>(R.id.tv_book_title)
        val tvBookAuthor = findViewById<TextView>(R.id.tv_book_author)
        val tvBookDescription = findViewById<TextView>(R.id.tv_book_description)

        // Tampilkan data
        tvBookTitle.text = title
        tvBookAuthor.text = author
        tvBookDescription.text = description

        // Prioritaskan gambar dari galeri (URI), jika tidak ada, baru pakai gambar drawable
        if (imageUriString != null) {
            ivBookCover.setImageURI(Uri.parse(imageUriString))
        } else if (imageResId != 0) {
            ivBookCover.setImageResource(imageResId)
        } else {
            ivBookCover.setImageResource(R.drawable.img_book_1) // Default jika semua kosong
        }

        // Listener Tombol
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }

        findViewById<Button>(R.id.btn_edit).setOnClickListener {
            val intent = Intent(this, AddBookActivity::class.java)
            intent.putExtra("IS_EDIT", true)
            if (bookId != -1) {
                intent.putExtra("EDIT_BOOK_ID", bookId)
                intent.putExtra("EDIT_BOOK_TITLE", title)
                intent.putExtra("EDIT_BOOK_AUTHOR", author)
                intent.putExtra("EDIT_BOOK_DESC", description)
            }
            startActivity(intent)
        }

        findViewById<Button>(R.id.btn_delete).setOnClickListener {
            if (bookId != -1) {
                lifecycleScope.launch {
                    val bookToDelete = Book(id = bookId, title = title ?: "", author = author ?: "", description = description ?: "")
                    db.bookDao().deleteBook(bookToDelete)
                    Toast.makeText(this@DetailBookActivity, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                Toast.makeText(this, "Cannot delete this book", Toast.LENGTH_SHORT).show()
            }
        }
    }
}