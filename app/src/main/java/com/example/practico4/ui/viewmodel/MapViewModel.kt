package com.example.practico4.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practico4.model.LocationPoint
import com.example.practico4.network.RouteRetrofitClient
import com.example.practico4.remote.DestinationRepository
import com.example.practico4.tools.Tools
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch

class MapViewModel(private val routeId: Int) : ViewModel() {

    var points by mutableStateOf<List<LocationPoint>>(emptyList())
        private set

    var polylinePoints by mutableStateOf<List<LatLng>>(emptyList())
        private set

    var message by mutableStateOf<String?>(null)
        private set

    private val destinationRepository = DestinationRepository()

    init {
        fetchLocations()
    }


    private fun fetchLocations() {
        viewModelScope.launch {
            try {
                val response = RouteRetrofitClient.apiService.getLocationsByRoute(routeId)
                if (response.isSuccessful) {
                    val newPoints = response.body() ?: emptyList()
                    points = newPoints
                    if (newPoints.size >= 2) {
                        drawRoutePath(newPoints)
                    } else {
                        polylinePoints = emptyList()
                    }
                } else {
                    message = "Error al cargar puntos: ${response.code()}"
                }
            } catch (e: Exception) {
                message = "Fallo de conexión: ${e.message}"
            }
        }
    }


    private fun drawRoutePath(locations: List<LocationPoint>) {
        if (locations.size < 2){
            polylinePoints = emptyList()
            message = "Se requieren al menos 2 puntos para dibujar la ruta."
            return
        }

        val origin = LatLng(locations.first().latitude.toDouble(), locations.first().longitude.toDouble())
        val destination = LatLng(locations.last().latitude.toDouble(), locations.last().longitude.toDouble())

        viewModelScope.launch {
            destinationRepository.getDestination(origin, destination).fold(
                onSuccess = { encodedLine ->
                    if (encodedLine.isNotEmpty()) {
                        polylinePoints = Tools.decodePolyline(encodedLine)
                    } else {
                        polylinePoints = emptyList()
                        message = "Error al dibujar ruta: No se encontró camino entre los puntos."
                    }
                },
                onFailure = { error ->
                    message = "Error al dibujar ruta: ${error.message}"
                }
            )
        }
    }


    fun insertLocation(latLng: LatLng) {
        val newLocation = LocationPoint(
            latitude = latLng.latitude.toString(),
            longitude = latLng.longitude.toString(),
            route_id = routeId
        )

        viewModelScope.launch {
            try {
                val response = RouteRetrofitClient.apiService.insertLocation(newLocation)
                if (response.isSuccessful) {
                    message = "Punto agregado con éxito."
                    fetchLocations()
                } else {
                    message = "Error al agregar punto: ${response.code()}"
                }
            } catch (e: Exception) {
                message = "Fallo al agregar punto: ${e.message}"
            }
        }
    }


    fun deleteLocation(locationId: Int, pointName: String) {
        viewModelScope.launch {
            try {
                val response = RouteRetrofitClient.apiService.deleteLocation(locationId)
                if (response.isSuccessful) {
                    message = "Punto '$pointName' eliminado."
                    fetchLocations()
                } else {
                    message = "Error al eliminar punto: ${response.code()}"
                }
            } catch (e: Exception) {
                message = "Fallo al eliminar: ${e.message}"
            }
        }
    }

    fun clearMessage() {
        message = null
    }
}