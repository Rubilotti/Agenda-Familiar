package com.example.agendafamiliar.viewmodel


import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.agendafamiliar.data.Event
import java.util.Date

class AgendaViewModel : ViewModel() {
    private val _events = mutableStateListOf<Event>()
    val events: List<Event> = _events

    // Asegúrate de que tu ViewModel tenga estas funciones
    fun addEvent(event: Event) {
        // Lógica para agregar el evento a tu lista y persistirlo
        // Ejemplo:
        _events.add(event)
    }

    fun updateEvent(event: Event) {
        // Lógica para encontrar y actualizar el evento en tu lista
        // Ejemplo:
        _events.replaceAll { if (it.id == event.id) event else it }
    }
    fun deleteEvent(eventId: String) {
        _events.removeIf { it.id == eventId }
    }

    // Add this new function to load events from DataStore
    fun addEventsFromList(newEvents: List<Event>) {
        _events.clear()
        _events.addAll(newEvents)
    }
}