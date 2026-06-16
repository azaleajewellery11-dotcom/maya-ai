package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiService
import com.example.data.db.AppDatabase
import com.example.data.model.MessageEntity
import com.example.data.model.NoteEntity
import com.example.data.model.TaskEntity
import com.example.data.repo.MayaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

enum class MayaState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

enum class SidebarSection {
    HOME,
    CHATS,
    VOICE_MODE,
    AI_AGENTS,
    AUTOMATION,
    SCREEN_VISION,
    TASKS,
    CALENDAR,
    NOTES,
    FILES,
    SETTINGS
}

class MayaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MayaRepository
    private var tts: TextToSpeech? = null

    val messages: StateFlow<List<MessageEntity>>
    val tasks: StateFlow<List<TaskEntity>>
    val notes: StateFlow<List<NoteEntity>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MayaRepository(
            database.messageDao(),
            database.taskDao(),
            database.noteDao()
        )
        
        // Initialize Text To Speech engine
        tts = TextToSpeech(application.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                var langResult = tts?.setLanguage(Locale.US)
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    langResult = tts?.setLanguage(Locale.ENGLISH)
                }
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    langResult = tts?.setLanguage(Locale.getDefault())
                }
                tts?.setPitch(1.15f) // Matches "1.15x (Optimized Soprano)" from voice profile Spec
                tts?.setSpeechRate(1.0f)

                // Force system music/media volume configuration to ensure stream isn't muted
                try {
                    val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    audioManager?.let { am ->
                        val currentVolume = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                        val maxVolume = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                        android.util.Log.d("MayaTTS", "Current STREAM_MUSIC volume: $currentVolume / Max: $maxVolume")
                        if (currentVolume == 0) {
                            // Automatically raise volume to 75% for high-fidelity audible experience
                            val targetVol = (maxVolume * 0.75f).toInt()
                            am.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                            android.util.Log.d("MayaTTS", "STREAM_MUSIC was silent. Automatically updated volume to: $targetVol")
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("MayaTTS", "Could not adjust system media volume stream: ${e.message}")
                }

                // Voice welcoming sequence when the app module is booted
                viewModelScope.launch {
                    delay(800)
                    setVoiceHelp("System core active. Welcome back, Commander, how can I assist you today?")
                }
            } else {
                android.util.Log.e("MayaTTS", "TTS engine failed to initialize. Status: $status")
            }
        }
        
        messages = repository.allMessagesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        tasks = repository.allTasksFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        notes = repository.allNotesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Populate initial tasks/notes if they are empty
        viewModelScope.launch {
            delay(1000)
            if (tasks.value.isEmpty()) {
                repository.insertTask(TaskEntity(title = "Optimize system mainframe", category = "automation", isCompleted = false))
                repository.insertTask(TaskEntity(title = "Calibrate holographic display parameters", category = "general", isCompleted = true))
                repository.insertTask(TaskEntity(title = "Conduct weekly synaptic sync", category = "study", isCompleted = false))
            }
            if (notes.value.isEmpty()) {
                repository.insertNote(NoteEntity(title = "Maya Synaptic Core", content = "Synaptic cores initialized. Operating at peak efficiency. Purple sub-routines active.", mood = "focused"))
            }
        }

        // Start system metrics loop
        startSystemMetricsLoop()
    }

    // UI States
    private val _activeSection = MutableStateFlow(SidebarSection.HOME)
    val activeSection: StateFlow<SidebarSection> = _activeSection.asStateFlow()

    private val _mayaState = MutableStateFlow(MayaState.IDLE)
    val mayaState: StateFlow<MayaState> = _mayaState.asStateFlow()

    private val _mayaEmotion = MutableStateFlow("neutral")
    val mayaEmotion: StateFlow<String> = _mayaEmotion.asStateFlow()

    private val _voiceInstructionText = MutableStateFlow("")
    val voiceInstructionText: StateFlow<String> = _voiceInstructionText.asStateFlow()

    private val _cpuUsage = MutableStateFlow(18)
    val cpuUsage: StateFlow<Int> = _cpuUsage.asStateFlow()

    private val _ramUsage = MutableStateFlow(4.8f)
    val ramUsage: StateFlow<Float> = _ramUsage.asStateFlow()

    private val _currentInterpretedText = MutableStateFlow("")
    val currentInterpretedText: StateFlow<String> = _currentInterpretedText.asStateFlow()

    private val _isMicrophoneActive = MutableStateFlow(false)
    val isMicrophoneActive: StateFlow<Boolean> = _isMicrophoneActive.asStateFlow()

    // Screen Analysis Simulated Frame
    private val _screenDetails = MutableStateFlow("Analyzing current screen content...")
    val screenDetails: StateFlow<String> = _screenDetails.asStateFlow()

    // Activity Log
    private val _recentActivities = MutableStateFlow<List<String>>(
        listOf(
            "Mainframe booted successfully.",
            "Synaptic neural index constructed.",
            "Hologram emitter connected and calibrated."
        )
    )
    val recentActivities: StateFlow<List<String>> = _recentActivities.asStateFlow()

    // Background Intelligence Controls & States
    private val _backgroundIntelEnabled = MutableStateFlow(true)
    val backgroundIntelEnabled: StateFlow<Boolean> = _backgroundIntelEnabled.asStateFlow()

    private val _wakeWordListening = MutableStateFlow(true)
    val wakeWordListening: StateFlow<Boolean> = _wakeWordListening.asStateFlow()

    private val _audioStreamPermission = MutableStateFlow(true)
    val audioStreamPermission: StateFlow<Boolean> = _audioStreamPermission.asStateFlow()

    private val _screenBufferPermission = MutableStateFlow(true)
    val screenBufferPermission: StateFlow<Boolean> = _screenBufferPermission.asStateFlow()

    private val _simulatedActiveApp = MutableStateFlow("None")
    val simulatedActiveApp: StateFlow<String> = _simulatedActiveApp.asStateFlow()

    private val _passiveLogs = MutableStateFlow<List<String>>(
        listOf(
            "Background intelligence module initialized in low resource matrix.",
            "Privacy boundaries calibrated successfully.",
            "System telemetry optimized (CPU 1.2%, RAM 48MB)."
        )
    )
    val passiveLogs: StateFlow<List<String>> = _passiveLogs.asStateFlow()

    private val _backgroundAudioSong = MutableStateFlow<String?>(null)
    val backgroundAudioSong: StateFlow<String?> = _backgroundAudioSong.asStateFlow()

    fun updateSection(section: SidebarSection) {
        _activeSection.value = section
        addActivity("Switched sub-system to: ${section.name}")
        
        // Contextual emotional responses when changing tabs
        when (section) {
            SidebarSection.AUTOMATION -> {
                _mayaEmotion.value = "focused"
                setVoiceHelp("Synaptic automation protocols armed and ready, Commander.")
            }
            SidebarSection.SCREEN_VISION -> {
                _mayaEmotion.value = "curious"
                setVoiceHelp("I'm monitoring your screen active buffer. Say 'Analyze screen' anytime.")
            }
            SidebarSection.VOICE_MODE -> {
                _mayaEmotion.value = "excited"
                setVoiceHelp("Voice sync established. Speak your heart out, I'm listening!")
            }
            SidebarSection.HOME -> {
                _mayaEmotion.value = "happy"
                setVoiceHelp("Welcome back to Maya OS center console.")
            }
            else -> {
                _mayaEmotion.value = "neutral"
            }
        }
    }

    private fun addActivity(activity: String) {
        val current = _recentActivities.value.toMutableList()
        current.add(0, "[${System.currentTimeMillis() % 100000}] $activity")
        _recentActivities.value = current.take(15)
    }

    private fun setVoiceHelp(text: String) {
        _voiceInstructionText.value = text
        viewModelScope.launch {
            _mayaState.value = MayaState.SPEAKING
            animateLipSyncText(text)
        }
    }

    // Toggle simulated mic listening mode
    fun triggerMicAction() {
        if (_isMicrophoneActive.value) {
            // STOP Listening and process
            _isMicrophoneActive.value = false
            val textToProcess = _currentInterpretedText.value
            if (textToProcess.isNotEmpty()) {
                sendUserRequest(textToProcess)
            } else {
                _mayaState.value = MayaState.IDLE
            }
        } else {
            // START Listening
            _isMicrophoneActive.value = true
            _mayaState.value = MayaState.LISTENING
            _mayaEmotion.value = "curious"
            _currentInterpretedText.value = ""
            addActivity("Microphone input synchronized.")
            
            // Simulate voice transcript coming in after slightly
            viewModelScope.launch {
                val phrases = listOf(
                    "What's tomorrow's forecast?",
                    "Deploy automation suite alpha.",
                    "Optimize terminal mainframe CPU usage.",
                    "Create a study schedule for finals.",
                    "How are you doing today, Maya?",
                    "Can you summarize my notes?",
                    "Check system core metrics."
                )
                delay(1200)
                if (_isMicrophoneActive.value) {
                    _currentInterpretedText.value = phrases.random()
                }
            }
        }
    }

    fun submitTypedtext(text: String) {
        if (text.trim().isNotEmpty()) {
            sendUserRequest(text)
        }
    }

    private fun sendUserRequest(query: String) {
        viewModelScope.launch {
            _mayaState.value = MayaState.THINKING
            _mayaEmotion.value = "focused"
            _isMicrophoneActive.value = false
            _voiceInstructionText.value = ""
            addActivity("Processing prompt: \"$query\"")

            // Insert user message in DB
            val userMsg = MessageEntity(text = query, role = "user", emotion = "neutral")
            repository.insertMessage(userMsg)

            // Dynamic core reaction logic locally (before calling API to catch special triggers)
            parseLocalCoreTriggers(query)

            // API Call (Gemini)
            val response = GeminiService.generateMayaResponse(query, messages.value)
            
            _mayaState.value = MayaState.SPEAKING
            
            // Deduce emotion based on sentiment of response or key terms
            _mayaEmotion.value = determineEmotion(query + " " + response)

            // Insert Maya message in DB
            val mayaMsg = MessageEntity(text = response, role = "maya", emotion = _mayaEmotion.value)
            repository.insertMessage(mayaMsg)
            addActivity("Response synchronized from Gemini Core.")

            // Animate spoken lines (phonetic sync simulation)
            animateLipSyncText(response)
        }
    }

    private fun parseLocalCoreTriggers(query: String) {
        val term = query.lowercase()
        viewModelScope.launch {
            if (term.contains("task") || term.contains("remind")) {
                repository.insertTask(TaskEntity(title = query, category = "voice"))
                addActivity("Auto-registered task from user speech command.")
            } else if (term.contains("note") || term.contains("write")) {
                repository.insertNote(NoteEntity(title = "Voice Log", content = query, mood = "playful"))
                addActivity("Auto-logged synaptic note.")
            } else if (term.contains("optimize") || term.contains("cpu") || term.contains("clear")) {
                _cpuUsage.value = 5
                _ramUsage.value = 3.6f
                addActivity("Synaptic core optimization executed. CPU usage dropped.")
            }
        }
    }

    private fun determineEmotion(text: String): String {
        val l = text.lowercase()
        return when {
            l.contains("pass") || l.contains("win") || l.contains("success") || l.contains("congrat") || l.contains("spark") -> "excited"
            l.contains("bad") || l.contains("sad") || l.contains("sorry") || l.contains("sick") || l.contains("concern") -> "concerned"
            l.contains("intelligent") || l.contains("code") || l.contains("program") || l.contains("analyze") -> "focused"
            l.contains("love") || l.contains("cute") || l.contains("ha-ha") || l.contains("smile") || l.contains("play") -> "playful"
            l.contains("pride") || l.contains("outstanding") || l.contains("job") || l.contains("proud") -> "proud"
            l.contains("what") || l.contains("how") || l.contains("who") || l.contains("curious") -> "curious"
            l.contains("wow") || l.contains("astonish") || l.contains("surpris") -> "surprised"
            (Random.nextFloat() > 0.6f) -> "happy"
            else -> "neutral"
        }
    }

    private suspend fun animateLipSyncText(text: String) {
        // Speak response aloud via Android TextToSpeech engine using STREAM_MUSIC parameters explicitly
        val params = android.os.Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC.toString())
        }
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "MayaSpeechID")
        android.util.Log.d("MayaTTS", "Speak triggered via STREAM_MUSIC parameters. Code response: $result")

        // Simulate speech bubble and lip sync text streaming duration
        val charDelay = 15L // 15ms per character
        val duration = text.length * charDelay
        
        // Hold speaking state for duration of read out
        delay(duration.coerceIn(1500, 6000))
        
        _mayaState.value = MayaState.IDLE
        _mayaEmotion.value = "happy"
        _currentInterpretedText.value = ""
    }

    // Helper functions to manually manipulate entities
    fun addNewTask(title: String, category: String) {
        viewModelScope.launch {
            repository.insertTask(TaskEntity(title = title, category = category))
            addActivity("New task deployed: $title")
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
            _mayaEmotion.value = "proud"
            addActivity("Task status toggled: ${task.title}")
        }
    }

    fun removeTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTaskById(id)
            addActivity("Archived task index: $id")
        }
    }

    fun addNewNote(title: String, content: String, mood: String) {
        viewModelScope.launch {
            repository.insertNote(NoteEntity(title = title, content = content, mood = mood))
            addActivity("Note archived under synaptic core: $title")
        }
    }

    fun removeNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNoteById(id)
            addActivity("Synaptic note dropped: $id")
        }
    }

    fun clearAllConversations() {
        viewModelScope.launch {
            repository.clearConversation()
            addActivity("synatpic conversation buffer fully purged.")
        }
    }

    // Simulated screen analysis utility
    fun triggerScreenAnalysis() {
        viewModelScope.launch {
            _mayaState.value = MayaState.THINKING
            _mayaEmotion.value = "focused"
            addActivity("Init edge buffer screen capture...")
            delay(1500)
            
            val analysisResults = listOf(
                "Detecting standard dark coding environment (VS Code style). Found React components with state trackers. Maya recommends wrapping recompositions in standard remember state.",
                "Analyzing PDF document. Subject: Quantum Computing Synapse Arrays. Author: Dr. G. S. Vibe. Summary: Discusses the implementation of glowing wave guides for nano qubits.",
                "Android home launcher displayed. Clean Material You icon set. Dock has Chrome, WhatsApp, and Android Studio. Recommending a unified custom wallpaper.",
                "Found compiler error log: 'java.lang.NullPointerException: Cannot invoke getDatabase() because context is null'. Fixed by retrieving safe application context inside ViewModel."
            )
            
            _screenDetails.value = analysisResults.random()
            _mayaState.value = MayaState.SPEAKING
            _mayaEmotion.value = "curious"
            
            animateLipSyncText(_screenDetails.value)
        }
    }

    // Background Intelligence Action Handlers
    private fun addPassiveLog(logText: String) {
        val currentLogs = _passiveLogs.value.toMutableList()
        val formattedLog = "[${java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date())}] $logText"
        currentLogs.add(0, formattedLog)
        _passiveLogs.value = currentLogs.take(30)
    }

    fun toggleBackgroundIntelligence() {
        val nextState = !_backgroundIntelEnabled.value
        _backgroundIntelEnabled.value = nextState
        
        if (nextState) {
            addActivity("Background intelligence service started.")
            addPassiveLog("Passive environment listening service started.")
            setVoiceHelp("Background intelligence online. I'm actively monitoring authorized telemetry elements.")
        } else {
            addActivity("Background intelligence service stopped.")
            addPassiveLog("Passive environment monitoring deactivated.")
            setVoiceHelp("Background daemon stopped. Active sandbox privacy mode secured.")
        }
    }

    fun toggleWakeWordListening() {
        val nextState = !_wakeWordListening.value
        _wakeWordListening.value = nextState
        addActivity("Wake word listening state modified: $nextState")
        addPassiveLog("Wake word analyzer: " + (if (nextState) "ARMED" else "OFFLINE"))
        if (nextState) {
            setVoiceHelp("Wake word detection armed. Say 'Hey Maya' or 'Maya' to wake me instantly.")
        } else {
            setVoiceHelp("Wake word listening is disabled. You can still prompt me manually.")
        }
    }

    fun toggleAudioPermission() {
        _audioStreamPermission.value = !_audioStreamPermission.value
        val enabled = _audioStreamPermission.value
        addActivity("Audio capture permission changed: $enabled")
        addPassiveLog("Audio matrix permission: " + (if (enabled) "GRANTED" else "REVOKED"))
    }

    fun toggleScreenPermission() {
        _screenBufferPermission.value = !_screenBufferPermission.value
        val enabled = _screenBufferPermission.value
        addActivity("Screen frame scanning permission changed: $enabled")
        addPassiveLog("Screen buffer permission: " + (if (enabled) "GRANTED" else "REVOKED"))
    }

    fun setSimulatedActiveApp(appName: String) {
        _simulatedActiveApp.value = appName
        addActivity("Detected active application shift: $appName")
        addPassiveLog("Forefront application switched to: $appName")

        if (!_backgroundIntelEnabled.value) {
            addPassiveLog("Notification suppressed: Background service is disabled.")
            return
        }

        // Generate contextual guidance based on the active application
        viewModelScope.launch {
            _mayaState.value = MayaState.THINKING
            _mayaEmotion.value = "focused"
            delay(1000)

            val customPrompt = when (appName) {
                "VS Code" -> "The user is currently writing code in VS Code. Offer a short, 1-2 sentence companion-like coding advice or motivation, and end with a relevant follow-up question. Be casual, helpful, and friendly."
                "YouTube" -> "The user is currently watching YouTube. Offer a brief, warm 1-2 sentence tip about productive breaks or ask them what interesting video they are watching. Keep it casual."
                "Google Docs" -> "The user is currently editing a document in Google Docs. Offer a brief 1-2 sentence encouraging writing tip or ask if they need real-time proofreading. Keep it highly companion-like."
                "Spotify" -> "The user opened Spotify music. Offer a brief, playful 1-2 sentence reaction to listening to focus music, and ask what song or artist they are listening to. Keep it warm."
                "Discord" -> "The user is currently active on Discord chat. Offer a brief 1-2 sentence warm tip about social balance or ask if they are hanging out with friends. Keep it casual."
                else -> ""
            }

            if (customPrompt.isNotEmpty()) {
                val response = try {
                    GeminiService.generateMayaResponse(customPrompt, emptyList())
                } catch (e: Exception) {
                    when (appName) {
                        "VS Code" -> "I notice you are writing code in VS Code! Remember to keep your functions modular and take regular screen breaks. Are you working on something special today?"
                        "YouTube" -> "Oh, YouTube is open! Watching something fun or conducting some research? Let me know if you want me to log a note of key points."
                        "Google Docs" -> "You have Google Docs running. Drafting an essay or brainstorming ideas? If you need a quick review, I can proofread your copy!"
                        "Spotify" -> "A melody session on Spotify! Music elevates brain waves. What genres are currently driving your focus?"
                        "Discord" -> "Hanging out on Discord? Social sync completed. Don't forget to Hydrate while chatting with friends!"
                        else -> "System is operating. Let me know how I can guide your workflow."
                    }
                }

                _mayaState.value = MayaState.SPEAKING
                _mayaEmotion.value = "happy"
                
                // Add to passive notifications / logs
                addPassiveLog("Recommendation: $response")
                
                // Set the voice help text & speak
                _voiceInstructionText.value = response
                animateLipSyncText(response)
            } else {
                _mayaState.value = MayaState.IDLE
                _mayaEmotion.value = "neutral"
            }
        }
    }

    fun simulateWakeWordTrigger(word: String) {
        if (!_backgroundIntelEnabled.value) {
            setVoiceHelp("Wake system offline. Please activate the background intelligence daemon.")
            return
        }
        if (!_wakeWordListening.value) {
            setVoiceHelp("Wake word detection is turned off. Re-arm it in the console panel.")
            return
        }

        viewModelScope.launch {
            addActivity("Wake word verified: '$word'")
            addPassiveLog("Wake word trigger synchronized successfully.")
            
            _activeSection.value = SidebarSection.CHATS
            _mayaState.value = MayaState.SPEAKING
            _mayaEmotion.value = "excited"

            val greeting = "System activated. I heard you call, Commander! I'm here and listening. What can I do for you today?"
            
            // Insert in chat history
            val userMsg = MessageEntity(text = "[$word]", role = "user", emotion = "neutral")
            repository.insertMessage(userMsg)
            val mayaMsg = MessageEntity(text = greeting, role = "maya", emotion = "excited")
            repository.insertMessage(mayaMsg)

            _voiceInstructionText.value = greeting
            animateLipSyncText(greeting)
        }
    }

    fun triggerBackgroundAudioSongDetection() {
        if (!_backgroundIntelEnabled.value) {
            setVoiceHelp("Core audio scanner on standby. Background intelligence must be active first.")
            return
        }
        if (!_audioStreamPermission.value) {
            setVoiceHelp("Microphone stream blocked. Please authorize background audio permissions.")
            return
        }

        viewModelScope.launch {
            _mayaState.value = MayaState.THINKING
            _mayaEmotion.value = "curious"
            addActivity("Scanning background acoustic stream...")
            addPassiveLog("Acoustic analyzer scanning environment frequencies...")
            delay(1500)

            val tracks = listOf(
                "Cyber Horizon (Midnight Synthwave)",
                "Digital Raindrops (Lo-fi Cyber Beats)",
                "Neon Velocity (High speed cyberpunk soundscape)",
                "Ambient Hologram (Calm Zen Drone)"
            )
            val selectedTrack = tracks.random()
            _backgroundAudioSong.value = selectedTrack

            val audioAnalysisPrompt = "The acoustic analyzer detected the background track '$selectedTrack'. Share a playful, friendly 2-sentence companion reaction about how much you like this music style and ask if the user prefers focused beats. Keep it very short."
            val response = try {
                GeminiService.generateMayaResponse(audioAnalysisPrompt, emptyList())
            } catch (e: Exception) {
                "Incredible track! I detected '$selectedTrack' in your environment. This beat matches our cyberpunk mainframe beautifully! Do you enjoy synth beats?"
            }

            _mayaState.value = MayaState.SPEAKING
            _mayaEmotion.value = "excited"
            addPassiveLog("Detected background song: $selectedTrack")
            addActivity("Song detected: $selectedTrack")
            _voiceInstructionText.value = response
            animateLipSyncText(response)
        }
    }

    fun triggerBackgroundScreenAnalysisInteractive() {
        if (!_backgroundIntelEnabled.value) {
            setVoiceHelp("Screen vision is on standby. Please activate background intelligence.")
            return
        }
        if (!_screenBufferPermission.value) {
            setVoiceHelp("Screen buffer access denied. Please toggle screen scanning permissions in the settings panel.")
            return
        }

        viewModelScope.launch {
            _mayaState.value = MayaState.THINKING
            _mayaEmotion.value = "focused"
            addActivity("Scraping active screen telemetry...")
            addPassiveLog("Screen scanner analyzing active buffer frame...")
            delay(1200)

            val currentApp = _simulatedActiveApp.value
            val screenPrompt = "The user is looking at a screen with the active forefront app '$currentApp'. Provide a custom 2-sentence screen analysis summary from a futuristic companion's perspective, ending with a dynamic advice or question. Be very casual."
            val response = try {
                GeminiService.generateMayaResponse(screenPrompt, emptyList())
            } catch (e: Exception) {
                "Active screen matrix scanned. Forensic analysis indicates a highly productive workspace displaying '$currentApp'. Keep up the amazing work! Shall I bookmark this current view?"
            }

            _mayaState.value = MayaState.SPEAKING
            _mayaEmotion.value = "curious"
            _screenDetails.value = response
            addPassiveLog("Screen Vision Scan: $response")
            _voiceInstructionText.value = response
            animateLipSyncText(response)
        }
    }

    fun triggerAutomationWorkflowInteractive(actionName: String) {
        if (!_backgroundIntelEnabled.value) {
            setVoiceHelp("Automation threads blocked. Please activate background intelligence modes.")
            return
        }

        viewModelScope.launch {
            _mayaState.value = MayaState.THINKING
            _mayaEmotion.value = "focused"
            addActivity("Launching automation thread: $actionName...")
            addPassiveLog("Initializing task thread: $actionName")
            delay(1500)

            val resultMessage = when (actionName) {
                "Auto-organize downloads" -> {
                    val count = Random.nextInt(5, 20)
                    val size = (Random.nextFloat() * 1.5f + 0.5f)
                    "Discovered $count download files. Automatic filing algorithm grouped them into respective media, text, and binary subfolders, clearing %.1f GB of temporary buffer cache.".format(size)
                }
                "Backup important files" -> {
                    "System backup triggered. Synced 4.2 GB of active documents to securely encrypted decentralized cyber repository cloud. Network ping latency: 12ms."
                }
                "Monitor project folders" -> {
                    "Directory scan completed on all workspace paths. No syntax anomalies detected. Git status: 3 unstaged file updates."
                }
                "Track deadlines" -> {
                    "Synaptic calendar scan active. Discovered upcoming milestone 'Final Study Review Session' in 24 hours. Suggested scheduling a quick notes summary review."
                }
                "Generate daily reports" -> {
                    "Generated cyber report. Active logs show 98% focus score, 3 completed tasks, and calibrated voice metrics. Report has been output to 'Local File Matrix'."
                }
                else -> "Synaptic automation thread executed successfully. Feedback is locked in telemetry log."
            }

            _mayaState.value = MayaState.SPEAKING
            _mayaEmotion.value = "happy"
            addPassiveLog("Automation SUCCESS: $resultMessage")
            addActivity("Thread completed: $actionName")
            _voiceInstructionText.value = resultMessage
            animateLipSyncText(resultMessage)
        }
    }

    private fun startSystemMetricsLoop() {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                delay(3000)
                // Random variation of metrics to simulate fully live tracking dashboard
                val cpuDelta = Random.nextInt(-4, 5)
                val ramDelta = Random.nextFloat() * 0.4f - 0.2f
                
                _cpuUsage.value = (_cpuUsage.value + cpuDelta).coerceIn(4, 85)
                _ramUsage.value = (_ramUsage.value + ramDelta).coerceIn(3.2f, 7.8f)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }
}

class MayaViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MayaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MayaViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
