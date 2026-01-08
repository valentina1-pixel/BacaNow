package com.example.bacanow

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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

        val db = AppDatabase.getDatabase(this)
        val bookListContainer = findViewById<LinearLayout>(R.id.ll_book_list_container)

        lifecycleScope.launch {
            db.bookDao().getAllBooks().collectLatest { bookList ->
                bookListContainer.removeAllViews()
                if (bookList.isEmpty()){
                    val emptyView = TextView(this@BookListActivity)
                    emptyView.text = "Belum ada buku di perpustakaan."
                    bookListContainer.addView(emptyView)
                } else {
                    bookList.forEach { book ->
                        val bookItemView = LayoutInflater.from(this@BookListActivity).inflate(R.layout.item_book_list, bookListContainer, false)

                        val cover = bookItemView.findViewById<ImageView>(R.id.iv_item_cover)
                        val title = bookItemView.findViewById<TextView>(R.id.tv_item_title)
                        val author = bookItemView.findViewById<TextView>(R.id.tv_item_author)

                        title.text = book.title
                        author.text = book.author
                        book.imageUri?.let { cover.setImageURI(android.net.Uri.parse(it)) } ?: cover.setImageResource(book.imageResId)

                        bookItemView.setOnClickListener {
                            navigateToDetail(book)
                        }

                        bookListContainer.addView(bookItemView)
                    }
                }
            }
        }

        // --- Listeners ---
        findViewById<ImageView>(R.id.iv_back).setOnClickListener { finish() }
        
        val bottomNav = findViewById<LinearLayout>(R.id.bottom_nav)
        bottomNav.getChildAt(0).setOnClickListener { 
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }
        bottomNav.getChildAt(2).setOnClickListener { 
            startActivity(Intent(this, AddBookActivity::class.java))
        }
        // --- PERUBAHAN DI SINI ---
        bottomNav.getChildAt(3).setOnClickListener { // Tombol pensil (Edit)
            val intent = Intent(this, AddBookActivity::class.java)
            intent.putExtra("IS_EDIT", true) // Buka dalam mode Edit (contoh)
            startActivity(intent)
        }
    }

    private fun navigateToDetail(book: Book) {
        val intent = Intent(this, DetailBookActivity::class.java).apply {
            putExtra(DetailBookActivity.EXTRA_BOOK_ID, book.id)
            putExtra(DetailBookActivity.EXTRA_TITLE, book.title)
            putExtra(DetailBookActivity.EXTRA_AUTHOR, book.author)
            putExtra(DetailBookActivity.EXTRA_DESC, book.description)
            putExtra(DetailBookActivity.EXTRA_IMAGE_URI, book.imageUri)
            putExtra(DetailBookActivity.EXTRA_IMAGE_RES_ID, book.imageResId)
        }
        startActivity(intent)
    }
}