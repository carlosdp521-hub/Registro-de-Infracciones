package com.example.carlos_dipiazza_herpm1305_15.model

data class Infraccion(
    val folio: Long,
    val rutInspector: String,
    val local: String,
    val direccion: String,
    val infraccion: String,
    val createdAt: Long
)
