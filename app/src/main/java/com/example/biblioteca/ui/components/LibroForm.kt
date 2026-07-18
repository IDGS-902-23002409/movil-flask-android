package com.example.biblioteca.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.biblioteca.data.model.Libro

/**
 * Formulario reutilizable para las pantallas de Alta y Edición.
 *
 * Validaciones obligatorias antes de enviar:
 *  - Ningún campo vacío.
 *  - Fecha de edición estrictamente numérico.
 *  - Código de identificación con longitud mínima de 10 caracteres.
 */
@Composable
fun LibroForm(
    libroInicial: Libro? = null,
    textoBoton: String,
    habilitado: Boolean = true,
    onGuardar: (Libro) -> Unit
) {
    var nombreObra by rememberSaveable { mutableStateOf(libroInicial?.nombreObra ?: "") }
    var escritor by rememberSaveable { mutableStateOf(libroInicial?.escritor ?: "") }
    var fechaEdicion by rememberSaveable { mutableStateOf(libroInicial?.fechaEdicion?.toString() ?: "") }
    var codigoIdentificacion by rememberSaveable { mutableStateOf(libroInicial?.codigoIdentificacion ?: "") }

    var errorNombreObra by rememberSaveable { mutableStateOf<String?>(null) }
    var errorEscritor by rememberSaveable { mutableStateOf<String?>(null) }
    var errorFechaEdicion by rememberSaveable { mutableStateOf<String?>(null) }
    var errorCodigoIdentificacion by rememberSaveable { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        cursorColor = MaterialTheme.colorScheme.primary,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary
    )

    fun validar(): Boolean {
        errorNombreObra = if (nombreObra.isBlank()) "El nombre de la obra es obligatorio" else null
        errorEscritor = if (escritor.isBlank()) "El escritor es obligatorio" else null
        errorFechaEdicion = when {
            fechaEdicion.isBlank() -> "La fecha de edición es obligatoria"
            fechaEdicion.toIntOrNull() == null -> "La fecha debe ser un valor numérico"
            else -> null
        }
        errorCodigoIdentificacion = when {
            codigoIdentificacion.isBlank() -> "El código de identificación es obligatorio"
            codigoIdentificacion.trim().length < 10 -> "El código debe tener al menos 10 caracteres"
            else -> null
        }
        return listOf(errorNombreObra, errorEscritor, errorFechaEdicion, errorCodigoIdentificacion).all { it == null }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado decorativo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoStories,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Datos del Ejemplar",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        OutlinedTextField(
            value = nombreObra,
            onValueChange = { nombreObra = it; errorNombreObra = null },
            label = { Text("Nombre de la Obra") },
            leadingIcon = { Icon(Icons.Default.AutoStories, contentDescription = null) },
            isError = errorNombreObra != null,
            supportingText = { errorNombreObra?.let { Text(it) } },
            singleLine = true,
            enabled = habilitado,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = escritor,
            onValueChange = { escritor = it; errorEscritor = null },
            label = { Text("Escritor") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            isError = errorEscritor != null,
            supportingText = { errorEscritor?.let { Text(it) } },
            singleLine = true,
            enabled = habilitado,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = fechaEdicion,
            onValueChange = { fechaEdicion = it; errorFechaEdicion = null },
            label = { Text("Fecha de Edición (año)") },
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
            isError = errorFechaEdicion != null,
            supportingText = { errorFechaEdicion?.let { Text(it) } },
            singleLine = true,
            enabled = habilitado,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = codigoIdentificacion,
            onValueChange = { codigoIdentificacion = it; errorCodigoIdentificacion = null },
            label = { Text("Código de Identificación") },
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
            placeholder = { Text("Mín. 10 caracteres") },
            isError = errorCodigoIdentificacion != null,
            supportingText = { errorCodigoIdentificacion?.let { Text(it) } },
            singleLine = true,
            enabled = habilitado,
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (validar()) {
                    onGuardar(
                        Libro(
                            id = libroInicial?.id ?: 0,
                            nombreObra = nombreObra.trim(),
                            escritor = escritor.trim(),
                            fechaEdicion = fechaEdicion.trim().toInt(),
                            codigoIdentificacion = codigoIdentificacion.trim()
                        )
                    )
                }
            },
            enabled = habilitado,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Icon(
                Icons.Default.Save,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                textoBoton,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
