package com.example.practico4.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practico4.ui.viewmodel.MapViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

class MapViewModelFactory(private val routeId: Int) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MapViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MapViewModel(routeId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    routeId: Int,
    routeName: String
) {
    val factory = remember { MapViewModelFactory(routeId) }
    val viewModel: MapViewModel = viewModel(factory = factory)

    val context = LocalContext.current
    val initialLocation = remember { LatLng(-17.80, -63.16) } // Santa Cruz, Bolivia
    var showDeleteConfirmation by remember { mutableStateOf<Int?>(null) } // ID del punto a eliminar

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialLocation, 12f)
    }

    LaunchedEffect(viewModel.message) {
        viewModel.message?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Ruta: $routeName") })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val centerPosition = cameraPositionState.position.target
                    viewModel.insertLocation(centerPosition)
                }
            ) {
                Icon(Icons.Filled.AddLocationAlt, contentDescription = "Agregar Punto")
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false), // Lo simplificamos
            ) {

                if (viewModel.polylinePoints.isNotEmpty()) {
                    Polyline(points = viewModel.polylinePoints, color = androidx.compose.ui.graphics.Color.Blue, width = 8f)
                }

                viewModel.points.forEachIndexed { index, location ->
                    val latLng = LatLng(location.latitude.toDouble(), location.longitude.toDouble())
                    Marker(
                        state = MarkerState(position = latLng),
                        title = "Punto ${index + 1}",
                        snippet = "Lat: ${location.latitude}, Long: ${location.longitude}",
                        onClick = {
                            location.id?.let { id ->
                                showDeleteConfirmation = id
                            }
                            true
                        }
                    )
                }
            }

            Text(
                text = "⊕",
                fontSize = 40.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }

    showDeleteConfirmation?.let { locationId ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = null },
            title = { Text("Eliminar Punto") },
            text = { Text("¿Estás seguro de que quieres eliminar este punto de la ruta?") },
            confirmButton = {
                Button(onClick = {
                    val pointName = viewModel.points.find { it.id == locationId }?.let { "Punto ${viewModel.points.indexOf(it) + 1}" } ?: "Punto"
                    viewModel.deleteLocation(locationId, pointName)
                    showDeleteConfirmation = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteConfirmation = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}