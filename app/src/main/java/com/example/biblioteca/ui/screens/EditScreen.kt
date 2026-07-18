package com.example.biblioteca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.biblioteca.ui.components.LibroForm
import com.example.biblioteca.ui.viewmodel.LibroDetalleUiState
import com.example.biblioteca.ui.viewmodel.LibroViewModel

// Colores de biblioteca
private val LibraryAmber = Color(0xFF8B6914)
private val LibraryAmberLight = Color(0xFFF5E6C8)
private val LibraryBrown = Color(0xFF5D4037)
private val LibraryBrownLight = Color(0xFFEFEBE9)

/**
 * Pantalla de Edición: carga automáticamente los datos del libro
 * seleccionado (GET /libros/{id}) y envía las modificaciones (PUT).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    libroId: Int,
    viewModel: LibroViewModel,
    onVolver: () -> Unit
) {
    val detalleState by viewModel.detalleUiState.collectAsState()
    val procesando by viewModel.procesando.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Carga automática de los datos al abrir la pantalla
    LaunchedEffect(libroId) {
        viewModel.cargarLibro(libroId)
    }

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = LibraryAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Modificar Obra",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LibraryAmberLight,
                    titleContentColor = LibraryBrown
                ),
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = LibraryAmber
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = LibraryBrownLight
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LibraryBrownLight)
        ) {
            when (val estado = detalleState) {
                is LibroDetalleUiState.Cargando -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = LibraryAmber)
                    }
                }

                is LibroDetalleUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = estado.mensaje,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.cargarLibro(libroId) }) {
                            Text("Reintentar")
                        }
                    }
                }

                is LibroDetalleUiState.Exito -> {
                    LibroForm(
                        libroInicial = estado.libro,
                        textoBoton = "Guardar cambios",
                        habilitado = !procesando,
                        onGuardar = { libro ->
                            viewModel.modificarLibro(libroId, libro) { onVolver() }
                        }
                    )

                    // Indicador de carga centrado mientras se procesa el PUT
                    if (procesando) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = LibraryAmber
                        )
                    }
                }
            }
        }
    }
}
