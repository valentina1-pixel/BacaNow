package com.example.bacanow

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import com.example.bacanow.data.Book
import kotlinx.coroutines.launch

class AddBookFragment : Fragment() {

    private var selectedImageUri: Uri? = null
    private var existingBook: Book? = null

    companion object {
        private const val ARG_BOOK = "ARG_BOOK"

        fun newInstance(book: Book? = null): AddBookFragment {
            val fragment = AddBookFragment()
            val args = Bundle()
            book?.let { args.putSerializable(ARG_BOOK, it) }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            existingBook = it.getSerializable(ARG_BOOK) as Book?
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            if (uri != null) {
                try {
                    requireActivity().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                selectedImageUri = uri
                view?.findViewById<ImageView>(R.id.iv_existing_cover)?.setImageURI(uri)
                view?.findViewById<ImageView>(R.id.iv_existing_cover)?.visibility = View.VISIBLE
                view?.findViewById<View>(R.id.v_cover_overlay)?.visibility = View.GONE
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_book, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())

        val tvTitle = view.findViewById<TextView>(R.id.tv_title_fragment)
        val btnSave = view.findViewById<Button>(R.id.btn_save)
        val etJudul = view.findViewById<EditText>(R.id.et_judul)
        val etPenulis = view.findViewById<EditText>(R.id.et_penulis)
        val etDeskripsi = view.findViewById<EditText>(R.id.et_deskripsi)

        existingBook?.let {
            tvTitle.text = getString(R.string.edit_book_title)
            btnSave.text = getString(R.string.update_button)
            etJudul.setText(it.title)
            etPenulis.setText(it.author)
            etDeskripsi.setText(it.description)
            it.imageUri?.let { uriString ->
                view.findViewById<ImageView>(R.id.iv_existing_cover).setImageURI(Uri.parse(uriString))
                view.findViewById<ImageView>(R.id.iv_existing_cover).visibility = View.VISIBLE
            }
        } 

        // Listeners
        view.findViewById<CardView>(R.id.cv_add_cover).setOnClickListener { openGallery() }
        view.findViewById<ImageView>(R.id.iv_back).setOnClickListener { parentFragmentManager.popBackStack() }
        view.findViewById<Button>(R.id.btn_cancel).setOnClickListener { parentFragmentManager.popBackStack() }

        btnSave.setOnClickListener {
            val title = etJudul.text.toString()
            val author = etPenulis.text.toString()
            
            if (title.isNotEmpty() && author.isNotEmpty()) {
                lifecycleScope.launch {
                    val bookToSave = existingBook?.copy(
                        title = title,
                        author = author,
                        description = etDeskripsi.text.toString(),
                        imageUri = selectedImageUri?.toString() ?: existingBook?.imageUri
                    ) ?: Book(
                        title = title,
                        author = author,
                        description = etDeskripsi.text.toString(),
                        imageUri = selectedImageUri?.toString()
                    )

                    if (existingBook != null) {
                        db.bookDao().updateBook(bookToSave)
                        Toast.makeText(context, R.string.book_updated_message, Toast.LENGTH_SHORT).show()
                    } else {
                        db.bookDao().insertBook(bookToSave)
                        Toast.makeText(context, R.string.book_saved_message, Toast.LENGTH_SHORT).show()
                    }
                    parentFragmentManager.popBackStack()
                }
            } else {
                Toast.makeText(context, R.string.fill_fields_message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        pickImageLauncher.launch(intent)
    }
}