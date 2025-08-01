package com.example.ete_3.ui.contacts

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ete_3.R
import com.example.ete_3.adapters.ContactsAdapter
import com.example.ete_3.database.DatabaseHelper
import com.example.ete_3.models.Contact
import com.google.android.gms.location.*
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class ContactsFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ContactsAdapter
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var locationRequest: LocationRequest? = null
    private var currentLocation: Location? = null
    private var isSharing: Boolean = false
    private var userId: Long = 0
    private var currentContact: Contact? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_contacts, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get userId from SharedPreferences
        userId = requireActivity().getSharedPreferences("user_prefs", 0)
            .getLong("user_id", 0)

        dbHelper = DatabaseHelper(requireContext())
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        
        // Initialize location request
        locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 30000 // Update every 30 seconds
            fastestInterval = 15000
        }

        // Initialize location callback
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    currentLocation = location
                    if (isSharing) {
                        shareLocationWithContacts(location)
                    }
                }
            }
        }

        recyclerView = view.findViewById(R.id.recyclerViewContacts)
        recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = ContactsAdapter(
            onEditClick = { contact -> showContactDialog(contact) },
            onDeleteClick = { contact -> deleteContact(contact) },
            onShareLocationClick = { contact -> toggleLocationSharing(contact) }
        )
        recyclerView.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.fabAddContact).setOnClickListener {
            showContactDialog(null)
        }

        loadContacts()
    }

    private fun loadContacts() {
        val contacts = dbHelper.getContacts(userId)
        adapter.updateContacts(contacts)
    }

    private fun toggleLocationSharing(contact: Contact) {
        if (!isSharing) {
            if (checkAndRequestPermissions(contact)) {
                startLocationSharing(contact)
            }
        } else {
            stopLocationSharing()
        }
    }

    private fun checkAndRequestPermissions(contact: Contact): Boolean {
        val permissions = mutableListOf<String>()
        
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.SEND_SMS)
        }

        if (permissions.isNotEmpty()) {
            requestPermissions(
                permissions.toTypedArray(),
                LOCATION_AND_SMS_PERMISSION_REQUEST_CODE
            )
            return false
        }
        return true
    }

    private fun startLocationSharing(contact: Contact) {
        try {
            locationRequest?.let { request ->
                fusedLocationClient.requestLocationUpdates(
                    request,
                    locationCallback,
                    requireActivity().mainLooper
                )
                isSharing = true
                currentContact = contact  // Store the current contact being shared with
                Toast.makeText(context, "Started sharing location with ${contact.name}", Toast.LENGTH_SHORT).show()
            }
        } catch (e: SecurityException) {
            Toast.makeText(context, "Location permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopLocationSharing() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
        isSharing = false
        Toast.makeText(context, "Stopped sharing location", Toast.LENGTH_SHORT).show()
    }

    private fun shareLocationWithContacts(location: Location) {
        val mapLink = "https://www.google.com/maps?q=${location.latitude},${location.longitude}"
        val message = "My current location: $mapLink"
        
        currentContact?.let { contact ->
            try {
                if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.SEND_SMS
                ) == PackageManager.PERMISSION_GRANTED) {
                    val smsManager = android.telephony.SmsManager.getDefault()
                    
                    if (contact.phone.isNotEmpty()) {
                        try {
                            // Format the phone number to remove any spaces or special characters
                            val formattedPhone = contact.phone.replace("[^0-9+]".toRegex(), "")
                            
                            // Split the message if it's too long
                            val parts = smsManager.divideMessage(message)
                            
                            try {
                                if (parts.size > 1) {
                                    smsManager.sendMultipartTextMessage(
                                        formattedPhone,
                                        null,
                                        parts,
                                        null,
                                        null
                                    )
                                } else {
                                    smsManager.sendTextMessage(
                                        formattedPhone,
                                        null,
                                        message,
                                        null,
                                        null
                                    )
                                }
                                Toast.makeText(context, "Location shared with ${contact.name} at $formattedPhone", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "SMS failed: ${e.message} to $formattedPhone", Toast.LENGTH_LONG).show()
                                stopLocationSharing()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Phone number format error: ${e.message}", Toast.LENGTH_LONG).show()
                            stopLocationSharing()
                        }
                    } else {
                        Toast.makeText(context, "Contact ${contact.name} has no phone number", Toast.LENGTH_SHORT).show()
                        stopLocationSharing()
                    }
                } else {
                    requestPermissions(
                        arrayOf(Manifest.permission.SEND_SMS),
                        SMS_PERMISSION_REQUEST_CODE
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error sharing location: ${e.message}", Toast.LENGTH_LONG).show()
                stopLocationSharing()
            }
        } ?: run {
            Toast.makeText(context, "No contact selected for sharing", Toast.LENGTH_SHORT).show()
            stopLocationSharing()
        }
    }

    private fun showContactDialog(contact: Contact?) {
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_add_contact, null)

        val etName = dialogView.findViewById<TextInputEditText>(R.id.etContactName)
        val etPhone = dialogView.findViewById<TextInputEditText>(R.id.etContactPhone)
        val etRelationship = dialogView.findViewById<TextInputEditText>(R.id.etRelationship)

        if (contact != null) {
            etName.setText(contact.name)
            etPhone.setText(contact.phone)
            etRelationship.setText(contact.relationship)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (contact == null) "Add Contact" else "Edit Contact")
            .setView(dialogView)
            .setPositiveButton("Save", null) // We'll set the listener later
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val relationship = etRelationship.text.toString().trim()

                if (name.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (contact == null) {
                    // Add new contact
                    val newContact = Contact(
                        userId = userId,
                        name = name,
                        phone = phone,
                        relationship = relationship.ifEmpty { null }
                    )
                    dbHelper.addContact(newContact)
                } else {
                    // Update existing contact
                    val updatedContact = contact.copy(
                        name = name,
                        phone = phone,
                        relationship = relationship.ifEmpty { null }
                    )
                    dbHelper.addContact(updatedContact)
                }

                loadContacts()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun deleteContact(contact: Contact) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Contact")
            .setMessage("Are you sure you want to delete this contact?")
            .setPositiveButton("Yes") { dialog, _ ->
                dbHelper.addContact(contact.copy(id = -1)) // Soft delete by setting id to -1
                loadContacts()
                dialog.dismiss()
            }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onPause() {
        super.onPause()
        if (isSharing) {
            stopLocationSharing()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            LOCATION_AND_SMS_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && 
                    grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    // Both permissions granted, restart location sharing
                    currentContact?.let { startLocationSharing(it) }
                } else {
                    Toast.makeText(context, "Location and SMS permissions are required for sharing location", Toast.LENGTH_LONG).show()
                    stopLocationSharing()
                }
            }
            SMS_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && 
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // SMS permission granted, try sharing again
                    currentLocation?.let { location ->
                        shareLocationWithContacts(location)
                    }
                } else {
                    Toast.makeText(context, "SMS permission is required for sharing location", Toast.LENGTH_LONG).show()
                    stopLocationSharing()
                }
            }
        }
    }

    companion object {
        private const val LOCATION_AND_SMS_PERMISSION_REQUEST_CODE = 1001
        private const val SMS_PERMISSION_REQUEST_CODE = 1002
    }
}