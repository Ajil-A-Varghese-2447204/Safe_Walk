package com.example.ete_3.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ete_3.R
import com.example.ete_3.adapters.AlertsAdapter
import com.example.ete_3.database.DatabaseHelper
import com.example.ete_3.models.Alert
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.card.MaterialCardView
import java.util.*

class HomeFragment : Fragment() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var alertsAdapter: AlertsAdapter

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                // Precise location granted
                getCurrentLocation()
            }
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                // Only approximate location granted
                getCurrentLocation()
            }
            else -> {
                // No location access granted
                Toast.makeText(context, "Location permission is required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        setupViews(view)
        checkLocationPermission()
        loadUserData()
        setupAlerts(view)
    }

    private fun setupViews(view: View) {
        // Set up click listeners for action buttons
        view.findViewById<MaterialCardView>(R.id.sosButton).setOnClickListener {
            findNavController().navigate(R.id.nav_sos)
        }

        view.findViewById<MaterialCardView>(R.id.shareLocationButton).setOnClickListener {
            shareLocation()
        }

        view.findViewById<MaterialCardView>(R.id.safeRouteButton).setOnClickListener {
            findNavController().navigate(R.id.nav_map)
        }
    }

    private fun loadUserData() {
        val prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userName = prefs.getString("userName", "")
        val welcomeMessage = view?.findViewById<TextView>(R.id.welcomeMessage)
        welcomeMessage?.text = "Hi, $userName! Stay safe."
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getCurrentLocation()
            }
            else -> {
                locationPermissionRequest.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    private fun getCurrentLocation() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val geocoder = Geocoder(requireContext(), Locale.getDefault())
                    try {
                        val addresses = geocoder.getFromLocation(it.latitude, it.longitude, 1)
                        addresses?.firstOrNull()?.let { address ->
                            val addressText = address.getAddressLine(0)
                            view?.findViewById<TextView>(R.id.currentLocation)?.text = addressText
                        }
                    } catch (e: Exception) {
                        view?.findViewById<TextView>(R.id.currentLocation)?.text = 
                            "Lat: ${it.latitude}, Long: ${it.longitude}"
                    }
                }
            }
        } catch (e: SecurityException) {
            Toast.makeText(context, "Location permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareLocation() {
        // TODO: Implement location sharing functionality
        Toast.makeText(context, "Location sharing will be implemented", Toast.LENGTH_SHORT).show()
    }

    private fun setupAlerts(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.alertsRecyclerView)
        alertsAdapter = AlertsAdapter()
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = alertsAdapter
        }

        // For demo purposes, load some sample alerts
        val sampleAlerts = listOf(
            Alert(1, "Safety Tip", "Stay aware of your surroundings", System.currentTimeMillis()),
            Alert(2, "Area Update", "Increased patrol in your area", System.currentTimeMillis() - 3600000),
            Alert(3, "Weather Alert", "Heavy rain expected tonight", System.currentTimeMillis() - 7200000)
        )
        alertsAdapter.updateAlerts(sampleAlerts)
    }
}