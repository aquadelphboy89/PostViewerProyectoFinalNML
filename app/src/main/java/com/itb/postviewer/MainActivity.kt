package com.itb.postviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.itb.postviewer.navigation.AppNavHost
import com.itb.postviewer.ui.theme.PostViewerTheme
import com.itb.postviewer.viewmodels.PostViewModel
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PostViewerTheme {
                // 1. Obtenemos el NavController, que gestiona la navegación.
                val navController = rememberNavController()

                // 2. Obtenemos la instancia del PostViewModel principal usando Koin.
                val postViewModel: PostViewModel = koinViewModel()

                // 3. Llamamos al AppNavHost, que es el que decide qué pantalla mostrar.
                AppNavHost(
                    postViewModel = postViewModel,
                    navController = navController
                )
            }
        }
    }
}
