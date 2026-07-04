package com.pucetec.exam2.dto

import java.time.LocalDateTime

data class TicketDTO(
    val id: Long?,
    val placa: String,
    val espacioId: String,
    val horaEntrada: LocalDateTime,
    val horaSalida: LocalDateTime?
)