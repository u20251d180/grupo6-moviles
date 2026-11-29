package com.romero.cedicard.presentation.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.romero.cedicard.domain.model.Mascota

@Composable
fun MascotaItem(mascota: Mascota, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = mascota.nombre, style = MaterialTheme.typography.titleLarge)
            Text(text = "${mascota.especie} • ${mascota.raza}")
            Text(text = "Sexo: ${mascota.sexo}")
            Text(text = "Nacimiento: ${mascota.fechaNacimiento}")
            Text(text = "Peso: ${mascota.pesoKg} kg")
            Text(text = if (mascota.esterilizado) "Esterilizado" else "No esterilizado")
        }
    }
}