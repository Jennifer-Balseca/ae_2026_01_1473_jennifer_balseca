package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.dto.EventResponse
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.*
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.EventRepository
import org.springframework.stereotype.Service

@Service
class EventService(private val eventRepository: EventRepository) {

    fun createEvent(request: EventRequest): EventResponse {
        if (request.name.isBlank() || request.venue.isBlank()) {
            throw BlankFieldException("El nombre y el lugar son obligatorios")
        }
        if (request.totalTickets < 1) {
            throw InvalidCapacityException("La capacidad debe ser mayor a 0")
        }
        val event = Event(
            name = request.name,
            venue = request.venue,
            totalTickets = request.totalTickets,
            availableTickets = request.totalTickets
        )
        return eventRepository.save(event).toResponse()
    }

    fun getAllEvents(): List<EventResponse> = eventRepository.findAll().map { it.toResponse() }

    fun getEventById(id: Long): EventResponse {
        return eventRepository.findById(id)
            .orElseThrow { EventNotFoundException("Evento no encontrado") }
            .toResponse()
    }
}