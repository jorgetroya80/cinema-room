package org.example.cinema.dto

data class StatsResponse(
    val currentIncome: Int,
    val numberOfAvailableSeats: Int,
    val numberOfPurchasedTickets: Int,
)
