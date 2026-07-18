package com.example.biblioteca.data.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo de datos que representa un libro tal como lo regresa la API Flask.
 */
data class Libro(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("nombre_obra")
    val nombreObra: String,

    @SerializedName("escritor")
    val escritor: String,

    @SerializedName("fecha_edicion")
    val fechaEdicion: Int,

    @SerializedName("codigo_identificacion")
    val codigoIdentificacion: String
)
