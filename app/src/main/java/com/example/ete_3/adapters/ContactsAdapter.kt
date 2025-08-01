package com.example.ete_3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ete_3.R
import com.example.ete_3.models.Contact

class ContactsAdapter(
    private val onEditClick: (Contact) -> Unit,
    private val onDeleteClick: (Contact) -> Unit,
    private val onShareLocationClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactsAdapter.ContactViewHolder>() {

    private var contacts: List<Contact> = emptyList()

    fun updateContacts(newContacts: List<Contact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.bind(contact)
    }

    override fun getItemCount() = contacts.size

    inner class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvContactName)
        private val tvPhone: TextView = itemView.findViewById(R.id.tvContactPhone)
        private val tvRelationship: TextView = itemView.findViewById(R.id.tvRelationship)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditContact)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteContact)
        private val btnShare: ImageButton = itemView.findViewById(R.id.btnShareLocation)

        fun bind(contact: Contact) {
            tvName.text = contact.name
            tvPhone.text = contact.phone
            tvRelationship.text = contact.relationship ?: ""

            btnEdit.setOnClickListener { onEditClick(contact) }
            btnDelete.setOnClickListener { onDeleteClick(contact) }
            btnShare.setOnClickListener { onShareLocationClick(contact) }
        }
    }
}
