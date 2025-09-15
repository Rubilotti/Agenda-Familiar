package com.example.agendafamiliar.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DataStoreManager(context: Context) {

    private val sharedPreferences = context.getSharedPreferences("agenda_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveEvents(events: List<Event>) {
        val json = gson.toJson(events)
        sharedPreferences.edit().putString("events_list", json).apply()
    }

    fun getEvents(): List<Event> {
        val json = sharedPreferences.getString("events_list", null)
        val type = object : TypeToken<List<Event>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}
