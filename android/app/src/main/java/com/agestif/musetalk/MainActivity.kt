package com.agestif.musetalk

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.agestif.musetalk.data.AppSettings
import com.agestif.musetalk.data.CommentStatus
import com.agestif.musetalk.data.Member
import com.agestif.musetalk.ui.comments.CommentsScreen
import com.agestif.musetalk.ui.comments.CommentsViewModel
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.dm.DmScreen
import com.agestif.musetalk.ui.dm.DmViewModel
import com.agestif.musetalk.ui.members.MembersScreen
import com.agestif.musetalk.ui.room.RoomScreen
import com.agestif.musetalk.ui.room.RoomUiState
import com.agestif.musetalk.ui.room.RoomViewModel
import com.agestif.musetalk.ui.schedule.ScheduleScreen
import com.agestif.musetalk.ui.schedule.ScheduleViewModel
import com.agestif.musetalk.ui.search.SearchScreen
import com.agestif.musetalk.ui.settings.SettingsScreen
import com.agestif.musetalk.ui.settings.SettingsViewModel
import com.agestif.musetalk.ui.theme.MuseTalkTheme
import com.agestif.musetalk.ui.theme.VideoPalette
import com.agestif.musetalk.worker.MorningSummaryWorker

/**
 * Satu Activity + Navigation Compose (jetpack-compose-pro: state hoisted,
 * ViewModel sebagai state holder, UI murni fungsi dari UiState).
 * Bottom nav JIPLAKAN video: 5 tab teks (Chat, Dashboard, Komentar +
 * badge merah, Anggota, Atur), aktif = pill hitam. Header ruangan:
 * avatar bertumpuk + "Muse Talk" + "N anggota". DM = route terpisah
 * tanpa TopAppBar dan tanpa bottom nav.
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
    const val MEMBERS = "members"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val DM = "dm/{peer}"
    fun dm(peer: String) = "dm/${Uri.encode(peer)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MuseTalkNav(app: MuseTalkApp, settings: AppSettings) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: Destinations.ROOM
    val isDm = route.startsWith("dm/")
    // TopAppBar hanya di Ruangan (header avatar) dan Pengaturan;
    // Komentar/Jadwal/Anggota/Cari/DM sudah punya judul sendiri di konten.
    val showTopBar = route == Destinations.ROOM || route == Destinations.SETTINGS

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
    LaunchedEffect(settings) {
        roomVm.bind(settings)
        commentsVm.bind(settings)
        scheduleVm.bind(settings)
    }

    // Data untuk header + badge bottom nav.
    val roomState by roomVm.state.collectAsState()
    val members = (roomState as? RoomUiState.Content)?.doc?.members ?: emptyList()
    val comments by commentsVm.comments.collectAsState()
    val pendingCount = comments.count {
        it.status == CommentStatus.baru || it.status == CommentStatus.draf
    }

    Scaffold(
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = {
                        if (route == Destinations.ROOM) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarStack(members.take(3))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "Muse Talk",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Text(
                                        "${members.size} anggota",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Text(
                                "Pengaturan",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    },
                    actions = {
                        Surface(
                            onClick = { navController.navigate(Destinations.SEARCH) },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                "Cari",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        bottomBar = {
            if (!isDm) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                        NavTab(
                            label = "Chat",
                            badgeCount = 0,
                            selected = route == Destinations.ROOM,
                            onClick = { navController.navigate(Destinations.ROOM) { navOptions() } }
                        )
                        NavTab(
                            label = "Dashboard",
                            badgeCount = 0,
                            selected = route == Destinations.SCHEDULE,
                            onClick = { navController.navigate(Destinations.SCHEDULE) { navOptions() } }
                        )
                        NavTab(
                            label = "Komentar",
                            badgeCount = pendingCount,
                            selected = route == Destinations.COMMENTS,
                            onClick = { navController.navigate(Destinations.COMMENTS) { navOptions() } }
                        )
                        NavTab(
                            label = "Anggota",
                            badgeCount = 0,
                            selected = route == Destinations.MEMBERS,
                            onClick = { navController.navigate(Destinations.MEMBERS) { navOptions() } }
                        )
                        NavTab(
                            label = "Atur",
                            badgeCount = 0,
                            selected = route == Destinations.SETTINGS,
                            onClick = { navController.navigate(Destinations.SETTINGS) { navOptions() } }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.ROOM,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destinations.ROOM) {
                RoomScreen(
                    roomVm,
                    onNeedSetup = { navController.navigate(Destinations.SETTINGS) },
                    onOpenDm = { name -> navController.navigate(Destinations.dm(name)) }
                )
            }
            composable(Destinations.COMMENTS) { CommentsScreen(commentsVm) }
            composable(Destinations.SCHEDULE) {
                ScheduleScreen(
                    scheduleVm,
                    onAskInRoom = { navController.navigate(Destinations.ROOM) { navOptions() } }
                )
            }
            composable(Destinations.MEMBERS) {
                MembersScreen(
                    roomVm,
                    onOpenDm = { name -> navController.navigate(Destinations.dm(name)) }
                )
            }
            composable(Destinations.SEARCH) {
                SearchScreen(roomVm, onBack = { navController.popBackStack() })
            }
            composable(Destinations.SETTINGS) { SettingsScreen(settingsVm) }
            composable(Destinations.DM) { backStackEntry ->
                val peer = Uri.decode(backStackEntry.arguments?.getString("peer") ?: "")
                val dmVm: DmViewModel = viewModel(
                    key = "dm-$peer",
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            DmViewModel(app.bridgeRepository, peer) as T
                    }
                )
                LaunchedEffect(settings) { dmVm.bind(settings) }
                DmScreen(dmVm, peerName = peer, onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun androidx.navigation.NavOptionsBuilder.navOptions() {
    popUpTo(Destinations.ROOM) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

/** Avatar bertumpuk ala header video (maks 3, tumpang tindih 16dp). */
@Composable
private fun AvatarStack(members: List<Member>) {
    val shown = members.take(3)
    val w = (28 + 16 * (shown.size - 1).coerceAtLeast(0)).dp
    Box(Modifier.width(w).height(28.dp)) {
        for ((i, m) in shown.withIndex()) {
            AvatarCircle(
                name = m.name,
                size = 28.dp,
                modifier = Modifier.offset(x = (i * 16).dp)
            )
        }
    }
}

/**
 * Satu tab bottom nav ala video: teks saja, aktif = pill hitam teks putih,
 * badge merah angka di pojok kanan atas (untuk Komentar).
 */
@Composable
private fun RowScope.NavTab(
    label: String,
    badgeCount: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier.weight(1f),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(50),
            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        ) {
            Box(
                Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                )
                if (badgeCount > 0) {
                    Box(
                        Modifier.size(18.dp)
                            .clip(CircleShape)
                            .background(VideoPalette.RedBadge)
                            .align(Alignment.TopEnd)
                            .offset(x = 10.dp, y = (-8).dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (badgeCount > 99) "99" else badgeCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
