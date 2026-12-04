package org.example.cinema.controller

import org.example.cinema.dto.StatsResponse
import org.example.cinema.service.CinemaService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam

@RestController
class StatsController(private val cinemaService: CinemaService) {

    @GetMapping("/stats")
    fun stats(@RequestParam(defaultValue = "") password: String): StatsResponse =
        cinemaService.stats(password)
}
