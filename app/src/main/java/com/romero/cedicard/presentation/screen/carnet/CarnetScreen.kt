package com.romero.cedicard.presentation.screen.carnet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romero.cedicard.presentation.common.LoadingScreen

@Composable
fun CarnetScreen(
    modifier: Modifier = Modifier,
    onSalir: () -> Unit = {},
    viewModel: CarnetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        state.isLoading -> LoadingScreen(modifier)

        state.error != null -> Column(
            modifier = modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = state.error ?: "")
            Button(onClick = viewModel::cargarMascotas) {
                Text("Reintentar")
            }
        }

        else -> CarnetContenido(
            mascotas = state.mascotas,
            nombreDueno = state.nombreDueno,
            onSalir = onSalir,
            controles = state.controles,     // datos reales de /registros
            cuidados = state.cuidados,
            sanitarios = state.sanitarios
        )
    }
}