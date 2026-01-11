package com.example.bacanow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        val popularBooksContainer = view.findViewById<LinearLayout>(R.id.ll_popular_books_container)
        val featuredBookCard = view.findViewById<CardView>(R.id.cv_featured)
        val featuredCover = view.findViewById<ImageView>(R.id.iv_featured_cover)

        viewLifecycleOwner.lifecycleScope.launch {
            db.bookDao().getAllBooks().collectLatest { bookList ->
                popularBooksContainer.removeAllViews()

                if (bookList.isNotEmpty()) {
                    bookList.take(3).forEach { book ->
                        val bookItemView = LayoutInflater.from(context).inflate(R.layout.item_book_dashboard, popularBooksContainer, false)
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
                    val emptyView = TextView(context)
                    emptyView.text = getString(R.string.add_first_book)
                    popularBooksContainer.addView(emptyView)
                }
            }
        }

        // Listener untuk kategori Chip
        view.findViewById<Chip>(R.id.chip_recent).setOnClickListener {
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.navigation_books
        }

        view.findViewById<Chip>(R.id.chip_new).setOnClickListener {
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.navigation_add
        }
    }

    private fun navigateToDetail(book: Book) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, DetailBookFragment.newInstance(book))
            .addToBackStack(null)
            .commit()
    }
}