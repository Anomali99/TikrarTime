package id.my.anomali99.tikrartime.data.repository

import android.content.Context
import android.content.SharedPreferences
import id.my.anomali99.tikrartime.data.model.SessionData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MemorizationRepository(context: Context) {
    val prefs: SharedPreferences = context.getSharedPreferences("hafalan_prefs", Context.MODE_PRIVATE)

    fun saveSession(duration: Long, tikrar: Int, note: String) {
        if (duration < 10) return

        val historySet = prefs.getStringSet("history", mutableSetOf()) ?: mutableSetOf()
        val timestamp = System.currentTimeMillis()
        val dateDisplay = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(timestamp))

        val safeNote = note.replace("|", "-")
        val sessionString = "$dateDisplay|$duration|$tikrar|$safeNote|$timestamp"

        val newSet = HashSet(historySet)
        newSet.add(sessionString)

        prefs.edit().putStringSet("history", newSet).apply()
    }

    fun getAllSessions(): List<SessionData> {
        val set = prefs.getStringSet("history", setOf()) ?: setOf()
        return set.mapNotNull { csv ->
            val parts = csv.split("|")
            if (parts.size >= 5) {
                SessionData(
                    date = parts[0],
                    durationSeconds = parts[1].toLong(),
                    tikrarCount = parts[2].toInt(),
                    note = parts[3],
                    timestamp = parts[4].toLong()
                )
            } else null
        }.sortedByDescending { it.timestamp }
    }

    fun deleteSession(timestamp: Long) {
        val historySet = prefs.getStringSet("history", mutableSetOf()) ?: mutableSetOf()
        val itemToRemove = historySet.find { it.endsWith("|$timestamp") }

        if (itemToRemove != null) {
            val newSet = HashSet(historySet)
            newSet.remove(itemToRemove)
            prefs.edit().putStringSet("history", newSet).apply()
        }
    }

    fun updateSessionNote(timestamp: Long, newNote: String) {
        val historySet = prefs.getStringSet("history", mutableSetOf()) ?: mutableSetOf()
        val itemToUpdate = historySet.find { it.endsWith("|$timestamp") }

        if (itemToUpdate != null) {
            val newSet = HashSet(historySet)
            newSet.remove(itemToUpdate)

            val parts = itemToUpdate.split("|")
            if (parts.size >= 5) {
                val safeNote = newNote.replace("|", "-")
                val newItem = "${parts[0]}|${parts[1]}|${parts[2]}|$safeNote|${parts[4]}"
                newSet.add(newItem)
                prefs.edit().putStringSet("history", newSet).apply()
            }
        }
    }
}