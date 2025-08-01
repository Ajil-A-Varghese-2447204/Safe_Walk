package com.example.ete_3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ete_3.R
import com.example.ete_3.models.Alert
import java.text.SimpleDateFormat
import java.util.*

class AlertsAdapter : RecyclerView.Adapter<AlertsAdapter.AlertViewHolder>() {
    private var alerts: List<Alert> = listOf()

    fun updateAlerts(newAlerts: List<Alert>) {
        alerts = newAlerts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alert, parent, false)
        return AlertViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        holder.bind(alerts[position])
    }

    override fun getItemCount(): Int = alerts.size

    class AlertViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.alertTitle)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.alertDescription)
        private val timestampTextView: TextView = itemView.findViewById(R.id.alertTimestamp)
        private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

        fun bind(alert: Alert) {
            titleTextView.text = alert.title
            descriptionTextView.text = alert.description
            timestampTextView.text = dateFormat.format(Date(alert.timestamp))
        }
    }
}
