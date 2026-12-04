package org.example.cinema.dto

import org.example.cinema.model.Seat

data class PurchaseResponse(
    val token: String,
    val ticket: Seat,
)
