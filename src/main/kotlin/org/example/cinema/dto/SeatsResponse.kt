package org.example.cinema.dto

import org.example.cinema.model.Seat

data class SeatsResponse(
    val totalRows: Int,
    val totalColumns: Int,
    val availableSeats: List<Seat>,
)
