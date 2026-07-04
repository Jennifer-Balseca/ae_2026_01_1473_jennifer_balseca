package com.pucetec.events.controllers

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.services.EventService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/events")
class EventController(private val service: EventService) {

    @GetMapping
    fun getAll() = service.getAllEvents()

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long) = service.getEventById(id)

    @PostMapping
    fun create(@RequestBody request: EventRequest) = service.createEvent(request)
}