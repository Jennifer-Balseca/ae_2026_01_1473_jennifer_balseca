package com.pucetec.exam2.services

import com.pucetec.exam2.repositories.EspacioRepository
import com.pucetec.exam2.repositories.TicketRepository
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.*
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ParkingService(
    private val espacioRepo: EspacioRepository,
    private val ticketRepo: TicketRepository
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val capacidadMaxima = 20

    @Transactional
    fun registrarEntrada(placa: String, espacioId: String): Ticket {
        log.info("Registrando entrada para: {}", placa)

        val ocupados = espacioRepo.findAll().count { it.ocupado }
        if (ocupados >= capacidadMaxima) {
            throw CapacidadMaximaAlcanzadaException()
        }

        val espacio = espacioRepo.findById(espacioId).orElseThrow { EspacioNoEncontradoException() }

        if (espacio.ocupado) throw EspacioOcupadoException()

        espacio.ocupado = true
        espacioRepo.save(espacio)

        return ticketRepo.save(Ticket(placa = placa, espacio = espacio))
    }

    @Transactional
    fun registrarSalida(ticketId: Long): Ticket {
        log.info("Registrando salida para ticket: {}", ticketId)
        val ticket = ticketRepo.findById(ticketId).orElseThrow { TicketNoEncontradoException() }

        if (ticket.horaSalida != null) throw TicketYaCerradoException()

        ticket.horaSalida = LocalDateTime.now()
        ticket.espacio.ocupado = false

        espacioRepo.save(ticket.espacio)
        return ticketRepo.save(ticket)
    }
}