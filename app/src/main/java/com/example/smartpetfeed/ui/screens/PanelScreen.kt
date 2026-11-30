package com.example.smartpetfeed.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.smartpetfeed.ui.theme.*
import com.example.smartpetfeed.ui.viewmodels.PetViewModel
import androidx.compose.ui.graphics.SolidColor

@Composable
fun PanelScreen(navController: NavController, viewModel: PetViewModel) {
    val estado by viewModel.estadoDispositivo.collectAsState()
    val nivel = estado?.nivelPorcentaje ?: 100
    val isLoading by viewModel.isLoading.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var gramosSeleccionados by remember { mutableStateOf(30) }

    LaunchedEffect(Unit) {
        viewModel.uiMessage.collect { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkBackground,
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().background(DarkSurface).padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NavItem("Inicio", Icons.Default.Home, true) { }
                NavItem("Horarios", Icons.Default.Schedule, false) { navController.navigate("programacion") }
                NavItem("Historial", Icons.Default.History, false) { navController.navigate("historial") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior con botón de reinicio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.size(48.dp)) // Espacio fantasma para centrar el título

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MODO SIMULACIÓN: sin hardware",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "SmartPet Feed",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // BOTÓN DE REINICIO
                IconButton(
                    onClick = { viewModel.reiniciarComida() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SurfaceVariant)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = NeonCyan)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Indicador Circular
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = SurfaceVariant, startAngle = 135f, sweepAngle = 270f,
                        useCenter = false, style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(NeonCyan, NeonPurple, NeonCyan)),
                        startAngle = 135f, sweepAngle = (nivel / 100f) * 270f,
                        useCenter = false, style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$nivel%", color = TextPrimary, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                    Text("Nivel del\ndepósito", color = TextSecondary, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(SurfaceVariant).border(2.dp, NeonCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Pets, contentDescription = "Pet", tint = NeonCyan, modifier = Modifier.size(40.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(DarkSurface).padding(20.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf(15, 30, 50).forEach { gramos ->
                        val isSelected = gramosSeleccionados == gramos
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else SurfaceVariant)
                                .border(1.dp, if (isSelected) NeonCyan else Color.Transparent, RoundedCornerShape(16.dp))
                                .clickable { gramosSeleccionados = gramos }
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text("${gramos}g", color = if (isSelected) NeonCyan else TextSecondary, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // BOTÓN DISPENSAR
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (isLoading) SolidColor(SurfaceVariant)
                            else Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))
                        )
                        .clickable(enabled = !isLoading) { viewModel.dispensarManual(gramosSeleccionados) },
                    contentAlignment = Alignment.Center
                    ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Dispensar ahora", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // BOTÓN SIMULAR (Ahora sí hace algo)
                OutlinedButton(
                    onClick = { viewModel.simularHoraComida() },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceVariant),
                    enabled = !isLoading
                ) {
                    Text("Simular hora de comida", color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Icon(imageVector = icon, contentDescription = label, tint = if (isSelected) NeonCyan else TextSecondary)
        Text(text = label, color = if (isSelected) NeonCyan else TextSecondary, fontSize = 12.sp)
    }
}