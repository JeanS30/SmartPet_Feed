package com.example.smartpetfeed.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.smartpetfeed.ui.theme.*
import com.example.smartpetfeed.ui.viewmodels.PetViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramacionScreen(navController: NavController, viewModel: PetViewModel) {
    val horarios by viewModel.horarios.collectAsState()
    var horaStr by remember { mutableStateOf("12") }
    var minutoStr by remember { mutableStateOf("00") }
    var gramosStr by remember { mutableStateOf("30") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Estados para el diálogo de confirmación de borrado
    var mostrarDialogoBorrar by remember { mutableStateOf(false) }
    var horarioAEliminar by remember { mutableStateOf<com.example.smartpetfeed.data.local.HorarioEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.uiMessage.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        containerColor = DarkBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Programar Horarios", color = TextPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface),
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) { Text("Volver", color = NeonCyan) }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = horaStr, onValueChange = { if(it.length <= 2) horaStr = it },
                    label = { Text("HH") }, modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = SurfaceVariant)
                )
                OutlinedTextField(
                    value = minutoStr, onValueChange = { if(it.length <= 2) minutoStr = it },
                    label = { Text("MM") }, modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = SurfaceVariant)
                )
                OutlinedTextField(
                    value = gramosStr, onValueChange = { if(it.length <= 3) gramosStr = it },
                    label = { Text("Gramos") }, modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = SurfaceVariant)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val h = horaStr.toIntOrNull() ?: 0
                    val m = minutoStr.toIntOrNull() ?: 0
                    val g = gramosStr.toIntOrNull() ?: 0

                    if (h !in 0..23 || m !in 0..59 || g !in 1..100) {
                        scope.launch { snackbarHostState.showSnackbar("Valores inválidos (Hora 0-23, Min 0-59, Gramos 1-100)") }
                    } else {
                        viewModel.guardarHorario(h, m, g)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text("Agregar Horario", color = DarkBackground, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Horarios Configurados", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                items(horarios) { horario ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(String.format("%02d:%02d", horario.hora, horario.minuto), style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                                Text("${horario.gramos}g", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = horario.activo,
                                    onCheckedChange = { viewModel.toggleHorario(horario) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan)
                                )
                                IconButton(onClick = {
                                    horarioAEliminar = horario
                                    mostrarDialogoBorrar = true
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Diálogo de confirmación
        if (mostrarDialogoBorrar && horarioAEliminar != null) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoBorrar = false },
                title = { Text("Eliminar Horario", color = TextPrimary) },
                text = { Text("¿Estás seguro de que quieres eliminar este horario?", color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = {
                        horarioAEliminar?.let { viewModel.eliminarHorario(it) }
                        mostrarDialogoBorrar = false
                        horarioAEliminar = null
                    }) { Text("Sí, eliminar", color = Color.Red) }
                },
                dismissButton = {
                    TextButton(onClick = {
                        mostrarDialogoBorrar = false
                        horarioAEliminar = null
                    }) { Text("Cancelar", color = NeonCyan) }
                },
                containerColor = DarkSurface
            )
        }
    }
}