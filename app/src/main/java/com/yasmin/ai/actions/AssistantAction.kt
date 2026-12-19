package com.yasmin.ai.actions

sealed interface AssistantAction {
    data class OpenApp(val app: AppInfo) : AssistantAction
    data class YouTube(val query: String) : AssistantAction
    data class SystemNav(val kind: String) : AssistantAction
}

fun AssistantAction.describe(): String = when (this) {
    is AssistantAction.OpenApp -> "\"${app.label}\" app open karu?"
    is AssistantAction.YouTube -> "YouTube par \"$query\" search karu?"
    is AssistantAction.SystemNav -> "Phone par \"$kind\" action karu? (Accessibility Service se)"
}

data class ParseResult(
    val text: String,
    val actions: List<AssistantAction>,
    val unresolvedApps: List<String>
)

object ActionParser {
    private val regex = Regex("""\[\[ACTION:([A-Z_]+)\|([^\]]*)\]\]""")
    private val allowedNav = setOf("BACK", "HOME", "RECENTS", "NOTIFICATIONS")

    fun parse(raw: String, resolveApp: (String) -> AppInfo?): ParseResult {
        val actions = mutableListOf<AssistantAction>()
        val unresolved = mutableListOf<String>()
        regex.findAll(raw).forEach { m ->
            val arg = m.groupValues[2].trim()
            when (m.groupValues[1]) {
                "OPEN_APP" -> {
                    val app = resolveApp(arg)
                    if (app != null) actions.add(AssistantAction.OpenApp(app)) else unresolved.add(arg)
                }
                "YOUTUBE" -> if (arg.isNotBlank()) actions.add(AssistantAction.YouTube(arg))
                "SYSTEM" -> if (arg.uppercase() in allowedNav) {
                    actions.add(AssistantAction.SystemNav(arg.uppercase()))
                }
            }
        }
        val clean = regex.replace(raw, "").trim()
        return ParseResult(clean, actions.take(1), unresolved)
    }
}
