package com.example.ete_3.models

data class Notification(
    val id: Long = 0,
    val userId: Long,
    val type: String,
    val timestamp: Long,
    val contactsNotified: String
)
