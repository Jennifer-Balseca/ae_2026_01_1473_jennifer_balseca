package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.repositories.AttendeeRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.any
import org.mockito.junit.jupiter.MockitoExtension

@ExtendWith(MockitoExtension::class)
class AttendeeServiceTest {

    @Mock lateinit var attendeeRepository: AttendeeRepository
    @InjectMocks lateinit var attendeeService: AttendeeService

    @Test
    fun `createAttendee happy path`() {
        val req = AttendeeRequest("Joshua", "joshua@mail.com")
        val saved = Attendee(id = 1L, name = "Joshua", email = "joshua@mail.com")
        `when`(attendeeRepository.save(any(Attendee::class.java))).thenReturn(saved)
        val result = attendeeService.createAttendee(req)
        assertEquals("Joshua", result.name)
    }

    @Test
    fun `createAttendee throws BlankFieldException`() {
        val req = AttendeeRequest("Joshua", "")
        assertThrows(BlankFieldException::class.java) { attendeeService.createAttendee(req) }
    }

    @Test
    fun `createAttendee throws BlankFieldException for email`() {
        val req = AttendeeRequest("", "email@mail.com")
        val req2 = AttendeeRequest("Joshua", "")
        assertThrows(BlankFieldException::class.java) { attendeeService.createAttendee(req2) }
    }

    @Test
    fun `createAttendee throws BlankFieldException when name is blank`() {
        val req = AttendeeRequest("", "email@mail.com")
        assertThrows(BlankFieldException::class.java) { attendeeService.createAttendee(req) }
    }

    @Test
    fun `createAttendee throws BlankFieldException when email is blank`() {
        val req = AttendeeRequest("Joshua", "")
        assertThrows(BlankFieldException::class.java) { attendeeService.createAttendee(req) }
    }

    @Test
    fun `createAttendee throws BlankFieldException when both are blank`() {
        val req = AttendeeRequest("", "")
        assertThrows(BlankFieldException::class.java) { attendeeService.createAttendee(req) }
    }

}