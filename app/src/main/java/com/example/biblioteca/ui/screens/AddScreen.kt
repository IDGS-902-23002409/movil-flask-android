package com.example.biblioteca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.example.biblioteca.ui.components.LibroForm
import com.example.biblioteca.ui.viewmodel.LibroViewModel

// Colores de biblioteca
private val LibraryAmber = Color(0xFF8B6914)
private val LibraryAmberLight = Color(0xFFF5E6C8)
private val LibraryBrown = Color(0xFF5D4037)
private val LibraryBrownLight = Color(0xFFEFEBE9)

/**
 * Pantalla de Alta: formulario validado que envía el POST /libros.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(
    viewModel: LibroViewModel,
    onVolver: () -> Unit
) {
    val procesando by viewModel.procesando.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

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
                            imageVector = Icons.Default.NoteAdd,
                            contentDescription = null,
                            tint = LibraryAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Registrar Nueva Obra",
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
            LibroForm(
                textoBoton = "Registrar en el acervo",
                habilitado = !procesando,
                onGuardar = { libro ->
                    viewModel.agregarLibro(libro) { onVolver() }
                }
            )

            // Indicador de carga centrado mientras se procesa el POST
            if (procesando) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = LibraryAmber
                )
            }
        }
    }
}
