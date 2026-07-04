package com.pucetec.exam2.mappers

import com.pucetec.exam2.dto.*
import com.pucetec.exam2.entities.*

fun Espacio.toDTO() = EspacioDTO(id, ocupado)

fun Ticket.toDTO() = TicketDTO(
    id = id,
    placa = placa,
    espacioId = espacio.id,
    horaEntrada = horaEntrada,
    horaSalida = horaSalida
)
