package com.example.ete_3.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ete_3.LoginActivity
import com.example.ete_3.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
        loadSettings()
    }

    private fun setupClickListeners() {
        binding.switchEmergencyAlerts.setOnCheckedChangeListener { _, isChecked ->
            // TODO: Save emergency alerts preference
            Snackbar.make(
                requireView(),
                "Emergency alerts ${if (isChecked) "enabled" else "disabled"}",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        binding.switchLocationUpdates.setOnCheckedChangeListener { _, isChecked ->
            // TODO: Save location updates preference
            Snackbar.make(
                requireView(),
                "Location updates ${if (isChecked) "enabled" else "disabled"}",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        binding.btnChangePassword.setOnClickListener {
            // TODO: Implement change password functionality
            Snackbar.make(requireView(), "Change password coming soon", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    private fun loadSettings() {
        // TODO: Load saved preferences
        binding.switchEmergencyAlerts.isChecked = true
        binding.switchLocationUpdates.isChecked = true
    }

    private fun showLogoutConfirmationDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                logout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun logout() {
        // TODO: Clear user session
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 