package com.agestif.musetalk

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.agestif.musetalk.data.AppSettings
import com.agestif.musetalk.ui.comments.CommentsScreen
import com.agestif.musetalk.ui.comments.CommentsViewModel
import com.agestif.musetalk.ui.room.RoomScreen
import com.agestif.musetalk.ui.room.RoomViewModel
import com.agestif.musetalk.ui.schedule.ScheduleScreen
import com.agestif.musetalk.ui.schedule.ScheduleViewModel
import com.agestif.musetalk.ui.search.SearchScreen
import com.agestif.musetalk.ui.settings.SettingsScreen
import com.agestif.musetalk.ui.settings.SettingsViewModel
import com.agestif.musetalk.ui.theme.MuseTalkTheme
import com.agestif.musetalk.worker.MorningSummaryWorker

/**
 * Satu Activity + Navigation Compose (jetpack-compose-pro: state hoisted,
 * ViewModel sebagai state holder, UI murni fungsi dari UiState).
 * Bottom nav: Ruangan, Komentar, Jadwal, Pengaturan. Cari via top bar.
 */
class MainActivity : ComponentActivity() {

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* hasil dicatat saja; notif tanpa izin = diam */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as MuseTalkApp
        // Jadwalkan ringkasan pagi 07.00 (WorkManager; dijadwal ulang tiap jalan).
        MorningSummaryWorker.schedule(applicationContext)

        setContent {
            val settings by app.settingsStore.settings.collectAsState(initial = AppSettings())
            // Minta izin notifikasi sekali (Android 13+) kalau ringkasan aktif.
            if (settings.morningSummaryEnabled && Build.VERSION.SDK_INT >= 33) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            MuseTalkTheme(theme = settings.theme) {
                MuseTalkNav(app, settings)
            }
        }
    }
}

private object Destinations {
    const val ROOM = "room"
    const val COMMENTS = "comments"
    const val SCHEDULE = "schedule"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MuseTalkNav(app: MuseTalkApp, settings: AppSettings) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: Destinations.ROOM

    // ViewModels (manual factory, satu instance per layar).
    val roomVm: RoomViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            RoomViewModel(app.bridgeRepository) as T
    })
    val commentsVm: CommentsViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CommentsViewModel(app.bridgeRepository) as T
    })
    val scheduleVm: ScheduleViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ScheduleViewModel(app.bridgeRepository) as T
    })
    val settingsVm: SettingsViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(app.settingsStore) as T
    })

    // Bind settings ke ViewModel tiap kali settings berubah.
    androidx.compose.runtime.LaunchedEffect(settings) {
        roomVm.bind(settings)
        commentsVm.bind(settings)
        scheduleVm.bind(settings)
    }

    val title = when (route) {
        Destinations.COMMENTS -> "Komentar"
        Destinations.SCHEDULE -> "Jadwal"
        Destinations.SEARCH -> "Cari"
        Destinations.SETTINGS -> "Pengaturan"
        else -> "Muse Talk"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = {
                    if (route != Destinations.SEARCH) {
                        IconButton(onClick = { navController.navigate(Destinations.SEARCH) }) {
                            Text("Cari", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                navItem("Ruangan", Destinations.ROOM, route, navController)
                navItem("Komentar", Destinations.COMMENTS, route, navController)
                navItem("Jadwal", Destinations.SCHEDULE, route, navController)
                navItem("Pengaturan", Destinations.SETTINGS, route, navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.ROOM,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destinations.ROOM) {
                RoomScreen(roomVm, onNeedSetup = { navController.navigate(Destinations.SETTINGS) })
            }
            composable(Destinations.COMMENTS) { CommentsScreen(commentsVm) }
            composable(Destinations.SCHEDULE) { ScheduleScreen(scheduleVm) }
            composable(Destinations.SEARCH) { SearchScreen(roomVm) }
            composable(Destinations.SETTINGS) { SettingsScreen(settingsVm) }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.navItem(
    label: String,
    dest: String,
    current: String,
    navController: androidx.navigation.NavController
) {
    NavigationBarItem(
        selected = current == dest,
        onClick = {
            navController.navigate(dest) {
                popUpTo(Destinations.ROOM) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        icon = { Text(if (current == dest) "●" else "○") },
        label = { Text(label) }
    )
}
