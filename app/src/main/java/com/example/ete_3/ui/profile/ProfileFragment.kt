package com.example.ete_3.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ete_3.databinding.FragmentProfileBinding
import com.google.android.material.snackbar.Snackbar

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // TODO: Load user profile data
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            // TODO: Implement save functionality
            val name = binding.etFullName.text.toString()
            val email = binding.etEmail.text.toString()
            val phone = binding.etPhone.text.toString()

            if (validateInput(name, email, phone)) {
                saveProfile(name, email, phone)
            }
        }

        binding.profileImage.setOnClickListener {
            // TODO: Implement image selection
            Snackbar.make(requireView(), "Profile image selection coming soon", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun validateInput(name: String, email: String, phone: String): Boolean {
        if (name.isBlank()) {
            binding.tilFullName.error = "Name is required"
            return false
        }
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Valid email is required"
            return false
        }
        if (phone.isBlank()) {
            binding.tilPhone.error = "Phone number is required"
            return false
        }
        return true
    }

    private fun saveProfile(name: String, email: String, phone: String) {
        // TODO: Implement profile saving logic
        Snackbar.make(requireView(), "Profile updated successfully", Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 