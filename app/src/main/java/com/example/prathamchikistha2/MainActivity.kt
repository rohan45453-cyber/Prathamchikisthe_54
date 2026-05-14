package com.example.prathamchikistha2

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prathamchikistha2.ui.theme.PrathamChikistha2Theme
import java.util.*

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        enableEdgeToEdge()
        setContent {
            PrathamChikistha2Theme {
                PrathamApp(onSpeak = { text -> speak(text) })
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("kn", "IN"))
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isTtsReady = true
            }
        }
    }

    private fun speak(text: String) {
        if (isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrathamApp(onSpeak: (String) -> Unit) {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var selectedLanguage by remember { mutableStateOf("kn") } // "kn" or "en"
    var isAudioEnabled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (selectedLanguage == "kn") "ಪ್ರಥಮ ಚಿಕಿತ್ಸೆ" else "Pratham Chikitse",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = {
                        selectedLanguage = if (selectedLanguage == "kn") "en" else "kn"
                    }) {
                        Icon(Icons.Default.Language, contentDescription = "Language")
                    }
                },
                navigationIcon = {
                    if (currentScreen !is AppScreen.Home) {
                        IconButton(onClick = { currentScreen = AppScreen.Home }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Home || currentScreen is AppScreen.Details,
                    onClick = { currentScreen = AppScreen.Home },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text(if (selectedLanguage == "kn") "ಮುಖಪುಟ" else "Home") }
                )
                NavigationBarItem(
                    selected = currentScreen is AppScreen.Hospitals,
                    onClick = { currentScreen = AppScreen.Hospitals },
                    icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Hospitals") },
                    label = { Text(if (selectedLanguage == "kn") "ಆಸ್ಪತ್ರೆಗಳು" else "Hospitals") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (val screen = currentScreen) {
                is AppScreen.Home -> EmergencyGrid(
                    onCaseClick = { currentScreen = AppScreen.Details(it) },
                    lang = selectedLanguage
                )
                is AppScreen.Details -> StepPager(
                    emergencyCase = screen.emergencyCase,
                    lang = selectedLanguage,
                    isAudioEnabled = isAudioEnabled,
                    onAudioToggle = { isAudioEnabled = !isAudioEnabled },
                    onSpeak = onSpeak
                )
                is AppScreen.Hospitals -> HospitalList(lang = selectedLanguage)
            }
        }
    }
}

@Composable
fun EmergencyGrid(onCaseClick: (EmergencyCase) -> Unit, lang: String) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(DataProvider.emergencyCases) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clickable { onCaseClick(item) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (lang == "kn") item.titleKn else item.titleEn,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun StepPager(
    emergencyCase: EmergencyCase,
    lang: String,
    isAudioEnabled: Boolean,
    onAudioToggle: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { emergencyCase.steps.size })

    LaunchedEffect(pagerState.currentPage, isAudioEnabled) {
        if (isAudioEnabled) {
            val text = if (lang == "kn")
                emergencyCase.steps[pagerState.currentPage].instructionKn
            else
                emergencyCase.steps[pagerState.currentPage].instructionEn
            onSpeak(text)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (lang == "kn") emergencyCase.titleKn else emergencyCase.titleEn,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = onAudioToggle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAudioEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isAudioEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(56.dp)
            ) {
                Icon(
                    if (isAudioEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = "Audio Mode"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (lang == "kn") "ಧ್ವನಿ" else "Audio")
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val step = emergencyCase.steps[page]
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (step.isDo) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (step.isDo) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(100.dp),
                        tint = if (step.isDo) Color(0xFF4CAF50) else Color(0xFFF44336)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = if (step.isDo) (if (lang == "kn") "ಮಾಡಿ" else "DO") else (if (lang == "kn") "ಮಾಡಬೇಡಿ" else "DON'T"),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = if (step.isDo) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = if (lang == "kn") step.instructionKn else step.instructionEn,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = if (lang == "kn") "ಹಂತ ${page + 1} / ${emergencyCase.steps.size}" else "Step ${page + 1} of ${emergencyCase.steps.size}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(emergencyCase.steps.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) MaterialTheme.colorScheme.primary else Color.LightGray
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(12.dp)
                        .background(color, RoundedCornerShape(6.dp))
                )
            }
        }
    }
}

@Composable
fun HospitalList(lang: String) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = if (lang == "kn") "ಹತ್ತಿರದ ಆಸ್ಪತ್ರೆಗಳು" else "Nearest Hospitals",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(DataProvider.hospitals) { hospital ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color.Red, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = if (lang == "kn") hospital.nameKn else hospital.nameEn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(text = if (lang == "kn") "ದೂರ: ${hospital.distance}" else "Distance: ${hospital.distance}", color = Color.Gray)
                            Text(
                                text = if (lang == "kn") "ಸಂಪರ್ಕ: ${hospital.contact}" else "Contact: ${hospital.contact}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
