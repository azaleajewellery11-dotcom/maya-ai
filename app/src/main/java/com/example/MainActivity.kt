package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MessageEntity
import com.example.data.model.NoteEntity
import com.example.data.model.TaskEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MayaState
import com.example.ui.viewmodel.MayaViewModel
import com.example.ui.viewmodel.SidebarSection
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.foundation.BorderStroke

class MainActivity : ComponentActivity() {

    private val viewModel: MayaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SpaceDark)
                ) { innerPadding ->
                    MayaDashboardScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MayaDashboardScreen(
    viewModel: MayaViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val activeSection by viewModel.activeSection.collectAsStateWithLifecycle()
    val mayaState by viewModel.mayaState.collectAsStateWithLifecycle()
    val emotion by viewModel.mayaEmotion.collectAsStateWithLifecycle()
    val voiceHelpText by viewModel.voiceInstructionText.collectAsStateWithLifecycle()
    val cpuUsage by viewModel.cpuUsage.collectAsStateWithLifecycle()
    val ramUsage by viewModel.ramUsage.collectAsStateWithLifecycle()
    val activities by viewModel.recentActivities.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val isMicActive by viewModel.isMicrophoneActive.collectAsStateWithLifecycle()
    val rawSpeechInput by viewModel.currentInterpretedText.collectAsStateWithLifecycle()
    val screenAnalysisResult by viewModel.screenDetails.collectAsStateWithLifecycle()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceDark)
            .drawBehind {
                val w = this.size.width
                val h = this.size.height
                val minDiameter = this.size.minDimension
                
                // Top/Left radiant purple ambient node matching HTML bg-purple-600/10 blur
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x209333EA), Color.Transparent),
                        center = Offset(w * 0.25f, h * 0.25f),
                        radius = minDiameter * 0.65f
                    ),
                    center = Offset(w * 0.25f, h * 0.25f),
                    radius = minDiameter * 0.65f
                )
                // Bottom/Right vibrant blue ambient node matching HTML bg-blue-600/10 blur
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1C2563EB), Color.Transparent),
                        center = Offset(w * 0.75f, h * 0.75f),
                        radius = minDiameter * 0.75f
                    ),
                    center = Offset(w * 0.75f, h * 0.75f),
                    radius = minDiameter * 0.75f
                )
            }
    ) {
        val width = maxWidth

        if (width >= 1000.dp) {
            // LARGE SCREEN: GORGEOUS 3-COLUMN DESKTOP OS LAYOUT
            Row(modifier = Modifier.fillMaxSize()) {
                // Column 1: Left Navigation Sidebar
                LeftNavigationSidebar(
                    currentSection = activeSection,
                    onSectionSelected = { viewModel.updateSection(it) },
                    activities = activities,
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .background(TerminalBlack)
                        .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(0.dp))
                )

                // Column 2: Center Focus (Dynamic Section Display + Maya Head Anchor)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TopStatusBar(mayaState = mayaState)
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            // Focus Display container
                            Box(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .fillMaxHeight()
                                    .padding(end = 12.dp)
                            ) {
                                ActiveSubmoduleContent(
                                    section = activeSection,
                                    viewModel = viewModel,
                                    messages = messages,
                                    tasks = tasks,
                                    notes = notes,
                                    screenAnalysisResult = screenAnalysisResult
                                )
                            }

                            // Central Maya Avatar Anchor - Always Visible!
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                MayaLiveAvatar(mayaState = mayaState, emotion = emotion)
                                Spacer(modifier = Modifier.height(10.dp))
                                InteractiveConversationBanner(
                                    mayaState = mayaState,
                                    voiceHelpText = voiceHelpText,
                                    messages = messages
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    BottomMicrophonePanel(
                        viewModel = viewModel,
                        mayaState = mayaState,
                        isMicActive = isMicActive,
                        rawSpeechInput = rawSpeechInput
                    )
                }

                // Column 3: Right Sidebar widgets
                RightWidgetsSidebar(
                    cpuUsage = cpuUsage,
                    ramUsage = ramUsage,
                    tasks = tasks,
                    onSelectAction = { command -> viewModel.submitTypedtext(command) },
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight()
                        .background(TerminalBlack)
                        .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(0.dp))
                )
            }
        } else if (width >= 620.dp) {
            // MEDIUM SCREEN: 2-COLUMN TABLET LAYOUT
            Row(modifier = Modifier.fillMaxSize()) {
                LeftNavigationSidebar(
                    currentSection = activeSection,
                    onSectionSelected = { viewModel.updateSection(it) },
                    activities = activities,
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight()
                        .background(TerminalBlack)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TopStatusBar(mayaState = mayaState)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(end = 8.dp)
                        ) {
                            ActiveSubmoduleContent(
                                section = activeSection,
                                viewModel = viewModel,
                                messages = messages,
                                tasks = tasks,
                                notes = notes,
                                screenAnalysisResult = screenAnalysisResult
                            )
                        }

                        Column(
                            modifier = Modifier
                                .width(280.dp)
                                .fillMaxHeight()
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            MayaLiveAvatar(mayaState = mayaState, emotion = emotion)
                            Spacer(modifier = Modifier.height(6.dp))
                            InteractiveConversationBanner(
                                mayaState = mayaState,
                                voiceHelpText = voiceHelpText,
                                messages = messages
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    BottomMicrophonePanel(
                        viewModel = viewModel,
                        mayaState = mayaState,
                        isMicActive = isMicActive,
                        rawSpeechInput = rawSpeechInput
                    )
                }
            }
        } else {
            // COMPACT MOBILE SCREEN: OPTIMIZED PORTRAIT EXPERIENCE
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TopStatusBar(mayaState = mayaState)
                
                // Active Section selection tabs (swipeable flat list)
                ScrollableNavigationTabs(
                    currentSection = activeSection,
                    onSectionSelected = { viewModel.updateSection(it) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (activeSection == SidebarSection.HOME) {
                        // Portrait Focus: Centered Avatar, speech bubbles, and brief widgets
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Spacer(modifier = Modifier.height(10.dp))
                            MayaLiveAvatar(mayaState = mayaState, emotion = emotion)
                            InteractiveConversationBanner(
                                mayaState = mayaState,
                                voiceHelpText = voiceHelpText,
                                messages = messages
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            // Brief telemetry summary
                            SystemMetricsWidget(cpuUsage = cpuUsage, ramUsage = ramUsage)
                        }
                    } else {
                        // Display active tab content (Chats, Tasks, screen analysis).
                        // Maya continues to assist from a small flying floating corner chip!
                        Box(modifier = Modifier.fillMaxSize()) {
                            ActiveSubmoduleContent(
                                section = activeSection,
                                viewModel = viewModel,
                                messages = messages,
                                tasks = tasks,
                                notes = notes,
                                screenAnalysisResult = screenAnalysisResult
                            )
                            
                            // Flying floating avatar shortcut in bottom-right so she remains accessible
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(GlassBg)
                                    .border(2.dp, BrightPurple, CircleShape)
                                    .clickable { viewModel.updateSection(SidebarSection.HOME) },
                                contentAlignment = Alignment.Center
                            ) {
                                MayaLiveAvatar(
                                    mayaState = mayaState,
                                    emotion = emotion,
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                BottomMicrophonePanel(
                    viewModel = viewModel,
                    mayaState = mayaState,
                    isMicActive = isMicActive,
                    rawSpeechInput = rawSpeechInput
                )
            }
        }
    }
}

@Composable
fun TopStatusBar(
    mayaState: MayaState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = when (mayaState) {
                            MayaState.LISTENING -> CyberCyan
                            MayaState.THINKING -> NeonPink
                            MayaState.SPEAKING -> BrightPurple
                            MayaState.IDLE -> NeonGreen
                        },
                        shape = CircleShape
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "MAYA SYSTEM PROTOCOL v4.9",
                color = TextLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = "Wifi online",
                tint = CyberCyan,
                modifier = Modifier.size(16.dp)
            )
            Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = "Syncing devices",
                tint = GlowViolet,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "SYSTEM SAFE",
                color = NeonGreen,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LeftNavigationSidebar(
    currentSection: SidebarSection,
    onSectionSelected: (SidebarSection) -> Unit,
    activities: List<String>,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavigationItem("Home Console", Icons.Default.Home, SidebarSection.HOME),
        NavigationItem("Synaptic Chats", Icons.Default.Chat, SidebarSection.CHATS),
        NavigationItem("Voice Sync Profile", Icons.Default.SettingsVoice, SidebarSection.VOICE_MODE),
        NavigationItem("Screen Vision Scanner", Icons.Default.PhotoCamera, SidebarSection.SCREEN_VISION),
        NavigationItem("Agent Workflows", Icons.Default.SmartToy, SidebarSection.AI_AGENTS),
        NavigationItem("Core Automation", Icons.Default.PlayForWork, SidebarSection.AUTOMATION),
        NavigationItem("Schedule Tasks", Icons.Default.CheckBox, SidebarSection.TASKS),
        NavigationItem("Mind Ledger Notes", Icons.Default.StickyNote2, SidebarSection.NOTES),
        NavigationItem("Local File Matrix", Icons.Default.FolderOpen, SidebarSection.FILES),
        NavigationItem("Console Profiles", Icons.Default.Fingerprint, SidebarSection.SETTINGS)
    )

    Column(
        modifier = modifier
            .padding(12.dp)
    ) {
        // Logo / Title Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "MAYA OS LOGO",
                tint = BrightPurple,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "MAYA AI OS",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "CYBERNETIC COGNITION",
                    color = TextSoft,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(color = BorderPurple.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(10.dp))

        // Navigation Items
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(items) { item ->
                val selected = currentSection == item.section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) BorderPurple.copy(alpha = 0.4f) else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (selected) BorderPurple else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSectionSelected(item.section) }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                        .testTag("sidebar_btn_${item.label.lowercase().replace(" ", "_")}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) NeonPink else GlowViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.label,
                        color = if (selected) Color.White else TextLight,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        // Static Telemetry display at left bottom
        TerminalActivityLog(activities = activities)
    }
}

data class NavigationItem(
    val label: String,
    val icon: ImageVector,
    val section: SidebarSection
)

@Composable
fun ScrollableNavigationTabs(
    currentSection: SidebarSection,
    onSectionSelected: (SidebarSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        TabItem("Home", SidebarSection.HOME),
        TabItem("Chats", SidebarSection.CHATS),
        TabItem("Vision", SidebarSection.SCREEN_VISION),
        TabItem("Tasks", SidebarSection.TASKS),
        TabItem("Notes", SidebarSection.NOTES),
        TabItem("Console", SidebarSection.SETTINGS)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(GlassBg)
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        tabs.forEach { tab ->
            val selected = currentSection == tab.section
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) BorderPurple.copy(alpha = 0.6f) else Color.Transparent)
                    .clickable { onSectionSelected(tab.section) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.label,
                    color = if (selected) Color.White else TextSoft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

data class TabItem(val label: String, val section: SidebarSection)

@Composable
fun RightWidgetsSidebar(
    cpuUsage: Int,
    ramUsage: Float,
    tasks: List<TaskEntity>,
    onSelectAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Core diagnostic widget
        SystemMetricsWidget(cpuUsage = cpuUsage, ramUsage = ramUsage)

        // Weather widget
        HolographicWeatherWidget()

        // Quick Actions Grid
        QuickActionGrid(onSelectAction = onSelectAction)

        // Quick checklist of active chores
        val activeTasks = tasks.filter { !it.isCompleted }
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassBg),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, BorderPurple.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "ACTIVE SYNC CHAINS",
                    color = GlowViolet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (activeTasks.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ALL THREADS RESOLVED.",
                            color = NeonGreen,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(activeTasks.take(4)) { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(TerminalBlack)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(NeonPink, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = task.title,
                                    color = TextLight,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveConversationBanner(
    mayaState: MayaState,
    voiceHelpText: String,
    messages: List<MessageEntity>,
    modifier: Modifier = Modifier
) {
    val lastMayaMsg = messages.lastOrNull { it.role == "maya" }?.text
    
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassBg),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .border(1.dp, BorderPurple.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Text displays depending on whether she is currently talking or idling
            val bannerContent = when {
                mayaState == MayaState.SPEAKING && !lastMayaMsg.isNullOrEmpty() -> lastMayaMsg
                mayaState == MayaState.THINKING -> "Consulting synaptic database... Processing."
                mayaState == MayaState.LISTENING -> "Calibrating microphone nodes... Listening, Commander."
                else -> voiceHelpText.ifEmpty { "Awaiting command parameters. Touch raw microphone down below to vocalize instructions." }
            }

            Text(
                text = bannerContent,
                color = TextLight,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun BottomMicrophonePanel(
    viewModel: MayaViewModel,
    mayaState: MayaState,
    isMicActive: Boolean,
    rawSpeechInput: String,
    modifier: Modifier = Modifier
) {
    var typedText by remember { mutableStateOf("") }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TerminalBlack)
            .border(1.dp, BorderPurple, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // High fidelity audio floating waves
        AnimatedVoiceWaveform(mayaState = mayaState)
        Spacer(modifier = Modifier.height(4.dp))

        if (isMicActive) {
            Text(
                text = rawSpeechInput.ifEmpty { "Vocal spectrum calibrating..." },
                color = CyberCyan,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Keyboard Text Input field for alternate interaction
            TextField(
                value = typedText,
                onValueChange = { typedText = it },
                placeholder = { Text("Command Maya...", color = TextSoft, fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GlassBg,
                    unfocusedContainerColor = GlassBg,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("command_input_field"),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (typedText.isNotEmpty()) {
                                viewModel.submitTypedtext(typedText)
                                typedText = ""
                            }
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = NeonPink
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.width(16.dp))

            // GIANT GLOWING MICROPHONE TRIGGER BUTTON
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = if (isMicActive) listOf(CyberCyan, CyberPurple) else listOf(
                                BrightPurple,
                                TerminalBlack
                            )
                        )
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                    .clickable { viewModel.triggerMicAction() }
                    .testTag("microphone_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isMicActive) Icons.Default.Square else Icons.Default.Mic,
                    contentDescription = "Trigger Speech Synapse",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
fun ActiveSubmoduleContent(
    section: SidebarSection,
    viewModel: MayaViewModel,
    messages: List<MessageEntity>,
    tasks: List<TaskEntity>,
    notes: List<NoteEntity>,
    screenAnalysisResult: String,
    modifier: Modifier = Modifier
) {
    when (section) {
        SidebarSection.CHATS -> {
            ChatsModule(messages = messages, onPurgeHistory = { viewModel.clearAllConversations() })
        }
        SidebarSection.SCREEN_VISION -> {
            ScreenVisionModule(
                analysisResult = screenAnalysisResult,
                onTriggerScan = { viewModel.triggerScreenAnalysis() }
            )
        }
        SidebarSection.TASKS -> {
            TasksModule(
                tasks = tasks,
                onAddTask = { title, cat -> viewModel.addNewTask(title, cat) },
                onToggleComplete = { viewModel.toggleTaskCompletion(it) },
                onDeleteTask = { viewModel.removeTask(it) }
            )
        }
        SidebarSection.NOTES -> {
            NotesModule(
                notes = notes,
                onAddNote = { title, desc, tag -> viewModel.addNewNote(title, desc, tag) },
                onDeleteNote = { viewModel.removeNote(it) }
            )
        }
        SidebarSection.AI_AGENTS -> {
            AgentWorkflowsModule(
                onExecutePreset = { prompt -> viewModel.submitTypedtext(prompt) }
            )
        }
        SidebarSection.AUTOMATION -> {
            CoreAutomationModule(viewModel)
        }
        SidebarSection.VOICE_MODE -> {
            VoiceModeProfileModule()
        }
        SidebarSection.FILES -> {
            LocalFileMatrixModule()
        }
        SidebarSection.CALENDAR -> {
            CalendarSection()
        }
        SidebarSection.SETTINGS -> {
            ConsoleProfilesSettingsModule()
        }
        else -> {
            // Default welcome console
            HomeConsoleGreetings()
        }
    }
}

// ------ MODULE 1: HOME WELCOME CONSOLE ------
@Composable
fun HomeConsoleGreetings() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Welcome back, Commander azaleajewellery11",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SYSTEM ACTIVE DIRECTORY INTRODUCES: MAYA OS",
                color = GlowViolet,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Your futuristic virtual digital girl is synchronized. Make voice calls, trigger operating scripts, run automatic screenshot audits, and document notes with robust persistence.",
                color = TextLight,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "COMMUNICATION NODE INTEGRATION",
                color = GlowViolet,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            BulletTextLine("Real-time generative reasoning powered safely by Gemini-3.5-Flash Core.")
            BulletTextLine("Holographic adaptive Live2D-inspired avatar with reactive physical expressions.")
            BulletTextLine("Local encrypted Room database persisting logs, reminder workflows, and memories.")
        }
        
        Card(
            colors = CardDefaults.cardColors(containerColor = TerminalBlack),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mainframe secured with full user permissions. All nodes synchronized successfully.",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun BulletTextLine(text: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = "▶", color = NeonPink, fontSize = 10.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, color = TextLight, fontSize = 11.sp)
    }
}

// ------ MODULE 2: REPL SYNAPTIC CHATS ------
@Composable
fun ChatsModule(
    messages: List<MessageEntity>,
    onPurgeHistory: () -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Scroll to bottom when message comes in
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = NeonPink, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SYNAPTIC CONVERSATION FEED",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            IconButton(
                onClick = onPurgeHistory,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Purge Conversation", tint = NeonPink)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(10.dp))

        if (messages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SYNAPTIC CHAT BUFFER IS EMPTY.\nSay 'Hello' or type a command below to prompt Maya.",
                    color = TextSoft,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    val isUser = message.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isUser) 12.dp else 2.dp,
                                bottomEnd = if (isUser) 2.dp else 12.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) CyberPurple.copy(alpha = 0.22f) else Color(0x1F11092B)
                            ),
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (isUser) CyberPurple.copy(alpha = 0.55f) else BorderPurple,
                                    shape = RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isUser) 12.dp else 2.dp,
                                        bottomEnd = if (isUser) 2.dp else 12.dp
                                    )
                                )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUser) "COMMANDER" else "MAYA OS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUser) CyberCyan else NeonPink,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = message.text,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------ MODULE 3: SCREEN VISION SCANNER ------
@Composable
fun ScreenVisionModule(
    analysisResult: String,
    onTriggerScan: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
    
    // Laser pulse height offset
    val laserOffset by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SCREEN INTELLIGENCE MONITOR",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            // Simulated Scanner Device Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TerminalBlack)
                    .border(1.dp, BorderPurple.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Interactive Wireframe grid drawing inside
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    
                    // Tech grids
                    for (x in 0..w.toInt() step 40) {
                        drawLine(color = BorderPurple.copy(alpha = 0.15f), start = Offset(x.toFloat(), 0f), end = Offset(x.toFloat(), h), strokeWidth = 1f)
                    }
                    for (y in 0..h.toInt() step 45) {
                        drawLine(color = BorderPurple.copy(alpha = 0.15f), start = Offset(0f, y.toFloat()), end = Offset(w, y.toFloat()), strokeWidth = 1f)
                    }

                    // Simulated layout nodes
                    drawCircle(color = CyberCyan.copy(alpha = 0.3f), radius = 30f, center = Offset(w * 0.3f, h * 0.4f))
                    drawRect(color = NeonPink.copy(alpha = 0.25f), topLeft = Offset(w * 0.55f, h * 0.25f), size = androidx.compose.ui.geometry.Size(120f, 80f))

                    // LASER SCAN BAR LINE
                    val laserY = h * laserOffset
                    drawLine(
                        color = CyberCyan,
                        start = Offset(0f, laserY),
                        end = Offset(w, laserY),
                        strokeWidth = 4.5f
                    )
                }

                Text(
                    text = "SYNAPSE BUFFER: LIVE EYE_SCAN_MODE",
                    color = CyberCyan.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Maya actively tracks device displays. Click 'Auditing active nodes' to execute the system frame scanner analyzer dynamically.",
                color = TextLight,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = TerminalBlack),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = "Scanner Result: $analysisResult",
                    color = GlowViolet,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(10.dp),
                    lineHeight = 15.sp
                )
            }

            Button(
                onClick = onTriggerScan,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "AUDIT MASTER DISPLAY BUFFER", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

// ------ MODULE 4: TASKS MANAGEMENT ------
@Composable
fun TasksModule(
    tasks: List<TaskEntity>,
    onAddTask: (String, String) -> Unit,
    onToggleComplete: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    var taskTitle by remember { mutableStateOf("") }
    var taskCategory by remember { mutableStateOf("general") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckBox, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SYNAPTIC TASKS SYSTEM",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(10.dp))

        // Create Task Field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = taskTitle,
                onValueChange = { taskTitle = it },
                placeholder = { Text("Deploy new system action...", color = TextSoft, fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = TerminalBlack,
                    unfocusedContainerColor = TerminalBlack,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("add_task_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (taskTitle.trim().isNotEmpty()) {
                        onAddTask(taskTitle, taskCategory)
                        taskTitle = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrightPurple),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(48.dp)
                    .testTag("add_task_submit_btn")
            ) {
                Text(text = "DEPLOY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // List display
        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "NO THREADS SCHEDULED.", color = TextSoft, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks) { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(TerminalBlack)
                            .border(1.dp, BorderPurple.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { onToggleComplete(task) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CyberCyan,
                                    uncheckedColor = BorderPurple
                                ),
                                modifier = Modifier.testTag("checkbox_${task.id}")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = task.title,
                                color = if (task.isCompleted) TextSoft else Color.White,
                                textDecoration = if (task.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        IconButton(
                            onClick = { onDeleteTask(task.id) },
                            modifier = Modifier.size(24.dp)
                                .testTag("delete_task_${task.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Action", tint = NeonPink, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// ------ MODULE 5: MIND LEDGER NOTES ------
@Composable
fun NotesModule(
    notes: List<NoteEntity>,
    onAddNote: (String, String, String) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.StickyNote2, contentDescription = null, tint = BrightPurple, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "MIND LEDGER LOGS",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(10.dp))

        // Create Note Inputs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TerminalBlack, RoundedCornerShape(8.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Log header...", color = TextSoft, fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GlassBg,
                    unfocusedContainerColor = GlassBg,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth().height(42.dp)
                    .testTag("note_title_input")
            )

            TextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("synaptic details...", color = TextSoft, fontSize = 11.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GlassBg,
                    unfocusedContainerColor = GlassBg,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth().height(60.dp)
                    .testTag("note_content_input")
            )

            Button(
                onClick = {
                    if (title.trim().isNotEmpty() && content.trim().isNotEmpty()) {
                        onAddNote(title, content, "general")
                        title = ""
                        content = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth().height(36.dp)
                    .testTag("note_add_submit_btn")
            ) {
                Text(text = "COMMIT MINDSYNC INDEX", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Note display list
        if (notes.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "MIND GRAPH EMPTY.", color = TextSoft, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes) { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(TerminalBlack)
                            .border(1.dp, BorderPurple.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.title.uppercase(),
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            IconButton(
                                onClick = { onDeleteNote(note.id) },
                                modifier = Modifier.size(20.dp)
                                    .testTag("delete_note_${note.id}")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Purge Ledger", tint = NeonPink, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.content,
                            color = TextLight,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// ------ MODULE 6: AI AGENTS MODE SCREEN ------
@Composable
fun AgentWorkflowsModule(
    onExecutePreset: (String) -> Unit
) {
    val presets = listOf(
        AgentPreset("Research AI News", "Collect latest AI developments and compose report.", "Research latest tech trends and prepare diagnostic overview."),
        AgentPreset("Audit Code Base", "Analyze files for syntax anomalies or deprecated frameworks.", "Review overall repository health and report compile anomalies."),
        AgentPreset("Analyze Device Memory", "Gather RAM allocation logs and system leaks.", "Explain current memory consumption structures and logs.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SmartToy, contentDescription = null, tint = GlowViolet, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "HOLOGRAPHIC SPECIAL AGENTS",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Deploy specialized quantum routines directly through Maya AI command compiler.",
            color = TextLight,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(presets) { preset ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(TerminalBlack)
                        .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable { onExecutePreset(preset.promptText) }
                        .padding(12.dp)
                ) {
                    Text(
                        text = preset.name,
                        color = NeonPink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = preset.desc,
                        color = TextSoft,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "DEPLOY CHAIN ▶",
                        color = CyberCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

data class AgentPreset(val name: String, val desc: String, val promptText: String)

// ------ MODULE 7: AUTOMATION SUITE & BACKGROUND INTELLIGENCE ------
@Composable
fun CoreAutomationModule(viewModel: MayaViewModel) {
    val bgIntelEnabled by viewModel.backgroundIntelEnabled.collectAsStateWithLifecycle()
    val wakeWordListening by viewModel.wakeWordListening.collectAsStateWithLifecycle()
    val audioPermission by viewModel.audioStreamPermission.collectAsStateWithLifecycle()
    val screenPermission by viewModel.screenBufferPermission.collectAsStateWithLifecycle()
    val activeApp by viewModel.simulatedActiveApp.collectAsStateWithLifecycle()
    val passiveLogs by viewModel.passiveLogs.collectAsStateWithLifecycle()
    val audioSong by viewModel.backgroundAudioSong.collectAsStateWithLifecycle()
    val cpuUsage by viewModel.cpuUsage.collectAsStateWithLifecycle()
    val ramUsage by viewModel.ramUsage.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Ambient Intelligence, 1: Process Workflows
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Module Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PlayForWork,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BACKGROUND COGNITION PLATFORM",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            // Running/Stopped indicator
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (bgIntelEnabled) NeonGreen.copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f))
                    .border(0.5.dp, if (bgIntelEnabled) NeonGreen else Color.Red, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (bgIntelEnabled) NeonGreen.copy(alpha = pulseAlpha) else Color.Red)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (bgIntelEnabled) "DAEMON RUNNING" else "DAEMON OFF",
                        color = if (bgIntelEnabled) NeonGreen else Color.Red,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(10.dp))

        // Custom cyber segment selector (Tabs)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.4f))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (activeTab == 0) BorderPurple.copy(alpha = 0.5f) else Color.Transparent)
                    .clickable { activeTab = 0 }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AMBIENT COGNITION",
                    color = if (activeTab == 0) Color.White else TextSoft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (activeTab == 1) BorderPurple.copy(alpha = 0.5f) else Color.Transparent)
                    .clickable { activeTab = 1 }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "WORKFLOW AGENTS",
                    color = if (activeTab == 1) Color.White else TextSoft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Scrollable area for tab content
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (activeTab == 0) {
                // ---- AMBIENT COGNITION TAB ----
                
                // 1. Core Background Daemon Switch
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(TerminalBlack)
                            .border(1.dp, BorderPurple.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Maya Background Intelligence",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Runs silently in background to monitor authorized events, track forefront apps, & offer contextual advice.",
                                    color = TextSoft,
                                    fontSize = 9.sp,
                                    lineHeight = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = bgIntelEnabled,
                                onCheckedChange = { viewModel.toggleBackgroundIntelligence() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CyberCyan,
                                    checkedTrackColor = CyberPurple.copy(alpha = 0.5f),
                                    uncheckedThumbColor = TextSoft,
                                    uncheckedTrackColor = Color.Black
                                ),
                                modifier = Modifier.testTag("bg_intel_service_switch")
                            )
                        }

                        // System telemetry footprint readout
                        if (bgIntelEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = BorderPurple.copy(alpha = 0.1f))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "⚡ Resource footprint: CPU ~1.2% | RAM ~48MB (Optimized Matrix)",
                                    color = CyberCyan,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Privacy Sealed: Local-Only Sandbox",
                                    color = NeonPink,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // 2. Wake Word Trigger Simulation Setup
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(TerminalBlack)
                            .border(1.dp, BorderPurple.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Neural Wake Word Matrix",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Continually waits for trigger vocalization. Wake-up redirects instantly into Voice Mode context.",
                                    color = TextSoft,
                                    fontSize = 9.sp
                                )
                            }
                            Switch(
                                checked = wakeWordListening,
                                onCheckedChange = { viewModel.toggleWakeWordListening() },
                                enabled = bgIntelEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CyberCyan,
                                    checkedTrackColor = CyberPurple.copy(alpha = 0.5f)
                                )
                            )
                        }
                        
                        if (wakeWordListening && bgIntelEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "SIMULATE WAKING WORD:",
                                color = TextSoft,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { viewModel.simulateWakeWordTrigger("Hey Maya") },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberPurple.copy(alpha = 0.3f)),
                                    border = BorderStroke(1.dp, CyberPurple),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f).height(32.dp).testTag("wakeword_heymaya_btn"),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(text = "🗣️ \"Hey Maya\"", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { viewModel.simulateWakeWordTrigger("Maya") },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan.copy(alpha = 0.15f)),
                                    border = BorderStroke(1.dp, CyberCyan),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f).height(32.dp).testTag("wakeword_maya_btn"),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(text = "🗣️ \"Maya\"", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 3. Permission Shields & Sensitive Access Toggles
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(TerminalBlack)
                            .border(1.dp, BorderPurple.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "SECURITY & INTERACTIVES BOUNDARY",
                            color = GlowViolet,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Audio stream permission
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Mic, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Ambient Audio Scanner", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("Analyze ambient music and identify track metadata.", color = TextSoft, fontSize = 8.sp)
                                }
                            }
                            Switch(
                                checked = audioPermission,
                                onCheckedChange = { viewModel.toggleAudioPermission() },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyberCyan)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Screen buffer frame permission
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Background Screen Buffer", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("Permit scrape frame analyzer to fetch contextual cues.", color = TextSoft, fontSize = 8.sp)
                                }
                            }
                            Switch(
                                checked = screenPermission,
                                onCheckedChange = { viewModel.toggleScreenPermission() },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyberCyan)
                            )
                        }
                    }
                }

                // 4. Synchronize Forefront App Context Simulator
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(TerminalBlack)
                            .border(1.dp, BorderPurple.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "FOREFRONT APPLICATION SYNC",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Simulate opening separate applications to trigger passive cognitive suggestions.",
                            color = TextSoft,
                            fontSize = 9.sp
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        val apps = listOf("None", "VS Code", "YouTube", "Google Docs", "Spotify", "Discord")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Render scrolling app chips
                            apps.forEach { app ->
                                val isSelected = activeApp == app
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) CyberCyan.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.3f))
                                        .border(0.5.dp, if (isSelected) CyberCyan else BorderPurple.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .clickable { viewModel.setSimulatedActiveApp(app) }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = app,
                                        color = if (isSelected) CyberCyan else Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (activeApp != "None" && bgIntelEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberCyan.copy(alpha = 0.05f))
                                    .border(1.dp, CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(CyberCyan)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Maya Context: Synchronized with forefront $activeApp monitor.",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // 5. Dual Scanning Controls (Aero-Acoustic & Screen Vision Scraper)
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { viewModel.triggerBackgroundAudioSongDetection() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                            shape = RoundedCornerShape(8.dp),
                            enabled = bgIntelEnabled,
                            modifier = Modifier.weight(1f).height(40.dp).testTag("trigger_audio_scan_btn"),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SettingsVoice, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Acoustic Song Scan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = { viewModel.triggerBackgroundScreenAnalysisInteractive() },
                            colors = ButtonDefaults.buttonColors(containerColor = BrightPurple),
                            shape = RoundedCornerShape(8.dp),
                            enabled = bgIntelEnabled,
                            modifier = Modifier.weight(1f).height(40.dp).testTag("trigger_screen_scan_btn"),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Background Screen Scan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 6. Passive Intelligence Suggesters / Terminal Logger
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.8f))
                            .border(1.dp, BorderPurple.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(NeonGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AMBIENT TELEMETRY SYSTEM CONSOLE",
                                    color = NeonGreen,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "BUFFER LIVE",
                                color = NeonGreen.copy(alpha = pulseAlpha),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = NeonGreen.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(6.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 120.dp)
                        ) {
                            if (passiveLogs.isEmpty()) {
                                Text(
                                    text = "> Passive feed empty. Waiting for synaptic telemetry events.",
                                    color = TextSoft,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            } else {
                                passiveLogs.forEach { log ->
                                    Text(
                                        text = "> $log",
                                        color = if (log.contains("SUCCESS") || log.contains("Recommendation")) NeonGreen else TextLight,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
                
            } else {
                // ---- WORKFLOW AGENTS TAB ----
                item {
                    Text(
                        text = "SYNAPTIC AUTOMATION COMMAND MATRIX",
                        color = GlowViolet,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                item {
                    AutomationWorkflowItem(
                        title = "Auto-organize downloads",
                        desc = "Classifies user cache downloads into clear visual buckets dynamically, freeing device memory space.",
                        bgIntelEnabled = bgIntelEnabled,
                        onTrigger = { viewModel.triggerAutomationWorkflowInteractive("Auto-organize downloads") }
                    )
                }
                item {
                    AutomationWorkflowItem(
                        title = "Backup important files",
                        desc = "Compiles user documents and backups directories into decentral private cyber secure nodes.",
                        bgIntelEnabled = bgIntelEnabled,
                        onTrigger = { viewModel.triggerAutomationWorkflowInteractive("Backup important files") }
                    )
                }
                item {
                    AutomationWorkflowItem(
                        title = "Monitor project folders",
                        desc = "Scans registered source project repositories automatically for syntax discrepancies or git warnings.",
                        bgIntelEnabled = bgIntelEnabled,
                        onTrigger = { viewModel.triggerAutomationWorkflowInteractive("Monitor project folders") }
                    )
                }
                item {
                    AutomationWorkflowItem(
                        title = "Track deadlines",
                        desc = "Links study logs, agendas, and calendar timelines to warn the user of approaching deadlines.",
                        bgIntelEnabled = bgIntelEnabled,
                        onTrigger = { viewModel.triggerAutomationWorkflowInteractive("Track deadlines") }
                    )
                }
                item {
                    AutomationWorkflowItem(
                        title = "Generate daily reports",
                        desc = "Assembles productivity schedules, conversation logs, and mood profiles into a secure local note daily.",
                        bgIntelEnabled = bgIntelEnabled,
                        onTrigger = { viewModel.triggerAutomationWorkflowInteractive("Generate daily reports") }
                    )
                }
            }
        }
    }
}

@Composable
fun AutomationWorkflowItem(
    title: String,
    desc: String,
    bgIntelEnabled: Boolean,
    onTrigger: () -> Unit
) {
    var isRunning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(TerminalBlack)
            .border(1.dp, BorderPurple.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = desc, color = TextSoft, fontSize = 9.sp, lineHeight = 13.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Button(
            onClick = {
                if (!isRunning && bgIntelEnabled) {
                    isRunning = true
                    onTrigger()
                    scope.launch {
                        delay(2500)
                        isRunning = false
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRunning) NeonGreen.copy(alpha = 0.15f) else CyberCyan
            ),
            shape = RoundedCornerShape(6.dp),
            enabled = bgIntelEnabled && !isRunning,
            modifier = Modifier.height(32.dp).testTag("trigger_automation_${title.replace(" ", "_")}"),
            contentPadding = PaddingValues(horizontal = 10.dp)
        ) {
            if (isRunning) {
                CircularProgressIndicator(
                    color = NeonGreen,
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "RUN",
                    color = if (bgIntelEnabled) Color.White else TextSoft,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ------ MODULE 8: VOICE MODE PROFILE REGISTER ------
@Composable
fun VoiceModeProfileModule() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SettingsVoice, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SYNAPTIC VOICE SYSTEM SPECTRUM",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Analyze user vocal ranges to adjust Maya responses: pitch, speech velocity, neural voice model presets, and microphone sensitivities.",
            color = TextLight,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Parameters list
        VoiceParameterItem("Maya default voice model", "Kore (Cheerfully Dynamic Cyber)")
        Spacer(modifier = Modifier.height(8.dp))
        VoiceParameterItem("Speech pitch multiplier", "1.15x (Optimized Soprano)")
        Spacer(modifier = Modifier.height(8.dp))
        VoiceParameterItem("Vocal feedback filter", "Noise Suppression Matrix Mode.")
    }
}

@Composable
fun VoiceParameterItem(param: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(TerminalBlack)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = param, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(text = value, color = CyberCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}

// ------ MODULE 9: LOCAL FILE MATRIX ------
@Composable
fun LocalFileMatrixModule() {
    val files = listOf(
        "maya_core_main.kt", "synaptic_database.db", "visual_vectors.draw", "device_metrics_raw.log"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = BrightPurple, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "LOCAL DIRECTORY MATRIX",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(files) { filename ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(TerminalBlack)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Description, contentDescription = null, tint = GlowViolet, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = filename, color = TextLight, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Text(text = "ARCHIVED", color = NeonPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ------ MODULE 10: CALENDAR SUBSECTION ------
@Composable
fun CalendarSection() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = NeonPink, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "HOLOGRAPHIC SYNAPSE CALENDAR",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Operational Scheduling cycles active.",
            color = TextLight,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ------ MODULE 11: CONSOLE PROFILES SETTINGS ------
@Composable
fun ConsoleProfilesSettingsModule() {
    var checkUpdateState by remember { mutableStateOf("SCAN FOR UPDATES") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(GlassBg)
            .border(1.dp, BorderPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = GlowViolet, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CONSOLE SYSTEM SETTINGS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderPurple.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Synchronize system files, manage terminal telemetry parameters, and monitor developer permissions.",
                color = TextLight,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(TerminalBlack)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Holographic High Definition", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Render particles with maximum neon filters.", color = TextSoft, fontSize = 9.sp)
                }
                Switch(checked = true, onCheckedChange = {}, colors = SwitchDefaults.colors(checkedThumbColor = CyberCyan, checkedTrackColor = BorderPurple))
            }
        }

        Button(
            onClick = {
                checkUpdateState = "SCANNING FOR FILES..."
                // Simulate quick update trigger
            },
            colors = ButtonDefaults.buttonColors(containerColor = BrightPurple),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
                .testTag("settings_search_updates_btn")
        ) {
            Text(text = checkUpdateState, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
