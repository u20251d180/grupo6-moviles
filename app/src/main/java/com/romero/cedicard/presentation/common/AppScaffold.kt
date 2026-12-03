package com.romero.cedicard.presentation.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.romero.cedicard.presentation.navigation.RutasNav

@Composable
fun AppScaffold(
    navController: NavHostController,
    onSalir: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val entradaActual by navController.currentBackStackEntryAsState()

    // En el login no se muestra la barra; en las demás pantallas sí, con el rol
    val rol = when (entradaActual?.destination?.route) {
        RutasNav.RECEPCION -> "Recepción"
        RutasNav.VETERINARIO -> "Veterinario"
        RutasNav.CARNET, RutasNav.CAMBIO_CLAVE -> "Dueño"
        else -> null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (rol != null) {
                AppTopBar(rol = rol, onSalir = onSalir)
            }
        }
    ) { innerPadding ->
        content(innerPadding)
    }
}