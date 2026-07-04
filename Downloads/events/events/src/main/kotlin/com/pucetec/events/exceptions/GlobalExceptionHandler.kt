package com.pucetec.events.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    data class ExceptionResponse(val message: String, val source: String)

    @ExceptionHandler(BlankFieldException::class, InvalidCapacityException::class)
    fun handleBadRequest(ex: RuntimeException): ResponseEntity<ExceptionResponse> =
        ResponseEntity(ExceptionResponse(ex.message ?: "Bad Request", "Validation"), HttpStatus.BAD_REQUEST)

    @ExceptionHandler(AttendeeNotFoundException::class, EventNotFoundException::class, ReservationNotFoundException::class)
    fun handleNotFound(ex: RuntimeException): ResponseEntity<ExceptionResponse> =
        ResponseEntity(ExceptionResponse(ex.message ?: "Not Found", "Resource"), HttpStatus.NOT_FOUND)

    @ExceptionHandler(SoldOutException::class, ReservationLimitExceededException::class, ReservationAlreadyCancelledException::class)
    fun handleConflict(ex: RuntimeException): ResponseEntity<ExceptionResponse> =
        ResponseEntity(ExceptionResponse(ex.message ?: "Conflict", "Business Logic"), HttpStatus.CONFLICT)
}