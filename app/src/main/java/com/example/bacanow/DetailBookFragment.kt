package com.example.bacanow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import kotlinx.coroutines.launch

class DetailBookFragment : Fragment() {

    private var book: Book? = null

    companion object {
        private const val ARG_BOOK = "ARG_BOOK"

        fun newInstance(book: Book): DetailBookFragment {
            val fragment = DetailBookFragment()
            val args = Bundle()
            args.putSerializable(ARG_BOOK, book)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            book = it.getSerializable(ARG_BOOK) as Book?
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_detail_book, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())

        // Find Views
        val ivBookCover = view.findViewById<ImageView>(R.id.iv_book_cover)
        val tvBookTitle = view.findViewById<TextView>(R.id.tv_book_title)
        val tvBookAuthor = view.findViewById<TextView>(R.id.tv_book_author)
        val tvBookDescription = view.findViewById<TextView>(R.id.tv_book_description)

        // Display book details
        book?.let {
            tvBookTitle.text = it.title
            tvBookAuthor.text = it.author
            tvBookDescription.text = it.description

            it.imageUri?.let {
                ivBookCover.setImageURI(android.net.Uri.parse(it))
            } ?: ivBookCover.setImageResource(it.imageResId)
        }

        // Listeners
        view.findViewById<ImageView>(R.id.iv_back).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<Button>(R.id.btn_edit).setOnClickListener {
            book?.let {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, AddBookFragment.newInstance(it))
                    .addToBackStack(null)
                    .commit()
            }
        }

        view.findViewById<Button>(R.id.btn_delete).setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_confirmation_title)
            .setMessage(R.string.delete_confirmation_message)
            .setPositiveButton(R.string.delete_button) { _, _ ->
                deleteBook()
            }
            .setNegativeButton(R.string.cancel_button, null)
            .show()
    }

    private fun deleteBook() {
        book?.let {
            lifecycleScope.launch {
                AppDatabase.getDatabase(requireContext()).bookDao().deleteBook(it)
                Toast.makeText(context, R.string.book_deleted_message, Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
        }
    }
}