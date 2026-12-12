package com.cris.maderastepolinapp

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.cris.maderastepolinapp.ui.screens.customers.CustomersScreen
import com.cris.maderastepolinapp.ui.screens.dashboard.DashboardScreen
import com.cris.maderastepolinapp.ui.screens.expenses.ExpensesScreen
import com.cris.maderastepolinapp.ui.screens.help.HelpScreen
import com.cris.maderastepolinapp.ui.screens.inventory.InventoryScreen
import com.cris.maderastepolinapp.ui.screens.login.LoginScreen
import com.cris.maderastepolinapp.ui.screens.more.MoreScreen
import com.cris.maderastepolinapp.ui.screens.reports.ReportsScreen
import com.cris.maderastepolinapp.ui.screens.sales.SellScreen
import com.cris.maderastepolinapp.ui.screens.settings.SettingsScreen
import com.cris.maderastepolinapp.ui.screens.users.UsersScreen
import com.cris.maderastepolinapp.ui.theme.MaderasTepolinAppTheme
import kotlinx.coroutines.launch

private enum class MainTab(
    val label: String,
    val icon: ImageVector,
) {
    Home("Inicio", Icons.Filled.Home),
    Sell("Vender", Icons.Filled.ShoppingCart),
    Inventory("Inventario", Icons.AutoMirrored.Filled.List),
    More("Más", Icons.Filled.Menu),
}

private sealed class MoreDestination(val title: String) {
    data object Expenses : MoreDestination("Gastos")
    data object Reports : MoreDestination("Reportes")
    data object Customers : MoreDestination("Clientes")
    data object Settings : MoreDestination("Configuración")
    data object Users : MoreDestination("Usuarios y permisos")
    data object Help : MoreDestination("Respaldo y ayuda")
}

@Composable
fun MaderasTepolinApp() {
    var loggedIn by rememberSaveable { mutableStateOf(false) }

    MaderasTepolinAppTheme {
        if (loggedIn) {
            MainApp(onLogout = { loggedIn = false })
        } else {
            LoginScreen(onLogin = { loggedIn = true })
        }
    }
}

@Composable
private fun MainApp(onLogout: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Home) }
    var moreDestination by remember { mutableStateOf<MoreDestination?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = moreDestination != null || selectedTab != MainTab.Home) {
        if (moreDestination != null) {
            moreDestination = null
        } else {
            selectedTab = MainTab.Home
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (moreDestination == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = {
                                selectedTab = tab
                                moreDestination = null
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val destination = moreDestination
            when {
                destination != null -> {
                    MoreDetailScreen(
                        destination = destination,
                        onBack = { moreDestination = null },
                        onShowMessage = showMessage,
                    )
                }

                selectedTab == MainTab.Home -> {
                    DashboardScreen(
                        onSellClick = { selectedTab = MainTab.Sell },
                        onInventoryClick = { selectedTab = MainTab.Inventory },
                        onExpenseClick = { moreDestination = MoreDestination.Expenses },
                        onReportsClick = { moreDestination = MoreDestination.Reports },
                    )
                }

                selectedTab == MainTab.Sell -> {
                    SellScreen()
                }

                selectedTab == MainTab.Inventory -> {
                    InventoryScreen(onShowMessage = showMessage)
                }

                else -> {
                    MoreScreen(
                        onOpenExpenses = { moreDestination = MoreDestination.Expenses },
                        onOpenReports = { moreDestination = MoreDestination.Reports },
                        onOpenCustomers = { moreDestination = MoreDestination.Customers },
                        onOpenSettings = { moreDestination = MoreDestination.Settings },
                        onOpenUsers = { moreDestination = MoreDestination.Users },
                        onOpenHelp = { moreDestination = MoreDestination.Help },
                        onLogout = onLogout,
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreDetailScreen(
    destination: MoreDestination,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    when (destination) {
        MoreDestination.Expenses -> ExpensesScreen(
            onBack = onBack,
            onShowMessage = onShowMessage,
        )

        MoreDestination.Reports -> ReportsScreen(
            onBack = onBack,
            onShowMessage = onShowMessage,
        )

        MoreDestination.Customers -> CustomersScreen(
            onBack = onBack,
            onShowMessage = onShowMessage,
        )

        MoreDestination.Settings -> SettingsScreen(
            onBack = onBack,
            onShowMessage = onShowMessage,
        )

        MoreDestination.Users -> UsersScreen(
            onBack = onBack,
            onShowMessage = onShowMessage,
        )

        MoreDestination.Help -> HelpScreen(
            onBack = onBack,
            onShowMessage = onShowMessage,
        )
    }
}
