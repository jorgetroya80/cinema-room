package org.example.cinema.controller

import org.example.cinema.dto.ReturnRequest
import org.example.cinema.dto.ReturnResponse
import org.example.cinema.service.CinemaService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class ReturnController(private val cinemaService: CinemaService) {

    @PostMapping("/return")
    fun returnTicket(@RequestBody request: ReturnRequest): ReturnResponse =
        ReturnResponse(cinemaService.returnTicket(request.token))
}
