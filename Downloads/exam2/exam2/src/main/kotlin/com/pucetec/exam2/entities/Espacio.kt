package com.pucetec.exam2.entities

import jakarta.persistence.Entity
import jakarta.persistence.Id

@Entity
data class Espacio(
    @Id val id: String,
    var ocupado: Boolean = false
)