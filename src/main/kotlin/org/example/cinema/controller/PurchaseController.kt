package org.example.cinema.controller

import org.example.cinema.dto.PurchaseRequest
import org.example.cinema.dto.PurchaseResponse
import org.example.cinema.service.CinemaService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class PurchaseController(private val cinemaService: CinemaService) {

    @PostMapping("/purchase")
    fun purchase(@RequestBody request: PurchaseRequest): PurchaseResponse =
        cinemaService.purchase(request.row, request.column)
}
