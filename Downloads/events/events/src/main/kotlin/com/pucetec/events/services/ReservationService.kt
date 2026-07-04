package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Reservation
import com.pucetec.events.exceptions.*
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.*
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class ReservationService(
    private val resRepository: ReservationRepository,
    private val attendeeRepository: AttendeeRepository,
    private val eventRepository: EventRepository
) {

    fun createReservation(request: ReservationRequest): ReservationResponse {
        val attendee = attendeeRepository.findById(request.attendeeId)
            .orElseThrow { AttendeeNotFoundException("Asistente no encontrado") }

        val event = eventRepository.findById(request.eventId)
            .orElseThrow { EventNotFoundException("Evento no encontrado") }

        if (event.availableTickets <= 0) throw SoldOutException("Evento agotado")

        val activeReservations = resRepository.findAll().count {
            it.attendee.id == attendee.id && it.status == "ACTIVE"
        }
        if (activeReservations >= 4) throw ReservationLimitExceededException("Límite de 4 reservas alcanzado")

        event.availableTickets -= 1
        eventRepository.save(event)

        val reservation = Reservation(
            attendee = attendee,
            event = event,
            status = "ACTIVE",
            createdAt = LocalDateTime.now()
        )
        return resRepository.save(reservation).toResponse()
    }

    fun cancelReservation(id: Long): ReservationResponse {
        val reservation = resRepository.findById(id)
            .orElseThrow { ReservationNotFoundException("Reserva no encontrada") }

        if (reservation.status == "CANCELLED") throw ReservationAlreadyCancelledException("Ya fue cancelada")

        reservation.status = "CANCELLED"
        val event = reservation.event
        event.availableTickets += 1

        eventRepository.save(event)
        return resRepository.save(reservation).toResponse()
    }

    fun getAllReservations(): List<ReservationResponse> =
        resRepository.findAll().map { it.toResponse() }


}