package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.EventNotFoundException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.repositories.EventRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.any
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class EventServiceTest {

    @Mock lateinit var eventRepository: EventRepository
    @InjectMocks lateinit var eventService: EventService

    @Test
    fun `getAllEvents should return list`() {
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 100)
        `when`(eventRepository.findAll()).thenReturn(listOf(event))
        val result = eventService.getAllEvents()
        assertEquals(1, result.size)
    }

    @Test
    fun `getEventById happy path`() {
        val event = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 100)
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        val result = eventService.getEventById(1L)
        assertEquals("Concierto", result.name)
    }

    @Test
    fun `getEventById throws when not found`() {
        `when`(eventRepository.findById(1L)).thenReturn(Optional.empty())
        assertThrows(EventNotFoundException::class.java) { eventService.getEventById(1L) }
    }

    @Test
    fun `createEvent happy path`() {
        val req = EventRequest("Concierto", "Estadio", 100)
        val saved = Event(id = 1L, name = "Concierto", venue = "Estadio", totalTickets = 100, availableTickets = 100)
        `when`(eventRepository.save(any(Event::class.java))).thenReturn(saved)
        val result = eventService.createEvent(req)
        assertEquals(100, result.availableTickets)
    }

    @Test
    fun `createEvent throws BlankFieldException`() {
        val req = EventRequest("", "Estadio", 100)
        assertThrows(BlankFieldException::class.java) { eventService.createEvent(req) }
    }

    @Test
    fun `createEvent throws InvalidCapacityException`() {
        val req = EventRequest("Concierto", "Estadio", 0)
        assertThrows(InvalidCapacityException::class.java) { eventService.createEvent(req) }
    }

    @Test
    fun `createEvent throws BlankFieldException for venue`() {
        val req = EventRequest("Concierto", "", 100) // Venue vacío
        assertThrows(BlankFieldException::class.java) { eventService.createEvent(req) }
    }
}