package com.example.ete_3.ui.sos

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.telephony.SmsManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.ete_3.R
import com.example.ete_3.database.DatabaseHelper
import com.example.ete_3.models.Contact
import com.example.ete_3.models.Incident
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class SOSFragment : Fragment() {
    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvCurrentLocation: TextView
    private lateinit var spinnerIncidentType: AutoCompleteTextView
    private lateinit var etIncidentDescription: TextInputEditText
    private lateinit var btnSOS: MaterialButton
    private lateinit var btnNotify: MaterialButton
    private var currentLocation: Location? = null
    private var userId: Long = 0
    private lateinit var locationCallback: LocationCallback
    private var locationRequest: LocationRequest? = null
    private var isLocationUpdatesActive = false

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) ||
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                getCurrentLocation()
            }
            else -> {
                Toast.makeText(context, "Location permission is required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val smsPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            currentLocation?.let { sendSOS(it) }
        } else {
            Toast.makeText(context, "SMS permission is required to send alerts", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_sos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get userId from SharedPreferences
        userId = requireActivity().getSharedPreferences("user_prefs", 0)
            .getLong("user_id", 0)

        // Initialize components
        dbHelper = DatabaseHelper(requireContext())
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        tvCurrentLocation = view.findViewById(R.id.tvCurrentLocation)
        spinnerIncidentType = view.findViewById(R.id.spinnerIncidentType)
        etIncidentDescription = view.findViewById(R.id.etIncidentDescription)
        btnSOS = view.findViewById(R.id.btnSOS)
        btnNotify = view.findViewById(R.id.btnNotify)

        // Initialize location request with better settings
        locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 10000 // Update every 10 seconds
            fastestInterval = 5000
            maxWaitTime = 15000 // Maximum time to wait for location update
        }

        // Initialize location callback
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    currentLocation = location
                    updateLocationUI(location)
                }
            }
        }

        // Setup incident type spinner
        val incidentTypes = arrayOf("Medical Emergency", "Safety Threat", "Accident", "Fire", "Other")
        val adapter = ArrayAdapter(requireContext(), R.layout.list_item, incidentTypes)
        spinnerIncidentType.setAdapter(adapter)

        // Setup map
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            map = googleMap
            enableMyLocation()
        }

        // Setup buttons
        btnSOS.setOnClickListener {
            if (currentLocation != null) {
                checkSmsPermission()
            } else {
                checkLocationPermission()
            }
        }

        btnNotify.setOnClickListener {
            reportIncident()
        }

        // Get initial location
        checkLocationPermission()
    }

    private fun enableMyLocation() {
        if (::map.isInitialized) {
            try {
                map.isMyLocationEnabled = true
                map.uiSettings.isMyLocationButtonEnabled = true
            } catch (e: SecurityException) {
                checkLocationPermission()
            }
        }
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

    private fun checkSmsPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED -> {
                currentLocation?.let { sendSOS(it) }
            }
            else -> {
                smsPermissionRequest.launch(Manifest.permission.SEND_SMS)
            }
        }
    }

    private fun getCurrentLocation() {
        try {
            if (!isLocationUpdatesActive) {
                locationRequest?.let { request ->
                    fusedLocationClient.requestLocationUpdates(
                        request,
                        locationCallback,
                        requireActivity().mainLooper
                    )
                    isLocationUpdatesActive = true
                }
            }

            // Get last known location
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    location?.let {
                        currentLocation = it
                        updateLocationUI(it)
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Error getting location: ${e.message}", Toast.LENGTH_SHORT).show()
                }

        } catch (e: SecurityException) {
            Toast.makeText(context, "Location permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateLocationUI(location: Location) {
        try {
            val latLng = LatLng(location.latitude, location.longitude)
            
            // Update map
            if (::map.isInitialized) {
                map.clear()
                map.addMarker(MarkerOptions().position(latLng).title("Current Location"))
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
            }

            // Update location text
            val geocoder = Geocoder(requireContext(), Locale.getDefault())
            try {
                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    val addressText = address.getAddressLine(0) ?: 
                        "${location.latitude}, ${location.longitude}"
                    tvCurrentLocation.text = addressText
                } else {
                    tvCurrentLocation.text = "${location.latitude}, ${location.longitude}"
                }
            } catch (e: Exception) {
                tvCurrentLocation.text = "${location.latitude}, ${location.longitude}"
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error updating location UI: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendSOS(location: Location) {
        val contacts = dbHelper.getContacts(userId)
        if (contacts.isEmpty()) {
            Toast.makeText(context, "No emergency contacts found", Toast.LENGTH_SHORT).show()
            return
        }

        val mapLink = "https://www.google.com/maps?q=${location.latitude},${location.longitude}"
        val message = "EMERGENCY SOS! I need help! My current location: $mapLink"
        
        sendSMSToContacts(contacts, message)
    }

    private fun reportIncident() {
        val incidentType = spinnerIncidentType.text.toString()
        val description = etIncidentDescription.text.toString()

        if (incidentType.isEmpty()) {
            Toast.makeText(context, "Please select incident type", Toast.LENGTH_SHORT).show()
            return
        }

        if (description.isEmpty()) {
            Toast.makeText(context, "Please describe the incident", Toast.LENGTH_SHORT).show()
            return
        }

        if (currentLocation == null) {
            Toast.makeText(context, "Location not available", Toast.LENGTH_SHORT).show()
            return
        }

        val locationStr = "${currentLocation!!.latitude},${currentLocation!!.longitude}"
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            .format(Date())

        val incident = Incident(
            userId = userId,
            type = incidentType,
            description = description,
            location = locationStr,
            timestamp = timestamp
        )

        if (dbHelper.addIncident(incident) > 0) {
            Toast.makeText(context, "Incident reported successfully", Toast.LENGTH_SHORT).show()
            // Clear form
            spinnerIncidentType.text = null
            etIncidentDescription.text = null
            
            // Notify emergency contacts
            val contacts = dbHelper.getContacts(userId)
            val message = "Incident Report: $incidentType\nLocation: https://www.google.com/maps?q=$locationStr"
            sendSMSToContacts(contacts, message)
        } else {
            Toast.makeText(context, "Failed to report incident", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendSMSToContacts(contacts: List<Contact>, message: String) {
        try {
            val smsManager = SmsManager.getDefault()
            var successCount = 0

            contacts.forEach { contact ->
                try {
                    smsManager.sendTextMessage(contact.phone, null, message, null, null)
                    successCount++
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Failed to send SMS to ${contact.name}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            if (successCount > 0) {
                Toast.makeText(
                    context,
                    "Alert sent to $successCount contacts",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to send SMS: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation()
        }
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopLocationUpdates()
    }

    private fun stopLocationUpdates() {
        if (isLocationUpdatesActive) {
            fusedLocationClient.removeLocationUpdates(locationCallback)
            isLocationUpdatesActive = false
        }
    }
}