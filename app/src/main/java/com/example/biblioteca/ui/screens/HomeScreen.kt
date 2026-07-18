package com.example.biblioteca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biblioteca.data.model.Libro
import com.example.biblioteca.ui.viewmodel.LibroViewModel
import com.example.biblioteca.ui.viewmodel.LibrosUiState

// Paleta de colores cálidos de biblioteca
private val LibraryAmber = Color(0xFF8B6914)
private val LibraryAmberLight = Color(0xFFF5E6C8)
private val LibraryBrown = Color(0xFF5D4037)
private val LibraryBrownLight = Color(0xFFEFEBE9)
private val LibraryGold = Color(0xFFD4A843)
private val LibraryRed = Color(0xFFC62828)
private val LibraryGreen = Color(0xFF2E7D32)

/**
 * Pantalla principal: listado del acervo bibliográfico con diseño de biblioteca clásica.
 * FloatingActionButton para dar de alta y botones de Editar / Eliminar
 * en cada elemento. La eliminación pide confirmación con un AlertDialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: LibroViewModel,
    onAgregarClick: () -> Unit,
    onEditarClick: (Int) -> Unit
) {
    val uiState by viewModel.librosUiState.collectAsState()
    val procesando by viewModel.procesando.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Libro pendiente de eliminar (controla el AlertDialog de confirmación)
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }

    // Mensajes del ViewModel (errores de red, confirmaciones) → Snackbar
    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    // Refresca el listado cada vez que la pantalla vuelve a mostrarse
    LaunchedEffect(Unit) {
        viewModel.cargarLibros()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalLibrary,
                            contentDescription = null,
                            tint = LibraryAmber,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Acervo Bibliográfico",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "Catálogo de obras registradas",
                                style = MaterialTheme.typography.labelSmall,
                                color = LibraryBrown.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LibraryAmberLight,
                    titleContentColor = LibraryBrown
                ),
                actions = {
                    IconButton(onClick = { viewModel.cargarLibros() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = LibraryAmber
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregarClick,
                containerColor = LibraryAmber,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Registrar nueva obra")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = LibraryBrownLight
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val estado = uiState) {
                is LibrosUiState.Cargando -> {
                    // Indicador de carga centrado mientras se consulta la API
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = LibraryAmber)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Consultando el acervo…",
                            color = LibraryBrown.copy(alpha = 0.6f),
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                is LibrosUiState.Error -> {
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
                        Button(onClick = { viewModel.cargarLibros() }) {
                            Text("Reintentar")
                        }
                    }
                }

                is LibrosUiState.Exito -> {
                    if (estado.libros.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = LibraryAmber.copy(alpha = 0.4f),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "El acervo está vacío",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = LibraryBrown
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Presiona + para registrar la primera obra",
                                textAlign = TextAlign.Center,
                                color = LibraryBrown.copy(alpha = 0.6f)
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(estado.libros, key = { it.id }) { libro ->
                                LibroItem(
                                    libro = libro,
                                    onEditar = { onEditarClick(libro.id) },
                                    onEliminar = { libroAEliminar = libro }
                                )
                            }
                        }
                    }
                }
            }

            // Overlay de carga mientras se procesa el DELETE
            if (procesando) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = LibraryAmber
                )
            }
        }
    }

    // Diálogo de confirmación antes de eliminar
    libroAEliminar?.let { libro ->
        AlertDialog(
            onDismissRequest = { libroAEliminar = null },
            icon = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = LibraryRed,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    "Retirar del acervo",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("¿Deseas retirar \"${libro.nombreObra}\" del catálogo? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarLibro(libro.id)
                        libroAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = LibraryRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { libroAEliminar = null }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

/**
 * Tarjeta de obra bibliográfica con diseño estilo ficha de biblioteca.
 */
@Composable
private fun LibroItem(
    libro: Libro,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Barra decorativa superior con gradiente
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(LibraryAmber, LibraryGold, LibraryAmber)
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Ícono de libro estilizado
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LibraryAmberLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = LibraryAmber,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Nombre de la obra
                    Text(
                        text = libro.nombreObra,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LibraryBrown,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Escritor
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = LibraryAmber.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = libro.escritor,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LibraryBrown.copy(alpha = 0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Fecha de edición
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = LibraryAmber.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Edición: ${libro.fechaEdicion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LibraryBrown.copy(alpha = 0.6f)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Código de identificación
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Badge,
                            contentDescription = null,
                            tint = LibraryAmber.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Cód: ${libro.codigoIdentificacion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LibraryBrown.copy(alpha = 0.6f)
                        )
                    }
                }

                // Botones de acción
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onEditar,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = LibraryAmberLight
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = LibraryAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onEliminar,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color(0xFFFDE8E8)
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = LibraryRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
