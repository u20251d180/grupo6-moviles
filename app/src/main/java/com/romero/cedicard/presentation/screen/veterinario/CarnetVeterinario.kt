package com.romero.cedicard.presentation.screen.veterinario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.romero.cedicard.domain.model.Mascota
import com.romero.cedicard.domain.model.RegistrosMascota
import com.romero.cedicard.presentation.screen.carnet.DialogoQr
import com.romero.cedicard.presentation.screen.carnet.Indicadores
import com.romero.cedicard.presentation.screen.carnet.ProximasFechas
import com.romero.cedicard.presentation.screen.carnet.TarjetaCarnet

/**
 * Carnet de la mascota en vista veterinaria (HU15).
 * Reutiliza las mismas piezas del carnet del dueño.
 */
@Composable
fun CarnetVeterinario(mascota: Mascota, registros: RegistrosMascota, nombreDueno: String) {
    var mostrarQr by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaCarnet(mascota, nombreDueno, onQr = { mostrarQr = true })
        Indicadores(mascota)
        ProximasFechas(mascota, registros.sanitarios)
    }

    if (mostrarQr) {
        DialogoQr(mascota, onCerrar = { mostrarQr = false })
    }
}