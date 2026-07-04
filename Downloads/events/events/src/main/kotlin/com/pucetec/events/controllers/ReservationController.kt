package com.pucetec.events.controllers

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.services.ReservationService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/reservations")
class ReservationController(private val service: ReservationService) {

    @PostMapping
    fun create(@RequestBody request: ReservationRequest) = service.createReservation(request)

    @PutMapping("/{id}/cancel")
    fun cancel(@PathVariable id: Long): ResponseEntity<Any> {
        return try {
            ResponseEntity.ok(service.cancelReservation(id))
        } catch (e: Exception) {
            ResponseEntity.badRequest().body("Error: ${e.message}")
        }
    }

    @GetMapping
    fun getAll() = service.getAllReservations()
}