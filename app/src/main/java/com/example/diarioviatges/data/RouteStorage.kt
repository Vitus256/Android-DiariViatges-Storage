package com.example.diarioviatges.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Private app storage. filesDir is removed by Android when the app is uninstalled.
 * No storage permission is required for this private directory.
 */
class RouteStorage(context: Context) {
    private val file = File(context.filesDir, "diari_viatges.json")

    fun readAll(): List<RouteEntry> {
        if (!file.exists()) return emptyList()
        return runCatching {
            val array = JSONArray(file.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        RouteEntry(
                            id = item.optLong("id"),
                            routeName = item.optString("routeName"),
                            destination = item.optString("destination"),
                            difficulty = runCatching {
                                Difficulty.valueOf(item.optString("difficulty"))
                            }.getOrDefault(Difficulty.EASY),
                            estimatedBudget = item.optDouble("estimatedBudget"),
                            date = item.optString("date"),
                            isSolo = item.optBoolean("isSolo"),
                            notes = item.optString("notes")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun writeAll(routes: List<RouteEntry>) {
        val array = JSONArray()
        routes.forEach { route ->
            array.put(
                JSONObject().apply {
                    put("id", route.id)
                    put("routeName", route.routeName)
                    put("destination", route.destination)
                    put("difficulty", route.difficulty.name)
                    put("estimatedBudget", route.estimatedBudget)
                    put("date", route.date)
                    put("isSolo", route.isSolo)
                    put("notes", route.notes)
                }
            )
        }
        file.writeText(array.toString(2))
    }
}
