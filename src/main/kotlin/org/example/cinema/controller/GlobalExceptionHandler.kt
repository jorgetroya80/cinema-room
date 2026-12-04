package org.example.cinema.controller

import org.example.cinema.dto.ErrorResponse
import org.example.cinema.exception.SeatAlreadyPurchasedException
import org.example.cinema.exception.SeatOutOfBoundsException
import org.example.cinema.exception.WrongPasswordException
import org.example.cinema.exception.WrongTokenException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(
        SeatAlreadyPurchasedException::class,
        SeatOutOfBoundsException::class,
        WrongTokenException::class
    )
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleBadRequest(ex: RuntimeException): ErrorResponse =
        ErrorResponse(ex.message ?: "Bad Request")

    @ExceptionHandler(WrongPasswordException::class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    fun handleUnauthorized(ex: WrongPasswordException): ErrorResponse =
        ErrorResponse(ex.message ?: "Unauthorized")
}
