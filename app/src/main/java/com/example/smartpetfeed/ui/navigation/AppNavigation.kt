package com.example.smartpetfeed.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.smartpetfeed.data.local.AppDatabase
import com.example.smartpetfeed.data.mock.FakeFeederDevice
import com.example.smartpetfeed.data.repository.PetRepository
import com.example.smartpetfeed.ui.screens.HistorialScreen
import com.example.smartpetfeed.ui.screens.PanelScreen
import com.example.smartpetfeed.ui.screens.ProgramacionScreen
import com.example.smartpetfeed.ui.viewmodels.PetViewModel
import com.example.smartpetfeed.ui.viewmodels.PetViewModelFactory
import com.example.smartpetfeed.workers.FeedingWorker
import java.util.concurrent.TimeUnit

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Inyección de dependencias manual
    val db = AppDatabase.getDatabase(context)
    val mockDevice = FakeFeederDevice()
    val repository = PetRepository(db.horarioDao(), db.historialDao(), mockDevice)
    val viewModel: PetViewModel = viewModel(factory = PetViewModelFactory(repository))

    // Configuración del Worker para tareas programadas
    LaunchedEffect(Unit) {
        val workRequest = PeriodicWorkRequestBuilder<FeedingWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "FeedingWorkerCheck",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    NavHost(navController = navController, startDestination = "panel") {
        composable("panel") { PanelScreen(navController, viewModel) }
        composable("programacion") { ProgramacionScreen(navController, viewModel) }
        composable("historial") { HistorialScreen(navController, viewModel) }
    }
}