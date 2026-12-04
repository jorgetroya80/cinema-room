package org.example.cinema.controller

import org.example.cinema.dto.SeatsResponse
import org.example.cinema.service.CinemaService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class SeatsController(private val cinemaService: CinemaService) {

    @GetMapping("/seats")
    fun getSeats(): SeatsResponse = SeatsResponse(
        totalRows = cinemaService.totalRows(),
        totalColumns = cinemaService.totalColumns(),
        availableSeats = cinemaService.availableSeats(),
    )
}
