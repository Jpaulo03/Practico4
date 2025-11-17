package com.example.practico4

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.practico4.ui.LoginScreen
import com.example.practico4.ui.MapScreen
import com.example.practico4.ui.RouteListScreen
import com.example.practico4.ui.theme.Practico4Theme

object Destinations {
    const val LOGIN_ROUTE = "login"
    const val ROUTE_LIST_ROUTE = "routeList"
    const val MAP_ROUTE = "map/{routeId}/{routeName}"
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sharedPrefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val startDestination = if (sharedPrefs.getString("username", null) != null) {
            Destinations.ROUTE_LIST_ROUTE
        } else {
            Destinations.LOGIN_ROUTE
        }

        setContent {
            Practico4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(Modifier.padding(innerPadding)) {
                        AppNavigation(startDestination = startDestination)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation(startDestination: String) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE) }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Destinations.LOGIN_ROUTE) {
            LoginScreen(
                onLoginSuccess = { username ->
                    with(sharedPrefs.edit()) {
                        putString("username", username)
                        apply()
                    }
                    navController.navigate(Destinations.ROUTE_LIST_ROUTE) {
                        popUpTo(Destinations.LOGIN_ROUTE) { inclusive = true }
                    }
                }
            )
        }

        composable(Destinations.ROUTE_LIST_ROUTE) {
            val username = sharedPrefs.getString("username", null) ?: return@composable

            RouteListScreen(
                username = username,
                onRouteSelected = { routeId, routeName ->
                    navController.navigate("map/$routeId/$routeName")
                },
                onLogout = {
                    with(sharedPrefs.edit()) {
                        remove("username")
                        apply()
                    }
                    navController.navigate(Destinations.LOGIN_ROUTE) {
                        popUpTo(Destinations.ROUTE_LIST_ROUTE) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Destinations.MAP_ROUTE,
            arguments = listOf(
                navArgument("routeId") { type = NavType.IntType },
                navArgument("routeName") { type = NavType.StringType } // Añadir el String type
            )
        ) { backStackEntry ->
            val routeId = backStackEntry.arguments?.getInt("routeId")
            val routeName = backStackEntry.arguments?.getString("routeName")

            if (routeId != null && routeName != null) {
                if (routeId > 0) {
                    MapScreen(routeId = routeId, routeName = routeName)
                } else {
                    Text("Error: ID de ruta no válido.")
                }
            } else {
                Text("Error en los argumentos de navegación.")
            }
        }
    }
}