package com.example.biblioteca.data.repository

import com.example.biblioteca.data.model.Libro
import com.example.biblioteca.data.remote.LibroApiService
import com.example.biblioteca.data.remote.RetrofitClient

/**
 * Repositorio: capa intermedia entre el ViewModel y la fuente de datos (API REST).
 */
class LibroRepository(
    private val api: LibroApiService = RetrofitClient.api
) {
    suspend fun obtenerLibros(): List<Libro> = api.obtenerLibros()

    suspend fun obtenerLibro(id: Int): Libro = api.obtenerLibro(id)

    suspend fun agregarLibro(libro: Libro): Libro = api.agregarLibro(libro)

    suspend fun modificarLibro(id: Int, libro: Libro): Libro = api.modificarLibro(id, libro)

    suspend fun eliminarLibro(id: Int) = api.eliminarLibro(id)
}
