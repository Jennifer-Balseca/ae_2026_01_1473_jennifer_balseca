package com.pucetec.events.controllers

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.services.AttendeeService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/attendees")
class AttendeeController(private val service: AttendeeService) {

    @PostMapping
    fun create(@RequestBody request: AttendeeRequest) = service.createAttendee(request)
}