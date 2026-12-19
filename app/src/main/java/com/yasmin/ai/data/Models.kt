package com.yasmin.ai.data

/** role: "user" | "model" | "error" */
data class Message(
    val role: String,
    val text: String,
    val time: Long = System.currentTimeMillis()
)

class Conversation(
    val id: String,
    var title: String,
    var updated: Long,
    val messages: MutableList<Message> = mutableListOf()
)
