package com.pucetec.events.entities

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "reservations")
class Reservation(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne
    @JoinColumn(name = "attendee_id", nullable = false)
    val attendee: Attendee,

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    val event: Event,
    var status: String,
    val createdAt: LocalDateTime
)