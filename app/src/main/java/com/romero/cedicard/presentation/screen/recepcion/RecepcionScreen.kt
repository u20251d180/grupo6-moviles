package com.romero.cedicard.presentation.screen.recepcion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romero.cedicard.presentation.common.InfoCard
import com.romero.cedicard.presentation.screen.recepcion.PasoRecepcion
@Composable
fun RecepcionScreen(
    modifier: Modifier = Modifier,
    viewModel: RecepcionViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (state.paso) {
            PasoRecepcion.BUSCAR -> PasoBuscar(state, viewModel)
            PasoRecepcion.FORMULARIO -> PasoFormulario(state, viewModel)
            PasoRecepcion.EXITO -> PasoExito(state, viewModel)
        }
    }
}

@Composable
private fun PasoBuscar(state: RecepcionUiState, viewModel: RecepcionViewModel) {
    Text(
        text = "Registrar dueño y mascota",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = "Primero busca al dueño por su DNI. Si ya está registrado, solo se agrega la mascota.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    state.errorGeneral?.let { AvisoRecepcion("No se pudo completar la búsqueda", it) }

    Tarjeta {
        Campo(
            etiqueta = "DNI del dueño *",
            valor = state.dni,
            onCambio = viewModel::onDniChange,
            placeholder = "Ej. 45678912",
            error = state.errores["dni"],
            tipo = KeyboardType.Number
        )
        Button(
            onClick = viewModel::onBuscar,
            enabled = !state.isLoading,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text("Buscar dueño", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PasoFormulario(state: RecepcionUiState, viewModel: RecepcionViewModel) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Registrar dueño y mascota",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = viewModel::onNuevoRegistro) {
            Text("Volver")
        }
    }

    state.errorGeneral?.let { AvisoRecepcion("No se pudo completar el registro", it) }

    val dueno = state.duenoExistente
    if (dueno != null) {
        Tarjeta(titulo = "Dueño registrado") {
            Text(text = dueno.nombre, fontWeight = FontWeight.Bold)
            Text(text = "DNI ${dueno.dni}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (dueno.telefono.isNotBlank()) {
                Text(text = "Tel. ${dueno.telefono}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        Tarjeta(titulo = "Datos del dueño") {
            Text(
                text = "DNI ${state.dni} · dueño nuevo",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Campo(
                etiqueta = "Nombre completo *",
                valor = state.nombreDueno,
                onCambio = viewModel::onNombreDuenoChange,
                placeholder = "Ej. Ana Torres",
                error = state.errores["nombreDueno"]
            )
            Campo(
                etiqueta = "Teléfono (WhatsApp) *",
                valor = state.telefono,
                onCambio = viewModel::onTelefonoChange,
                placeholder = "Ej. 992875698",
                error = state.errores["telefono"],
                tipo = KeyboardType.Phone
            )
        }
    }

    Tarjeta(titulo = "Datos de la mascota") {
        Etiqueta("Especie *")
        Selector(listOf("Gato", "Perro"), state.especie, viewModel::onEspecieChange)

        Campo(
            etiqueta = "Nombre de la mascota *",
            valor = state.nombreMascota,
            onCambio = viewModel::onNombreMascotaChange,
            placeholder = "Ej. Luna",
            error = state.errores["nombreMascota"]
        )
        Campo(
            etiqueta = "Edad (años) *",
            valor = state.edad,
            onCambio = viewModel::onEdadChange,
            placeholder = "Ej. 2",
            error = state.errores["edad"],
            tipo = KeyboardType.Number
        )

        Etiqueta("Sexo *")
        Selector(listOf("Hembra", "Macho"), state.sexo, viewModel::onSexoChange)
        state.errores["sexo"]?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Campo(
            etiqueta = "Raza *",
            valor = state.raza,
            onCambio = viewModel::onRazaChange,
            placeholder = "Ej. Siamés",
            error = state.errores["raza"]
        )
    }

    Button(
        onClick = viewModel::onGuardar,
        enabled = !state.isLoading,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
        } else {
            Text("Guardar", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PasoExito(state: RecepcionUiState, viewModel: RecepcionViewModel) {
    val portapapeles = LocalClipboardManager.current
    val credenciales = state.credenciales
    val nombreMascota = state.mascotaRegistrada?.nombre ?: "La mascota"

    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "CEDIVET Hospital · Registro guardado",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (credenciales != null) "Mascota y dueño registrados" else "Mascota registrada",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Text(text = "$nombreMascota quedó registrado en CEDIVET Hospital.")
    }

    if (credenciales != null) {
        Tarjeta(titulo = "Credenciales generadas") {
            InfoCard(titulo = "Usuario", valor = credenciales.dueno.usuario)
            InfoCard(titulo = "Clave temporal (visible una sola vez)", valor = credenciales.claveTemporal)
            Text(
                text = "El dueño deberá cambiar su clave en el primer ingreso.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedButton(
                onClick = {
                    portapapeles.setText(
                        AnnotatedString(
                            "Usuario: ${credenciales.dueno.usuario}\nClave temporal: ${credenciales.claveTemporal}"
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Copiar", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }

    Button(
        onClick = viewModel::onNuevoRegistro,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text("Registrar otro", fontWeight = FontWeight.Bold)
    }
}

// ---------- Componentes de apoyo ----------

@Composable
private fun Tarjeta(titulo: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (titulo != null) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun Etiqueta(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    placeholder: String,
    error: String?,
    tipo: KeyboardType = KeyboardType.Text

) {
    Column {
        Etiqueta(etiqueta)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            placeholder = { Text(placeholder) },
            singleLine = true,
            isError = error != null,
            supportingText = { if (error != null) Text(error) },
            keyboardOptions = KeyboardOptions(keyboardType = tipo),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Selector(
    opciones: List<String>,
    seleccionado: String,
    onSeleccion: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        opciones.forEach { opcion ->
            if (opcion == seleccionado) {
                Button(
                    onClick = { onSeleccion(opcion) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(opcion)
                }
            } else {
                OutlinedButton(
                    onClick = { onSeleccion(opcion) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(opcion, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun AvisoRecepcion(titulo: String, detalle: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = detalle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}