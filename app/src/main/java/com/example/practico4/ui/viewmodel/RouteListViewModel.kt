package com.example.practico4.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practico4.model.Route
import com.example.practico4.network.RouteRetrofitClient
import kotlinx.coroutines.launch

class RouteListViewModel : ViewModel() {


    var routes by mutableStateOf<List<Route>>(emptyList())
        private set

    var message by mutableStateOf<String?>(null)
        private set

    private var currentUsername: String = ""


    fun loadRoutes(username: String) {
        currentUsername = username
        fetchRoutes()
    }


    private fun fetchRoutes() {
        viewModelScope.launch {
            try {
                val response = RouteRetrofitClient.apiService.getRoutesByUser(currentUsername)

                if (response.isSuccessful && response.body() != null) {
                    routes = response.body() ?: emptyList()
                } else {
                    message = "Error al cargar rutas: ${response.code()}"
                }
            } catch (e: Exception) {
                message = "Fallo de conexión: ${e.message}"
            }
        }
    }


    fun insertRoute(name: String) {
        val newRoute = Route(name = name, username = currentUsername)

        viewModelScope.launch {
            try {
                val response = RouteRetrofitClient.apiService.insertRoute(newRoute)

                if (response.isSuccessful) {
                    message = "Ruta '${name}' creada con éxito."
                    fetchRoutes()
                } else {
                    message = "Error al crear ruta: ${response.code()}"
                }
            } catch (e: Exception) {
                message = "Fallo de conexión al crear: ${e.message}"
            }
        }
    }

    fun deleteRoute(routeId: Int, routeName: String) {
        viewModelScope.launch {
            try {
                val response = RouteRetrofitClient.apiService.deleteRoute(routeId)

                if (response.isSuccessful) {
                    message = "Ruta '${routeName}' eliminada con éxito."
                    fetchRoutes()
                } else {
                    message = "Error al eliminar ruta: ${response.code()}"
                }
            } catch (e: Exception) {
                message = "Fallo de conexión al eliminar: ${e.message}"
            }
        }
    }


    fun clearMessage() {
        message = null
    }
}