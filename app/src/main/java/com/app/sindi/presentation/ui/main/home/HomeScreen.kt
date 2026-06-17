package com.app.sindi.presentation.ui.main.home

import android.content.Intent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.app.sindi.R
import com.app.sindi.data.model.User
import com.app.sindi.presentation.component.DictionaryItem
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.presentation.theme.SecondaryOrange
import com.app.sindi.utils.HandleVoice
import com.app.sindi.utils.HandleVoice.Companion.applyGestureModifier
import com.app.sindi.utils.HandleVoice.Companion.disableInteraction
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    navHostController: NavHostController,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    isBlindMode: Boolean,
    currentUser: User?,
) {
    val letters = ('A'..'Z').map { it.toString() }
    var showDetail by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(0) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    val speechIntent = HandleVoice.rememberSpeechIntent()

    val onSpeechResult: (List<String>) -> Unit = { results ->
        results.firstOrNull()?.let { command ->
            HandleVoice.handleVoiceCommand(command.lowercase(Locale.getDefault()), navController, navHostController)
        }
    }

    val recognitionListener = HandleVoice.rememberRecognitionListener(onSpeechResult)

    LaunchedEffect(key1 = Unit, key2 = speechRecognizer) {
        if (isBlindMode) {
            val voiceGuide = "Selamat datang di aplikasi SINDI! Saat ini, Anda berada di Beranda.\n" +
                    "        Interaksi yang anda bisa lakukan yaitu Terjemah Suara, Kamus Isyarat, Komunitas, Profil, atau Pesan.\n" +
                    "        Silakan pilih fitur yang ingin Anda gunakan"
            textToSpeech.speak(voiceGuide, TextToSpeech.QUEUE_FLUSH, null, null)
            speechRecognizer.setRecognitionListener(recognitionListener)
        }
    }

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech),
        topBar = {
            TopAppBar(
                title = {
                    if (currentUser != null) {
                        Text(
                            "Hello, ${currentUser.username} \uD83D\uDC4B",
                            maxLines = 1,
                            textAlign = TextAlign.Start,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        navHostController.navigate("profile")
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Localized description"
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech),
        ) {
            Column (
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                Text(
                    text = "Fitur SINDI",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    ),
                    modifier = Modifier.padding(16.dp)
                )
//                if (!isBlindMode) {
                    FiturButton(
                        "Live Translate",
                        R.drawable.ic_microphone,
                        SecondaryOrange,
                        navController,
                        Screen.LiveTranslate.route,
                        isBlindMode,
                        speechRecognizer,
                        speechIntent,
                        textToSpeech
                    )
                    FiturButton(
                        "Kamus Isyarat",
                        R.drawable.ic_dictionary,
                        PrimaryOrange,
                        navController,
                        Screen.SignDictionary.route,
                        isBlindMode,
                        speechRecognizer,
                        speechIntent,
                        textToSpeech
                    )
                    FiturButton(
                        "Pesan",
                        R.drawable.ic_chat,
                        SecondaryOrange,
                        navController,
                        Screen.Chat.route,
                        isBlindMode,
                        speechRecognizer,
                        speechIntent,
                        textToSpeech
                    )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Kamus Isyarat",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    ),
                    modifier = Modifier.padding(16.dp)
                )

                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    items(letters) { letter ->
                        DictionaryItem(
                            letter = letter,
                            isBlindMode,
                            speechRecognizer,
                            speechIntent,
                            textToSpeech,
                                onClick = {
                                selectedIndex = letters.indexOf(letter)
                                showDetail = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FiturButton(
    title: String,
    iconRes: Int,
    backgroundColor: Color,
    navController: NavController,
    route: String,
    isBlindMode: Boolean,
    speechRecognizer: SpeechRecognizer,
    speechIntent: Intent,
    textToSpeech: TextToSpeech
) {
    val interactionModifier = if (isBlindMode) {
        Modifier.applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
    } else {
        Modifier.clickable {
            navController.navigate(route)
        }
    }

    Card(
        colors = CardColors(
            containerColor = backgroundColor,
            contentColor = Color.White,
            disabledContainerColor = backgroundColor,
            disabledContentColor = backgroundColor
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(Color.White)
            .then(interactionModifier)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxHeight()
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Arrow",
                tint = Color.White
            )
        }
    }
}