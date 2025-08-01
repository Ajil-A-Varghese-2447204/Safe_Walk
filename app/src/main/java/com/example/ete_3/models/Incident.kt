package com.example.ete_3.models

data class Incident(
    val id: Long = 0,
    val userId: Long,
    val type: String,
    val description: String,
    val timestamp: String,
    val location: String
)
