package org.example.cinema.dto

import org.example.cinema.model.Seat

data class ReturnResponse(
    val returnedTicket: Seat,
)
