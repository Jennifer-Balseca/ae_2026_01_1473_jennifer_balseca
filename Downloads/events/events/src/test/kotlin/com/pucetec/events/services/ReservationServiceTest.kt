package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.entities.*
import com.pucetec.events.exceptions.*
import com.pucetec.events.repositories.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class ReservationServiceTest {

    @Mock lateinit var resRepository: ReservationRepository
    @Mock lateinit var attendeeRepository: AttendeeRepository
    @Mock lateinit var eventRepository: EventRepository

    @InjectMocks lateinit var reservationService: ReservationService

    @Test
    fun `createReservation happy path`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 100)
        val request = ReservationRequest(1L, 1L)

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(resRepository.findAll()).thenReturn(emptyList())
        `when`(resRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = reservationService.createReservation(request)

        assertEquals("ACTIVE", result.status)
        assertEquals(99, event.availableTickets)
    }

    @Test
    fun `createReservation throws AttendeeNotFound`() {
        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.empty())
        assertThrows(AttendeeNotFoundException::class.java) {
            reservationService.createReservation(ReservationRequest(1L, 1L))
        }
    }

    @Test
    fun `createReservation throws EventNotFound`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.empty())

        assertThrows(EventNotFoundException::class.java) {
            reservationService.createReservation(ReservationRequest(1L, 1L))
        }
    }

    @Test
    fun `createReservation throws SoldOut`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 0)
        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))

        assertThrows(SoldOutException::class.java) {
            reservationService.createReservation(ReservationRequest(1L, 1L))
        }
    }

    @Test
    fun `createReservation throws LimitExceeded`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 100)

        // Creamos 4 reservas activas para el mismo usuario
        val res = Reservation(1L, attendee, event, "ACTIVE", LocalDateTime.now())

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(resRepository.findAll()).thenReturn(listOf(res, res, res, res))

        assertThrows(ReservationLimitExceededException::class.java) {
            reservationService.createReservation(ReservationRequest(1L, 1L))
        }
    }

    @Test
    fun `cancelReservation happy path`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 99)
        val reservation = Reservation(1L, attendee, event, "ACTIVE", LocalDateTime.now())

        `when`(resRepository.findById(1L)).thenReturn(Optional.of(reservation))
        `when`(resRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = reservationService.cancelReservation(1L)

        assertEquals("CANCELLED", result.status)
        assertEquals(100, event.availableTickets)
    }

    @Test
    fun `cancelReservation throws NotFound`() {
        `when`(resRepository.findById(1L)).thenReturn(Optional.empty())
        assertThrows(ReservationNotFoundException::class.java) { reservationService.cancelReservation(1L) }
    }

    @Test
    fun `cancelReservation throws AlreadyCancelled`() {
        val res = Reservation(1L, mock(), mock(), "CANCELLED", LocalDateTime.now())
        `when`(resRepository.findById(1L)).thenReturn(Optional.of(res))
        assertThrows(ReservationAlreadyCancelledException::class.java) { reservationService.cancelReservation(1L) }
    }

    @Test
    fun `getAllReservations returns list`() {
        `when`(resRepository.findAll()).thenReturn(emptyList())
        val result = reservationService.getAllReservations()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `createReservation allows reservation when under limit`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 100)
        val res = Reservation(1L, attendee, event, "ACTIVE", LocalDateTime.now())

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(resRepository.findAll()).thenReturn(listOf(res, res, res))
        `when`(resRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = reservationService.createReservation(ReservationRequest(1L, 1L))
        assertNotNull(result)
        assertEquals("ACTIVE", result.status)
    }

    @Test
    fun `createReservation ignores cancelled reservations in count`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 100)
        val resActive = Reservation(1L, attendee, event, "ACTIVE", LocalDateTime.now())
        val resCancelled = Reservation(2L, attendee, event, "CANCELLED", LocalDateTime.now())

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(resRepository.findAll()).thenReturn(listOf(resActive, resActive, resActive, resCancelled))
        `when`(resRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = reservationService.createReservation(ReservationRequest(1L, 1L))
        assertNotNull(result)
    }

    @Test
    fun `createReservation counts zero active when all are cancelled`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 100)
        val resCancelled = Reservation(1L, attendee, event, "CANCELLED", LocalDateTime.now())

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        // El count aquí debe dar 0 porque ninguna es "ACTIVE"
        `when`(resRepository.findAll()).thenReturn(listOf(resCancelled, resCancelled))
        `when`(resRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = reservationService.createReservation(ReservationRequest(1L, 1L))
        assertNotNull(result)
        assertEquals("ACTIVE", result.status)
    }

    @Test
    fun `createReservation allows when active count is exactly 2 of 4`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 100)

        val resActive = Reservation(1L, attendee, event, "ACTIVE", LocalDateTime.now())
        val resCancelled = Reservation(2L, attendee, event, "CANCELLED", LocalDateTime.now())

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(resRepository.findAll()).thenReturn(listOf(resActive, resActive, resCancelled, resCancelled))
        `when`(resRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = reservationService.createReservation(ReservationRequest(1L, 1L))
        assertNotNull(result)
        assertEquals("ACTIVE", result.status)
    }

    @Test
    fun `createReservation counts only same attendee`() {
        val attendee = Attendee(1L, "Juan", "juan@test.com")
        val otherAttendee = Attendee(2L, "Otro", "otro@test.com")
        val event = Event(1L, "Concierto", "Quito", 100, 100)

        val resOther = Reservation(1L, otherAttendee, event, "ACTIVE", LocalDateTime.now())

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(attendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(event))
        `when`(resRepository.findAll()).thenReturn(listOf(resOther))
        `when`(resRepository.save(any())).thenAnswer { it.arguments[0] }

        val result = reservationService.createReservation(ReservationRequest(1L, 1L))

        assertNotNull(result)
        assertEquals("ACTIVE", result.status)
    }

}
