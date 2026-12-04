package org.example.cinema.service

import org.example.cinema.config.CinemaProperties
import org.example.cinema.model.Seat
import org.springframework.stereotype.Service

@Service
class CinemaService(private val properties: CinemaProperties) {

    private val seats: List<Seat> =
        (1..properties.rows).flatMap { row ->
            (1..properties.columns).map { column ->
                Seat(row, column)
            }
        }

    fun availableSeats(): List<Seat> = seats
    fun totalRows(): Int = properties.rows
    fun totalColumns(): Int = properties.columns
}