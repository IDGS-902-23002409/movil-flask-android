package com.example.biblioteca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.biblioteca.data.model.Libro
import com.example.biblioteca.data.repository.LibroRepository
import com.google.gson.JsonParseException
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Estado de la pantalla principal (listado de libros).
 */
sealed interface LibrosUiState {
    data object Cargando : LibrosUiState
    data class Exito(val libros: List<Libro>) : LibrosUiState
    data class Error(val mensaje: String) : LibrosUiState
}

/**
 * Estado del formulario de edición (carga del libro seleccionado).
 */
sealed interface LibroDetalleUiState {
    data object Cargando : LibroDetalleUiState
    data class Exito(val libro: Libro) : LibroDetalleUiState
    data class Error(val mensaje: String) : LibroDetalleUiState
}

class LibroViewModel(
    private val repository: LibroRepository = LibroRepository()
) : ViewModel() {

    // ---- Estado del listado (HomeScreen) ----
    private val _librosUiState = MutableStateFlow<LibrosUiState>(LibrosUiState.Cargando)
    val librosUiState: StateFlow<LibrosUiState> = _librosUiState.asStateFlow()

    // ---- Estado del detalle (EditScreen) ----
    private val _detalleUiState =
        MutableStateFlow<LibroDetalleUiState>(LibroDetalleUiState.Cargando)
    val detalleUiState: StateFlow<LibroDetalleUiState> = _detalleUiState.asStateFlow()

    // ---- Indicador de carga para POST / PUT / DELETE ----
    private val _procesando = MutableStateFlow(false)
    val procesando: StateFlow<Boolean> = _procesando.asStateFlow()

    // ---- Eventos de un solo disparo para mostrar mensajes en Snackbar ----
    private val _mensajes = MutableSharedFlow<String>()
    val mensajes: SharedFlow<String> = _mensajes.asSharedFlow()

    init {
        cargarLibros()
    }

    // ------------------------------------------------------------------
    // GET /libros
    // ------------------------------------------------------------------
    fun cargarLibros() {
        viewModelScope.launch {
            _librosUiState.value = LibrosUiState.Cargando
            try {
                val libros = repository.obtenerLibros()
                _librosUiState.value = LibrosUiState.Exito(libros)
            } catch (e: Exception) {
                _librosUiState.value = LibrosUiState.Error(mapearError(e))
            }
        }
    }

    // ------------------------------------------------------------------
    // GET /libros/{id} — carga automática de datos en EditScreen
    // ------------------------------------------------------------------
    fun cargarLibro(id: Int) {
        viewModelScope.launch {
            _detalleUiState.value = LibroDetalleUiState.Cargando
            try {
                val libro = repository.obtenerLibro(id)
                _detalleUiState.value = LibroDetalleUiState.Exito(libro)
            } catch (e: Exception) {
                _detalleUiState.value = LibroDetalleUiState.Error(mapearError(e))
            }
        }
    }

    // ------------------------------------------------------------------
    // POST /libros
    // ------------------------------------------------------------------
    fun agregarLibro(libro: Libro, alTerminar: () -> Unit) {
        viewModelScope.launch {
            _procesando.value = true
            try {
                repository.agregarLibro(libro)
                _mensajes.emit("Obra registrada correctamente")
                cargarLibros()
                alTerminar()
            } catch (e: Exception) {
                _mensajes.emit(mapearError(e))
            } finally {
                _procesando.value = false
            }
        }
    }

    // ------------------------------------------------------------------
    // PUT /libros/{id}
    // ------------------------------------------------------------------
    fun modificarLibro(id: Int, libro: Libro, alTerminar: () -> Unit) {
        viewModelScope.launch {
            _procesando.value = true
            try {
                repository.modificarLibro(id, libro)
                _mensajes.emit("Obra modificada correctamente")
                cargarLibros()
                alTerminar()
            } catch (e: Exception) {
                _mensajes.emit(mapearError(e))
            } finally {
                _procesando.value = false
            }
        }
    }

    // ------------------------------------------------------------------
    // DELETE /libros/{id}
    // ------------------------------------------------------------------
    fun eliminarLibro(id: Int) {
        viewModelScope.launch {
            _procesando.value = true
            try {
                repository.eliminarLibro(id)
                _mensajes.emit("Obra eliminada del acervo")
                cargarLibros()
            } catch (e: Exception) {
                _mensajes.emit(mapearError(e))
            } finally {
                _procesando.value = false
            }
        }
    }

    // ------------------------------------------------------------------
    // Mapeo de excepciones a mensajes específicos para el usuario
    // ------------------------------------------------------------------
    private fun mapearError(e: Exception): String = when (e) {
        // Sin conexión a internet (no se resuelve el host / red inalcanzable)
        is UnknownHostException ->
            "No hay conexión a internet. Verifica tu red e intenta de nuevo."

        // El servidor Flask no responde (timeout)
        is SocketTimeoutException ->
            "El servidor no responde (timeout). Verifica que el servidor Flask esté en ejecución."

        // El servidor rechazó la conexión (Flask apagado)
        is ConnectException ->
            "No se pudo conectar con el servidor Flask. Verifica que esté en ejecución."

        // Errores HTTP (400, 404, 500, ...)
        is HttpException -> when (e.code()) {
            500 -> "Error interno del servidor (500). Intenta más tarde."
            404 -> "El recurso solicitado no existe (404)."
            400 -> "Petición inválida (400). Revisa los datos enviados."
            else -> "Error del servidor: código ${e.code()}."
        }

        // Error al parsear el JSON recibido
        is JsonSyntaxException, is JsonParseException ->
            "Error al procesar la respuesta del servidor (JSON inválido)."

        // Cualquier otro error de entrada/salida
        is IOException ->
            "Error de red: ${e.message ?: "desconocido"}."

        else -> "Ocurrió un error inesperado: ${e.message ?: "desconocido"}."
    }
}
