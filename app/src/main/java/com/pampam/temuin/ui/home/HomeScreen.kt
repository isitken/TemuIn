package com.pampam.temuin.ui.home

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pampam.temuin.navigation.Routes

private data class TabBeranda(val route: String, val label: String, val icon: ImageVector)

private val daftarTab = listOf(
    TabBeranda(Routes.HILANG, "Hilang", Icons.Default.Search),
    TabBeranda(Routes.TEMUAN, "Temuan", Icons.Default.CheckCircle),
    TabBeranda(Routes.KLAIM_SAYA, "Klaim Saya", Icons.AutoMirrored.Filled.List),
    TabBeranda(Routes.PROFIL, "Profil", Icons.Default.Person)
)

/** Beranda dengan bottom navigation. Layar tiap tab didaftarkan di NavGraph.kt lewat [isiTab]. */
@Composable
fun HomeScreen(isiTab: NavGraphBuilder.() -> Unit) {
    // NavController khusus tab, terpisah dari navigasi utama aplikasi
    val tabNavController = rememberNavController()
    val entryAktif by tabNavController.currentBackStackEntryAsState()
    val routeAktif = entryAktif?.destination?.route

    Scaffold(
        // Jarak status bar diurus TemuinTopBar di layar tiap tab
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 3.dp
            ) {
                daftarTab.forEach { tab ->
                    NavigationBarItem(
                        selected = routeAktif == tab.route,
                        onClick = {
                            tabNavController.navigate(tab.route) {
                                // Simpan state tab lama dan pulihkan saat tab itu dibuka lagi
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Routes.HILANG,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            builder = isiTab
        )
    }
}
