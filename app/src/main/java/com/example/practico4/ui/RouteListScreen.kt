package com.example.practico4.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practico4.model.Route
import com.example.practico4.ui.viewmodel.RouteListViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteListScreen(
    username: String,
    onRouteSelected: (routeId: Int, routeName: String) -> Unit,
    onLogout: () -> Unit,
    viewModel: RouteListViewModel = viewModel()
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var routeToDelete by remember { mutableStateOf<Route?>(null) } // Ruta seleccionada para eliminar

    LaunchedEffect(username) {
        viewModel.loadRoutes(username)
    }

    LaunchedEffect(viewModel.message) {
        viewModel.message?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Rutas - Usuario: $username") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Crear Ruta")
            }
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(8.dp)
        ) {
            items(viewModel.routes, key = { it.id ?: 0 }) { route ->
                RouteItem(
                    route = route,
                    onDeleteClicked = { routeToDelete = route },
                    onItemClicked = {
                        it.id?.let { id ->
                            onRouteSelected(id, it.name)
                        }
                    }
                )
            }
        }
    }

    routeToDelete?.let { route ->
        AlertDialog(
            onDismissRequest = { routeToDelete = null },
            title = { Text("Eliminar Ruta") },
            text = { Text("¿Estás seguro de que quieres eliminar la ruta '${route.name}'?") },
            confirmButton = {
                Button(onClick = {
                    route.id?.let { id -> viewModel.deleteRoute(id, route.name) }
                    routeToDelete = null
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                Button(onClick = { routeToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showCreateDialog) {
        CreateRouteDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name ->
                viewModel.insertRoute(name)
                showCreateDialog = false
            }
        )
    }
}
@Composable
fun RouteItem(
    route: Route,
    onItemClicked: (Route) -> Unit,
    onDeleteClicked: (Route) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onItemClicked(route) }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = route.name,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onDeleteClicked(route) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
            }
        }
    }
}

@Composable
fun CreateRouteDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var routeName by remember { mutableStateOf("") }
    val isButtonEnabled = routeName.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear Nueva Ruta") },
        text = {
            OutlinedTextField(
                value = routeName,
                onValueChange = { routeName = it },
                label = { Text("Nombre de la ruta") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(routeName.trim()) },
                enabled = isButtonEnabled
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}