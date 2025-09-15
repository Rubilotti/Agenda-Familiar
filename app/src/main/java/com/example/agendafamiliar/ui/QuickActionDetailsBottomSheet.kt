package com.example.agendafamiliar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agendafamiliar.data.Event
import com.example.agendafamiliar.data.EventType
import com.example.agendafamiliar.data.RepetitionType // Asegúrate de que RepetitionType.ANUAL exista aquí
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionDetailsBottomSheet(
    actionType: String,
    onAddEvent: (Event) -> Unit,
    currentPageDate: Date,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Details for $actionType", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            when (actionType) {
                "Cumpleaños" -> {
                    TextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nombre del cumpleañero") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Posible presente") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                "Turnos" -> {
                    TextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nombre del paciente") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Detalles del turno") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val repetition = when (actionType) {
                        "Cumpleaños" -> RepetitionType.ANUAL // Ahora 'ANUAL' está definido
                        else -> RepetitionType.NONE
                    }
                    val eventContent = "$actionType: $title - $description"
                    onAddEvent(Event(date = currentPageDate, type = EventType.TEXT, content = eventContent, repetition = repetition))
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}