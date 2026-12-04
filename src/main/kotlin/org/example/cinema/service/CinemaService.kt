package org.example.cinema.service

import org.example.cinema.config.CinemaProperties
import org.example.cinema.dto.PurchaseResponse
import org.example.cinema.dto.StatsResponse
import org.example.cinema.exception.SeatAlreadyPurchasedException
import org.example.cinema.exception.SeatOutOfBoundsException
import org.example.cinema.exception.WrongPasswordException
import org.example.cinema.exception.WrongTokenException
import org.example.cinema.model.Seat
import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class CinemaService(private val properties: CinemaProperties) {

    private val seats: List<Seat> =
        (1..properties.rows).flatMap { row ->
            (1..properties.columns).map { column ->
                Seat(row, column, priceFor(row))
            }
        }

    private val purchased: MutableSet<Seat> = ConcurrentHashMap.newKeySet()
    private val tickets: MutableMap<String, Seat> = ConcurrentHashMap()


    fun availableSeats(): List<Seat> = seats.filterNot { it in purchased }
    fun totalRows(): Int = properties.rows
    fun totalColumns(): Int = properties.columns

    fun purchase(row: Int, column: Int): PurchaseResponse {
        if (row !in 1..properties.rows || column !in 1..properties.columns) {
            throw SeatOutOfBoundsException()
        }
        val seat = Seat(row, column, priceFor(row))

        if (!purchased.add(seat)) {
            throw SeatAlreadyPurchasedException()
        }
        val token = UUID.randomUUID().toString()
        tickets[token] = seat
        return PurchaseResponse(token, seat)
    }

    fun returnTicket(token: String): Seat {
        val seat = tickets.remove(token) ?: throw WrongTokenException()
        purchased.remove(seat)
        return seat
    }

    fun stats(password: String): StatsResponse {
        if (password != properties.statsPassword) {
            throw WrongPasswordException()
        }
        return StatsResponse(
            currentIncome = purchased.sumOf { it.price },
            numberOfAvailableSeats = seats.size - purchased.size,
            numberOfPurchasedTickets = purchased.size,
        )
    }

    private fun priceFor(row: Int): Int = if (row <= 4) 10 else 8
}