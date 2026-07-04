package com.pucetec.exam2.entities

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
data class Ticket(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val placa: String,
    val horaEntrada: LocalDateTime = LocalDateTime.now(),
    var horaSalida: LocalDateTime? = null,
    @OneToOne val espacio: Espacio
)