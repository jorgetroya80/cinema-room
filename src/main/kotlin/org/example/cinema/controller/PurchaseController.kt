package org.example.cinema.controller

import org.example.cinema.dto.PurchaseRequest
import org.example.cinema.model.Seat
import org.example.cinema.service.CinemaService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping

@RestController
class PurchaseController(private val cinemaService: CinemaService) {

    @PostMapping("/purchase")
    fun purchase(@RequestBody request: PurchaseRequest): Seat =
        cinemaService.purchase(request.row, request.column)
}
