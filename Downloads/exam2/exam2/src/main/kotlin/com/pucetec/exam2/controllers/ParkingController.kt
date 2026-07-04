package com.pucetec.exam2.controllers

import com.pucetec.exam2.mappers.toDTO
import com.pucetec.exam2.repositories.EspacioRepository
import com.pucetec.exam2.services.ParkingService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/parking")
class ParkingController(
    private val service: ParkingService,
    private val espacioRepo: EspacioRepository
) {
    @GetMapping("/espacios")
    fun listar() = espacioRepo.findAll().map { it.toDTO() }

    @PostMapping("/entrada")
    fun entrada(@RequestParam placa: String, @RequestParam espacioId: String) =
        service.registrarEntrada(placa, espacioId).toDTO()

    @PostMapping("/salida")
    fun salida(@RequestParam ticketId: Long) =
        service.registrarSalida(ticketId).toDTO()
}