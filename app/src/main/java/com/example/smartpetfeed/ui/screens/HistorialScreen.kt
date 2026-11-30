package com.example.smartpetfeed.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smartpetfeed.ui.theme.*
import com.example.smartpetfeed.ui.viewmodels.PetViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(navController: NavController, viewModel: PetViewModel) {
    val historial by viewModel.historial.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Historial", color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface),
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) { Text("Volver", color = NeonCyan) }
                },
                actions = {
                    // AQUÍ ESTÁ EL NUEVO BOTÓN PARA BORRAR TODO EL HISTORIAL
                    IconButton(onClick = { viewModel.borrarHistorial() }) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Borrar Historial",
                            tint = Color.Red
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            items(historial) { registro ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(dateFormat.format(Date(registro.fechaHora)), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("${registro.gramos}g", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = registro.origen,
                                color = if (registro.origen == "MANUAL") NeonCyan else NeonGreen,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = registro.estado,
                                color = if (registro.estado == "EXITOSO") TextSecondary else Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}