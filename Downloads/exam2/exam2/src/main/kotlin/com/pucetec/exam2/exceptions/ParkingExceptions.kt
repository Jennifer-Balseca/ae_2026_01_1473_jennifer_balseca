package com.pucetec.exam2.exceptions

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

class EspacioNoEncontradoException : RuntimeException("Espacio no encontrado")

class TicketNoEncontradoException : RuntimeException("Ticket no encontrado")

class EspacioOcupadoException : RuntimeException("El espacio ya está ocupado")

class TicketYaCerradoException : RuntimeException("El ticket ya ha sido cerrado previamente")

class CapacidadMaximaAlcanzadaException : RuntimeException("El estacionamiento ha alcanzado su capacidad máxima")

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(EspacioNoEncontradoException::class, TicketNoEncontradoException::class)
    fun handleNotFound(e: Exception) = ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.message)

    @ExceptionHandler(EspacioOcupadoException::class, TicketYaCerradoException::class)
    fun handleBadRequest(e: Exception) = ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.message)

    @ExceptionHandler(CapacidadMaximaAlcanzadaException::class)
    fun handleCapacityLimit(e: Exception) = ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.message)
}

