package com.yasmin.ai.ui

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yasmin.ai.accessibility.YasminAccessibilityService
import com.yasmin.ai.actions.ActionParser
import com.yasmin.ai.actions.AppInfo
import com.yasmin.ai.actions.AppLauncher
import com.yasmin.ai.actions.AssistantAction
import com.yasmin.ai.ai.GeminiClient
import com.yasmin.ai.ai.GeminiException
import com.yasmin.ai.ai.SystemPrompt
import com.yasmin.ai.data.ChatStore
import com.yasmin.ai.data.Conversation
import com.yasmin.ai.data.Message
import com.yasmin.ai.data.Prefs
import com.yasmin.ai.voice.VoiceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

class YasminViewModel(app: Application) : AndroidViewModel(app) {

    val prefs = Prefs(app)
    private val store = ChatStore(app)
    private val gemini = GeminiClient()
    val voice = VoiceManager(app, prefs)

    // ----- chat state -----
    val conversations = mutableStateListOf<Conversation>()
    val messages = mutableStateListOf<Message>()
    private var currentId: String? = null
    var isThinking by mutableStateOf(false)
        private set

    // ----- actions needing user confirmation -----
    val pendingActions = mutableStateListOf<AssistantAction>()

    // ----- apps -----
    var apps by mutableStateOf<List<AppInfo>>(emptyList())
        private set

    // ----- status for dashboard / permissions -----
    var hasKey by mutableStateOf(false)
        private set
    var micGranted by mutableStateOf(false)
        private set
    var a11yEnabled by mutableStateOf(false)
        private set
    var a11yAuthorized by mutableStateOf(prefs.a11yAuthorized)
        private set

    // ----- settings helpers -----
    var apiTestStatus by mutableStateOf<String?>(null)
        private set
    var testing by mutableStateOf(false)
        private set
    var availableModels by mutableStateOf<List<String>>(emptyList())
        private set

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    init {
        voice.init()
        voice.onVoiceResult = { sendMessage(it) }
        voice.onVoiceError = { notify(it) }
        conversations.addAll(store.load().sortedByDescending { it.updated })
        refreshStatus()
        refreshApps()
    }

    fun notify(msg: String) {
        _events.tryEmit(msg)
    }

    // ================= status =================

    fun refreshStatus() {
        val ctx = getApplication<Application>()
        hasKey = prefs.apiKey.isNotBlank()
        micGranted = ContextCompat.checkSelfPermission(
            ctx, android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        a11yEnabled = isA11yEnabled()
        a11yAuthorized = prefs.a11yAuthorized
    }

    private fun isA11yEnabled(): Boolean {
        val ctx = getApplication<Application>()
        val enabled = Settings.Secure.getString(
            ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val cn = ComponentName(ctx, YasminAccessibilityService::class.java)
        return enabled.split(':').any {
            it.equals(cn.flattenToString(), true) || it.equals(cn.flattenToShortString(), true)
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.Default) {
                AppLauncher.installedApps(getApplication())
            }
            apps = list
        }
    }

    fun setA11yAuthorized(v: Boolean) {
        prefs.a11yAuthorized = v
        a11yAuthorized = v
    }

    // ================= voice =================

    fun startListening() {
        if (!micGranted) {
            notify("Pehle Microphone permission do.")
            return
        }
        voice.startListening()
    }

    fun stopListening() = voice.stopListening()

    fun testVoice() {
        voice.speak("Namaste! Main Yasmin hoon, aapki AI voice assistant. Aap mujhse kuch bhi pooch sakte hain.")
    }

    // ================= chat =================

    private fun ensureConversation(first: String): Conversation {
        val existing = conversations.firstOrNull { it.id == currentId }
        if (existing != null) return existing
        val c = Conversation(UUID.randomUUID().toString(), first.take(40), System.currentTimeMillis())
        conversations.add(0, c)
        currentId = c.id
        return c
    }

    private fun addMessage(conv: Conversation, m: Message) {
        conv.messages.add(m)
        conv.updated = System.currentTimeMillis()
        messages.add(m)
        persist()
    }

    private fun persist() {
        val json = ChatStore.serialize(conversations.toList())
        viewModelScope.launch(Dispatchers.IO) { store.write(json) }
    }

    fun sendMessage(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || isThinking) return
        voice.stopSpeaking()
        val conv = ensureConversation(text)
        addMessage(conv, Message("user", text))

        val key = prefs.apiKey
        if (key.isBlank()) {
            addMessage(
                conv,
                Message("error", "Gemini API key set nahi hai. Settings → Gemini API me apni key daalo.")
            )
            return
        }

        isThinking = true
        val history = conv.messages.filter { it.role != "error" }.takeLast(30)
        viewModelScope.launch {
            val result = gemini.generate(key, prefs.model, SystemPrompt.build(), history)
            isThinking = false
            result.onSuccess { reply ->
                val parsed = ActionParser.parse(reply) { name -> AppLauncher.find(apps, name) }
                val shown = parsed.text.ifBlank { "Theek hai." }
                addMessage(conv, Message("model", shown))
                if (prefs.autoSpeak) voice.speak(shown)
                parsed.actions.forEach { pendingActions.add(it) }
                parsed.unresolvedApps.forEach { notify("\"$it\" naam ka app mujhe nahi mila.") }
            }.onFailure { e ->
                addMessage(conv, Message("error", friendly(e)))
            }
        }
    }

    fun newChat() {
        currentId = null
        messages.clear()
        voice.stopSpeaking()
    }

    fun openConversation(id: String) {
        val c = conversations.firstOrNull { it.id == id } ?: return
        voice.stopSpeaking()
        currentId = c.id
        messages.clear()
        messages.addAll(c.messages)
    }

    fun deleteConversation(id: String) {
        conversations.removeAll { it.id == id }
        if (currentId == id) newChat()
        persist()
    }

    fun clearHistory() {
        conversations.clear()
        newChat()
        persist()
    }

    // ================= actions (always user-confirmed) =================

    fun confirmAction() {
        val a = pendingActions.removeFirstOrNull() ?: return
        runAction(a)
    }

    fun denyAction() {
        pendingActions.removeFirstOrNull()
        notify("Theek hai, cancel kar diya.")
    }

    private fun runAction(a: AssistantAction) {
        val ctx = getApplication<Application>()
        when (a) {
            is AssistantAction.OpenApp ->
                if (!AppLauncher.launch(ctx, a.app.pkg)) notify("Ye app open nahi ho paaya.")
            is AssistantAction.YouTube ->
                if (!AppLauncher.openYouTubeSearch(ctx, a.query)) notify("YouTube open nahi ho paaya.")
            is AssistantAction.SystemNav -> {
                if (!prefs.a11yAuthorized) {
                    notify("Permissions tab me 'Screen actions allow' ON karo.")
                } else if (!isA11yEnabled() || !YasminAccessibilityService.perform(a.kind)) {
                    notify("Accessibility Service ON nahi hai. Permissions tab me enable karo.")
                }
            }
        }
    }

    /** Direct tap in the App Launcher grid (explicit user action). */
    fun openApp(app: AppInfo) {
        if (!AppLauncher.launch(getApplication(), app.pkg)) notify("Ye app open nahi ho paaya.")
    }

    // ================= settings =================

    fun saveApiSettings(key: String, model: String) {
        prefs.apiKey = key
        prefs.model = model
        hasKey = prefs.apiKey.isNotBlank()
        notify("Settings save ho gayi ✅")
    }

    fun removeApiKey() {
        prefs.apiKey = ""
        hasKey = false
        apiTestStatus = null
        notify("API key hata di gayi.")
    }

    fun testApiKey(key: String, model: String) {
        if (key.isBlank()) {
            apiTestStatus = "Pehle API key daalo."
            return
        }
        testing = true
        apiTestStatus = "Test ho raha hai…"
        viewModelScope.launch {
            val r = gemini.generate(
                key,
                model.ifBlank { Prefs.DEFAULT_MODEL },
                "You are a connection test. Reply with one short friendly word.",
                listOf(Message("user", "Hi"))
            )
            testing = false
            apiTestStatus = r.fold(
                { "✅ Connected! Gemini ne jawab diya: ${it.take(40)}" },
                { "❌ ${friendly(it)}" }
            )
        }
    }

    fun loadModels(key: String) {
        if (key.isBlank()) {
            notify("Pehle API key daalo.")
            return
        }
        viewModelScope.launch {
            gemini.listModels(key).onSuccess {
                availableModels = it
                if (it.isEmpty()) notify("Koi model nahi mila.")
            }.onFailure { notify(friendly(it)) }
        }
    }

    private fun friendly(t: Throwable): String = when (t) {
        is GeminiException -> when (t.code) {
            400, 401, 403 -> "API key ya model sahi nahi lag raha (${t.code}): ${t.message}"
            404 -> "Model nahi mila. Settings me model ka naam check karo. ${t.message}"
            429 -> "Quota/limit khatam ho gayi. Thodi der baad try karo."
            else -> t.message ?: "Gemini error"
        }
        is IOException -> "Internet connection check karo."
        else -> t.message ?: "Kuch gadbad ho gayi."
    }

    override fun onCleared() {
        voice.shutdown()
        super.onCleared()
    }
}
