package com.romero.cedicard.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.romero.cedicard.domain.model.Mascota

@Composable
fun MascotaItem(mascota: Mascota, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colores.surface),
        border = BorderStroke(1.dp, colores.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = mascota.nombre,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${mascota.especie} • ${mascota.raza}",
                color = colores.onSurfaceVariant
            )
            Text(text = "Sexo: ${mascota.sexo}")
            Text(text = "Nacimiento: ${mascota.fechaNacimiento}")
            Text(
                text = "Peso: " + if (mascota.pesoKg > 0) "${mascota.pesoKg} kg" else "Sin registrar"
            )
            Text(
                text = if (mascota.esterilizado) "Esterilizado" else "No esterilizado",
                color = colores.primary
            )
        }
    }
}