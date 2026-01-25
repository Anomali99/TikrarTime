package id.my.anomali99.tikrartime.data.repository

import android.content.Context
import android.content.SharedPreferences
import id.my.anomali99.tikrartime.data.model.SessionData
import org.json.JSONArray
import org.json.JSONObject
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

    fun getBackupJsonString(): String {
        val sessions = getAllSessions()
        val jsonArray = JSONArray()

        sessions.forEach { session ->
            val obj = JSONObject()
            obj.put("timestamp", session.timestamp)
            obj.put("dateDisplay", session.date)
            obj.put("durationSeconds", session.durationSeconds)
            obj.put("tikrarCount", session.tikrarCount)
            obj.put("note", session.note)
            jsonArray.put(obj)
        }

        return jsonArray.toString(4)
    }

    fun restoreFromBackup(jsonString: String): Boolean {
        return try {
            val jsonArray = JSONArray(jsonString)
            val historySet = prefs.getStringSet("history", mutableSetOf()) ?: mutableSetOf()
            val newSet = HashSet(historySet)

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                val date = obj.optString("dateDisplay", "Imported")
                val duration = obj.optLong("durationSeconds", 0)
                val tikrar = obj.optInt("tikrarCount", 0)
                val note = obj.optString("note", "")

                val safeNote = note.replace("|", "-")
                val sessionString = "$date|$duration|$tikrar|$safeNote|$timestamp"
                newSet.add(sessionString)
            }

            prefs.edit().putStringSet("history", newSet).apply()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun setForceDefaultTheme(force: Boolean) {
        prefs.edit().putBoolean("force_default_theme", force).apply()
    }

    fun isForceDefaultTheme(): Boolean {
        return prefs.getBoolean("force_default_theme", false)
    }
}