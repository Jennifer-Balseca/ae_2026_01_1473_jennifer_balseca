package com.pucetec.exam2.services

import com.pucetec.exam2.entities.Espacio
import com.pucetec.exam2.entities.Ticket
import com.pucetec.exam2.exceptions.*
import com.pucetec.exam2.repositories.EspacioRepository
import com.pucetec.exam2.repositories.TicketRepository
import io.mockk.*
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime
import java.util.*

class ParkingServiceTest {

    @MockK lateinit var espacioRepo: EspacioRepository
    @MockK lateinit var ticketRepo: TicketRepository
    @InjectMockKs lateinit var service: ParkingService

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)
    }

    @Test
    fun `registrarEntrada - Capacidad Maxima`() {
        every { espacioRepo.findAll() } returns List(20) { Espacio(id = "$it", ocupado = true) }
        assertThrows<CapacidadMaximaAlcanzadaException> { service.registrarEntrada("AAA-111", "1") }
    }

    @Test
    fun `registrarEntrada - Espacio No Encontrado`() {
        every { espacioRepo.findAll() } returns emptyList()
        every { espacioRepo.findById("1") } returns Optional.empty()
        assertThrows<EspacioNoEncontradoException> { service.registrarEntrada("AAA-111", "1") }
    }

    @Test
    fun `registrarEntrada - Espacio Ocupado`() {
        every { espacioRepo.findAll() } returns emptyList()
        every { espacioRepo.findById("1") } returns Optional.of(Espacio("1", true))
        assertThrows<EspacioOcupadoException> { service.registrarEntrada("AAA-111", "1") }
    }

    @Test
    fun `registrarEntrada - Exito`() {
        every { espacioRepo.findAll() } returns emptyList()
        val espacio = Espacio("1", false)
        every { espacioRepo.findById("1") } returns Optional.of(espacio)
        every { espacioRepo.save(any()) } returns espacio
        every { ticketRepo.save(any()) } answers { firstArg() }
        val result = service.registrarEntrada("AAA-111", "1")
        assertEquals("AAA-111", result.placa)
    }

    @Test
    fun `registrarSalida - Ticket No Encontrado`() {
        every { ticketRepo.findById(1L) } returns Optional.empty()
        assertThrows<TicketNoEncontradoException> { service.registrarSalida(1L) }
    }

    @Test
    fun `registrarSalida - Ticket Ya Cerrado`() {
        val ticket = Ticket(id = 1L, placa = "AAA-111", espacio = Espacio("1", true), horaSalida = LocalDateTime.now())
        every { ticketRepo.findById(1L) } returns Optional.of(ticket)
        assertThrows<TicketYaCerradoException> { service.registrarSalida(1L) }
    }

    @Test
    fun `registrarSalida - Exito`() {
        val ticket = Ticket(id = 1L, placa = "AAA-111", espacio = Espacio("1", true))
        every { ticketRepo.findById(1L) } returns Optional.of(ticket)
        every { espacioRepo.save(any()) } returns ticket.espacio
        every { ticketRepo.save(any()) } answers { firstArg() }
        val result = service.registrarSalida(1L)
        assertEquals(false, result.espacio.ocupado)
    }
}