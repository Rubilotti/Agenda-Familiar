package com.example.agendafamiliar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agendafamiliar.data.Event
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TasksScreen(events: List<Event>) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(text = "Todas las Tareas", style = androidx.compose.material3.MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(bottom = 16.dp))

        if (events.isEmpty()) {
            Text("No hay tareas agregadas.")
        } else {
            LazyColumn {
                items(events) { event ->
                    TaskItem(event = event)
                }
            }
        }
    }
}

@Composable
fun TaskItem(event: Event) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Fecha: ${dateFormat.format(event.date)}")
            Text("Tipo: ${event.type.name}")
            Text("Contenido: ${event.content}")
        }
    }
}
