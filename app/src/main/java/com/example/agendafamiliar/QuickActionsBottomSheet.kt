// QuickActionsBottomSheet.kt
package com.example.agendafamiliar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import com.example.agendafamiliar.data.Event
import com.example.agendafamiliar.data.EventType
import com.example.agendafamiliar.data.RepetitionType
import java.util.Date


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickActionsBottomSheet(
    onActionSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val quickActions = listOf("Turnos", "Cumpleaños", "Escuela", "Jardin", "Trabajo", "Murga", "Ensamble")
    val repetitions = listOf("Diario", "Semanal", "Mensual", "Bimensual", "Trimensual", "Cuatrimensual")
    val daysOfWeek = listOf("L", "M", "X", "J", "V", "S", "D")

    var showRepetitionOptions by remember { mutableStateOf(false) }
    var selectedRepetition by remember { mutableStateOf<String?>(null) }
    var selectedDays by remember { mutableStateOf(setOf<String>()) }
    var textInput by remember { mutableStateOf("") }



    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text("Acciones Rápidas", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = textInput,
            onValueChange = { textInput = it },
            label = { Text("Mensaje a repetir") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Grupo Repeticiones:")
            Spacer(Modifier.width(8.dp))
            Switch(checked = showRepetitionOptions, onCheckedChange = { showRepetitionOptions = it })
        }

        if (showRepetitionOptions) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repetitions.forEach { repetition ->
                    SuggestionChip(
                        onClick = { selectedRepetition = repetition },
                        label = { Text(repetition) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (selectedRepetition == repetition) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                daysOfWeek.forEach { day ->
                    FilterChip(
                        selected = day in selectedDays,
                        onClick = {
                            selectedDays = if (day in selectedDays) {
                                selectedDays - day
                            } else {
                                selectedDays + day
                            }
                        },
                        label = { Text(day) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Etiquetas Predeterminadas:", style = MaterialTheme.typography.bodyLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickActions.forEach { action ->
                SuggestionChip(
                    onClick = { onActionSelected(action) },
                    label = { Text(action) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Cancelar")
        }
    }
}