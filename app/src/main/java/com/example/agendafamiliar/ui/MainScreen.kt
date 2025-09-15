
package com.example.agendafamiliar.ui

import com.example.agendafamiliar.ui.AgendaScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.agendafamiliar.data.DataStoreManager
import com.example.agendafamiliar.data.Event
import java.util.Date
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.agendafamiliar.viewmodel.AgendaViewModel
sealed class Screen(val baseRoute: String, val label: String, val icon: ImageVector) {
    data object Calendar : Screen("calendar", "Calendario", Icons.Default.DateRange)
    data object Agenda : Screen("agenda", "Agenda", Icons.Default.List)
    data object Tasks : Screen("tasks", "Tareas", Icons.Default.Email)

    // Rutas completas con parámetros
    companion object {
        const val CALENDAR_ROUTE = "calendar_route"
        const val AGENDA_ROUTE = "agenda_route/{selectedDate}"
        const val TASKS_ROUTE = "tasks_route"

        fun getAgendaRoute(selectedDate: Long): String {
            return "agenda_route/$selectedDate"
        }
    }
}
@Composable
fun MainScreen(dataStoreManager: DataStoreManager) {
    val navController = rememberNavController()
    val agendaViewModel: AgendaViewModel = viewModel()

    LaunchedEffect(Unit) {
        val savedEvents = dataStoreManager.getEvents()
        agendaViewModel.addEventsFromList(savedEvents)
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.CALENDAR_ROUTE,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.CALENDAR_ROUTE) {
                CalendarScreen(
                    onDateSelected = { date ->
                        // Esta función se mantiene por compatibilidad
                    },
                    onNavigateToAgenda = { selectedDate ->
                        val timestamp = selectedDate.time
                        navController.navigate(Screen.getAgendaRoute(timestamp))
                    },
                    events = agendaViewModel.events
                )
            }
            composable(
                route = Screen.AGENDA_ROUTE,
                arguments = listOf(navArgument("selectedDate") {
                    type = NavType.LongType
                    defaultValue = Date().time
                })
            ) { backStackEntry ->
                val timestamp = backStackEntry.arguments?.getLong("selectedDate") ?: Date().time
                val dateToDisplay = Date(timestamp)

                AgendaScreen(
                    selectedDate = dateToDisplay,
                    viewModel = agendaViewModel,
                    onDateChanged = { newDate ->
                        // Actualizar si es necesario
                    }
                )
            }
            composable(Screen.TASKS_ROUTE) {
                TasksScreen(events = agendaViewModel.events)
            }
        }
    }
}
@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(Screen.Calendar, Screen.Agenda, Screen.Tasks)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Mapa de rutas base para cada pantalla
    val baseRoutes = mapOf(
        Screen.Calendar to "calendar_route",
        Screen.Agenda to "agenda_route",
        Screen.Tasks to "tasks_route"
    )

    NavigationBar {
        items.forEach { screen ->
            val baseRoute = baseRoutes[screen] ?: ""
            val isSelected = currentRoute?.startsWith(baseRoute) == true

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    // TEMPORALMENTE para CalendarScreen
                    if (screen == Screen.Calendar) {
                        // Si la ruta actual NO es ya CalendarScreen (para evitar pop si ya estás ahí)
                        if (currentRoute != Screen.CALENDAR_ROUTE) {
                            // Intenta simplemente volver. Si CalendarScreen es la anterior, irá allí.
                            val popped = navController.popBackStack()
                            // Si no pudo hacer pop (porque Calendar no estaba debajo), entonces navega de forma estándar
                            if (!popped) {
                                navController.navigate(Screen.CALENDAR_ROUTE) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    } else if (!isSelected) { // Lógica original para los otros ítems
                        when (screen) {
                            Screen.Agenda -> {
                                val currentDate = Date().time
                                navController.navigate(Screen.getAgendaRoute(currentDate)) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            Screen.Tasks -> {
                                navController.navigate(Screen.TASKS_ROUTE) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            Screen.Calendar -> { /* Ya manejado arriba o no se llega aquí si es el caso temporal */ }
                        }
                    }
                },
                icon = { Icon(imageVector = screen.icon, contentDescription = screen.label) },
                label = { Text(text = screen.label) }
            )
        }
    }
}