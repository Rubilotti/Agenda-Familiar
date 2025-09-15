package com.example.agendafamiliar.data

import java.util.Date
import java.util.UUID

data class Event(
    val id: String = UUID.randomUUID().toString(),
    val date: Date,
    val type: EventType,
    val content: String,
    val uri: String? = null,
    val repetition: RepetitionType = RepetitionType.NONE, // Añadir el campo de repetición
    val repeatedDays: List<String> = listOf() // Añadir los días de la semana
)

enum class EventType {
    TEXT, IMAGE, AUDIO
}