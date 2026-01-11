package com.example.bacanow

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bacanow.data.AppDatabase
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        val sharedPrefs = requireActivity().getSharedPreferences("BacaNowPrefs", Context.MODE_PRIVATE)
        val loggedInUserId = sharedPrefs.getInt("LOGGED_IN_USER_ID", -1)

        val tvProfileName = view.findViewById<TextView>(R.id.tv_profile_name)
        val tvProfileEmail = view.findViewById<TextView>(R.id.tv_profile_email)
        val tvProfilePhone = view.findViewById<TextView>(R.id.tv_profile_phone)
        val tvProfileDob = view.findViewById<TextView>(R.id.tv_profile_dob)

        if (loggedInUserId != -1) {
            lifecycleScope.launch {
                val user = db.userDao().getUserById(loggedInUserId)
                user?.let {
                    tvProfileName?.text = it.username
                    tvProfileEmail?.text = it.email
                    tvProfilePhone?.text = it.phoneNumber ?: "-"
                    tvProfileDob?.text = it.dateOfBirth ?: "-"
                }
            }
        }

        val toolbar = view.findViewById<Toolbar>(R.id.toolbar)
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<Button>(R.id.btn_logout)?.setOnClickListener {
            with(sharedPrefs.edit()) {
                remove("LOGGED_IN_USER_ID")
                apply()
            }
            val intent = Intent(context, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}