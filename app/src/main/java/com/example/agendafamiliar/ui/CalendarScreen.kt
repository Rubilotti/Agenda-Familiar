// CalendarScreen.kt (con diálogo de eventos)
package com.example.agendafamiliar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.agendafamiliar.data.Event
import com.example.agendafamiliar.data.EventType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onDateSelected: (Date) -> Unit,
    onNavigateToAgenda: (Date) -> Unit, // Nueva función para navegar a Agenda
    events: List<Event>
) {
    val currentCalendar = remember { Calendar.getInstance() }
    var displayedMonth by remember { mutableStateOf(currentCalendar.get(Calendar.MONTH)) }
    var displayedYear by remember { mutableStateOf(currentCalendar.get(Calendar.YEAR)) }
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var showEventDialog by remember { mutableStateOf(false) }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale("es", "ES"))
    val dayFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))

    // Eventos del día seleccionado
    val selectedDayEvents = remember(selectedDate, events) {
        selectedDate?.let { date ->
            events.filter { event ->
                dateFormat.format(event.date) == dateFormat.format(date)
            }
        } ?: emptyList()
    }

    // Diálogo de eventos
    if (showEventDialog && selectedDate != null) {
        EventDialog(
            date = selectedDate!!,
            events = selectedDayEvents,
            onDismiss = { showEventDialog = false },
            onNavigateToAgenda = {
                onNavigateToAgenda(selectedDate!!)
                showEventDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Controles de navegación de mes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val newMonth = (displayedMonth - 1 + 12) % 12
                    val newYear = if (displayedMonth == 0 && newMonth == 11) displayedYear - 1 else displayedYear
                    displayedMonth = newMonth
                    displayedYear = newYear
                    selectedDate = null
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Mes anterior")
            }

            Text(
                text = monthYearFormat.format(
                    Calendar.getInstance().apply {
                        set(Calendar.MONTH, displayedMonth)
                        set(Calendar.YEAR, displayedYear)
                        set(Calendar.DAY_OF_MONTH, 1)
                    }.time
                ),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            IconButton(
                onClick = {
                    val newMonth = (displayedMonth + 1) % 12
                    val newYear = if (displayedMonth == 11 && newMonth == 0) displayedYear + 1 else displayedYear
                    displayedMonth = newMonth
                    displayedYear = newYear
                    selectedDate = null
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = "Mes siguiente")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón "Hoy"
        Button(
            onClick = {
                displayedMonth = currentCalendar.get(Calendar.MONTH)
                displayedYear = currentCalendar.get(Calendar.YEAR)
                selectedDate = currentCalendar.time
                showEventDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 8.dp)
        ) {
            Text("Ir a Hoy")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid de días
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Días de la semana
            val dayNames = listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")
            items(7) { index ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayNames[index],
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            val calendar = Calendar.getInstance().apply {
                set(Calendar.MONTH, displayedMonth)
                set(Calendar.YEAR, displayedYear)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val firstDayOfMonth = calendar.get(Calendar.DAY_OF_WEEK)
            val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

            // Espacios en blanco
            items(firstDayOfMonth - 1) {
                Spacer(modifier = Modifier.size(48.dp))
            }

            // Días del mes
            items(daysInMonth) { dayIndex ->
                val day = dayIndex + 1
                val currentDay = (calendar.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, day)
                }

                val isToday = currentDay.get(Calendar.DAY_OF_MONTH) == currentCalendar.get(Calendar.DAY_OF_MONTH) &&
                        currentDay.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH) &&
                        currentDay.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR)

                val isSelected = selectedDate?.let {
                    val selectedCal = Calendar.getInstance().apply { time = it }
                    selectedCal.get(Calendar.DAY_OF_MONTH) == day &&
                            selectedCal.get(Calendar.MONTH) == displayedMonth &&
                            selectedCal.get(Calendar.YEAR) == displayedYear
                } ?: false

                val hasEvent = events.any { event ->
                    val eventCal = Calendar.getInstance().apply { time = event.date }
                    eventCal.get(Calendar.DAY_OF_MONTH) == day &&
                            eventCal.get(Calendar.MONTH) == displayedMonth &&
                            eventCal.get(Calendar.YEAR) == displayedYear
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            selectedDate = currentDay.time
                            showEventDialog = true
                        }
                        .background(
                            when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else -> Color.Transparent
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = day.toString(),
                            color = when {
                                isSelected -> Color.White
                                isToday -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                            textAlign = TextAlign.Center
                        )

                        if (hasEvent) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White
                                        else MaterialTheme.colorScheme.primary
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

// Diálogo de eventos
@Composable
fun EventDialog(
    date: Date,
    events: List<Event>,
    onDismiss: () -> Unit,
    onNavigateToAgenda: () -> Unit
) {
    val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM yyyy", Locale("es", "ES"))

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dateFormat.format(date),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Cerrar"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Lista de eventos
                if (events.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Sin eventos",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No hay eventos para este día",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(events) { event ->
                            EventItemCard(event = event)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Botones de acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("Cerrar")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onNavigateToAgenda,
                        enabled = events.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Ver en Agenda",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ver en Agenda")
                    }
                }
            }
        }
    }
}

// Tarjeta de evento individual
@Composable
fun EventItemCard(event: Event) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Icono según el tipo de evento
            val icon = when (event.type) {
                EventType.TEXT -> Icons.Default.Email
                EventType.IMAGE -> Icons.Default.Notifications
                EventType.AUDIO -> Icons.Default.ArrowForward
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Tipo de evento",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = event.type.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = event.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(event.date),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}