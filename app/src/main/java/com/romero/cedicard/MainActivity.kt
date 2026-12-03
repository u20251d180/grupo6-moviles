package com.romero.cedicard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.romero.cedicard.data.session.SesionManager
import com.romero.cedicard.presentation.common.AppScaffold
import com.romero.cedicard.presentation.navigation.AppNavigation
import com.romero.cedicard.presentation.navigation.RutasNav
import com.romero.cedicard.ui.theme.CedicardTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sesion: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CedicardTheme {
                val navController = rememberNavController()

                AppScaffold(
                    navController = navController,
                    onSalir = {
                        sesion.cerrar()
                        navController.navigate(RutasNav.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                ) { innerPadding ->
                    AppNavigation(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}