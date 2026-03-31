package com.example.laba3

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class JsonHelper(private val context: Context) {
    private val ticketsFile = "tickets.json"

    fun getAllTickets(): MutableList<Ticket> {
        val file = File(context.filesDir, ticketsFile)
        if (!file.exists()) return mutableListOf()
        val jsonString = file.readText()
        if (jsonString.isEmpty()) return mutableListOf()
        val jsonArray = JSONArray(jsonString)
        val list = mutableListOf<Ticket>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(Ticket(obj.getLong("id"),
                obj.getString("departure"),
                obj.getString("arrival"),
                obj.getString("time")))
        }
        return list
    }

    fun saveNewTicket(departure: String, arrival: String, time: String): Long {
        val list = getAllTickets()
        val nextId = (list.maxOfOrNull { it.id } ?: 0L) + 1L
        val newTicket = Ticket(nextId, departure, arrival, time)
        list.add(newTicket)
        saveToFile(list)
        return nextId
    }

    fun deleteTicket(id: Long) {
        val list = getAllTickets().filter { it.id != id }
        saveToFile(list)
    }

    fun updateTicket(updatedTicket: Ticket) {
        val list = getAllTickets()
        val index = list.indexOfFirst { it.id == updatedTicket.id }
        if (index != -1) {
            list[index] = updatedTicket
            saveToFile(list)
        }
    }

    private fun saveToFile(list: List<Ticket>) {
        val jsonArray = JSONArray()
        list.forEach {
            val obj = JSONObject()
            obj.put("id", it.id); obj.put("departure", it.departure)
            obj.put("arrival", it.arrival); obj.put("time", it.time)
            jsonArray.put(obj)
        }
        context.openFileOutput(ticketsFile, Context.MODE_PRIVATE).use { it.write(jsonArray.toString().toByteArray()) }
    }
}