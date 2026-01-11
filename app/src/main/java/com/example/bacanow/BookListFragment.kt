package com.example.bacanow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BookListFragment : Fragment() {

    private lateinit var bookAdapter: BookAdapter
    private var allBooks = listOf<Book>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_book_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup Toolbar
        val toolbar = view.findViewById<MaterialToolbar>(R.id.top_bar)
        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Setup RecyclerView
        val recyclerView = view.findViewById<RecyclerView>(R.id.rv_books)
        recyclerView.layoutManager = LinearLayoutManager(context)
        bookAdapter = BookAdapter { book ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DetailBookFragment.newInstance(book))
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = bookAdapter

        // Load data dan setup search
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            db.bookDao().getAllBooks().collectLatest { books ->
                allBooks = books
                bookAdapter.submitList(allBooks)
            }
        }

        // Setup Search
        val searchView = view.findViewById<SearchView>(R.id.search_view)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val filteredList = allBooks.filter {
                    it.title.contains(newText ?: "", ignoreCase = true) || 
                    it.author.contains(newText ?: "", ignoreCase = true)
                }
                bookAdapter.submitList(filteredList)
                return true
            }
        })
    }
}