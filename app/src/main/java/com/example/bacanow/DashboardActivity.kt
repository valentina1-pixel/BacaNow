package com.example.bacanow

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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

        val db = AppDatabase.getDatabase(this)
        val popularBooksContainer = findViewById<LinearLayout>(R.id.ll_popular_books_container)
        val featuredBookCard = findViewById<CardView>(R.id.cv_featured)
        val featuredCover = findViewById<ImageView>(R.id.iv_featured_cover)

        lifecycleScope.launch {
            db.bookDao().getAllBooks().collectLatest { bookList ->
                popularBooksContainer.removeAllViews()

                if (bookList.isNotEmpty()) {
                    bookList.take(3).forEach { book ->
                        val bookItemView = LayoutInflater.from(this@DashboardActivity).inflate(R.layout.item_book_dashboard, popularBooksContainer, false)
                        val cover = bookItemView.findViewById<ImageView>(R.id.iv_book_cover)
                        val title = bookItemView.findViewById<TextView>(R.id.tv_book_title)
                        val author = bookItemView.findViewById<TextView>(R.id.tv_book_author)

                        title.text = book.title
                        author.text = book.author
                        book.imageUri?.let { cover.setImageURI(android.net.Uri.parse(it)) } ?: cover.setImageResource(book.imageResId)
                        
                        bookItemView.setOnClickListener { navigateToDetail(book) }
                        popularBooksContainer.addView(bookItemView)
                    }

                    val featuredBook = bookList.first()
                    featuredBook.imageUri?.let { featuredCover.setImageURI(android.net.Uri.parse(it)) } ?: featuredCover.setImageResource(featuredBook.imageResId)

                    featuredBookCard.setOnClickListener { navigateToDetail(featuredBook) }
                    featuredBookCard.visibility = View.VISIBLE

                } else {
                    featuredBookCard.visibility = View.GONE
                    val emptyView = TextView(this@DashboardActivity)
                    emptyView.text = "Tambahkan buku pertama Anda!"
                    popularBooksContainer.addView(emptyView)
                }
            }
        }

        // --- Listener Lainnya ---
        val bottomNav = findViewById<LinearLayout>(R.id.bottom_nav)
        bottomNav.getChildAt(1).setOnClickListener { 
            startActivity(Intent(this, BookListActivity::class.java))
        }
        bottomNav.getChildAt(2).setOnClickListener { 
            startActivity(Intent(this, AddBookActivity::class.java))
        }
        // --- PERUBAHAN DI SINI ---
        bottomNav.getChildAt(3).setOnClickListener { // Tombol pensil (Edit)
            val intent = Intent(this, AddBookActivity::class.java)
            intent.putExtra("IS_EDIT", true) // Buka dalam mode Edit
            startActivity(intent)
        }

         findViewById<TextView>(R.id.tv_recent_book).setOnClickListener {
            startActivity(Intent(this, BookListActivity::class.java))
        }
        
        findViewById<TextView>(R.id.tv_new_book).setOnClickListener {
            startActivity(Intent(this, AddBookActivity::class.java))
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