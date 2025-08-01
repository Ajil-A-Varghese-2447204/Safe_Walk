package com.example.ete_3.models

data class Contact(
    val id: Long = 0,
    val userId: Long,
    val name: String,
    val phone: String,
    val relationship: String?
)
