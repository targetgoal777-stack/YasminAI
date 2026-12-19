package com.yasmin.ai.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Simple JSON-file conversation storage (no Room/KSP needed -> easy Termux build). */
class ChatStore(context: Context) {
    private val file = File(context.filesDir, "history.json")

    fun load(): List<Conversation> {
        return try {
            if (!file.exists()) return emptyList()
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val ms = o.getJSONArray("messages")
                Conversation(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    updated = o.getLong("updated"),
                    messages = (0 until ms.length()).map { j ->
                        val m = ms.getJSONObject(j)
                        Message(m.getString("role"), m.getString("text"), m.getLong("time"))
                    }.toMutableList()
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun write(json: String) {
        try {
            file.writeText(json)
        } catch (_: Exception) {
        }
    }

    companion object {
        fun serialize(list: List<Conversation>): String {
            val arr = JSONArray()
            list.forEach { c ->
                val ms = JSONArray()
                c.messages.toList().forEach { m ->
                    ms.put(
                        JSONObject()
                            .put("role", m.role)
                            .put("text", m.text)
                            .put("time", m.time)
                    )
                }
                arr.put(
                    JSONObject()
                        .put("id", c.id)
                        .put("title", c.title)
                        .put("updated", c.updated)
                        .put("messages", ms)
                )
            }
            return arr.toString()
        }
    }
}
