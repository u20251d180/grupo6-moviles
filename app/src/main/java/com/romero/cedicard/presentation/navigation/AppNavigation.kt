package com.romero.cedicard.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.romero.cedicard.presentation.screen.cambioclave.CambioClaveScreen
import com.romero.cedicard.presentation.screen.carnet.CarnetScreen
import com.romero.cedicard.presentation.screen.login.LoginScreen
import com.romero.cedicard.presentation.screen.recepcion.RecepcionInicioScreen
import com.romero.cedicard.presentation.screen.recepcion.RecepcionScreen
import com.romero.cedicard.presentation.screen.veterinario.VeterinarioScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = RutasNav.LOGIN,
        modifier = modifier
    ) {
        composable(RutasNav.LOGIN) {
            LoginScreen(
                onIngresar = { destino ->
                    navController.navigate(destino) {
                        popUpTo(RutasNav.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(RutasNav.CAMBIO_CLAVE) {
            CambioClaveScreen(
                onListo = {
                    navController.navigate(RutasNav.CARNET) {
                        popUpTo(RutasNav.CAMBIO_CLAVE) { inclusive = true }
                    }
                }
            )
        }
        composable(RutasNav.RECEPCION) { RecepcionInicioScreen() }
        composable(RutasNav.VETERINARIO) { VeterinarioScreen() }
        composable(RutasNav.CARNET) { CarnetScreen() }
    }
}

@Composable
fun CambioClaveScreen(onListo: () -> Unit) {
    TODO("Not yet implemented")
}