package com.app.sindi.presentation.ui.main.live_translate.voice_text

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.app.sindi.R
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.utils.HandleVoice.Companion.voiceTextGestureModifier
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceTextScreen(
    navController: NavController,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    activity: ComponentActivity,
    isBlindMode: Boolean
) {
    var recognizedText by remember { mutableStateOf("Tekan tombol dan berbicaralah...") }
    var isListening by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    LaunchedEffect(key1 = Unit) {
        if (isBlindMode) {
            val voiceGuide = "Anda berada pada halaman terjemah suara. interaksi yang bisa dilakukan yaitu tahan layar untuk mulai merekam suara. ketuk dua kali untuk menghapus pesan dan usap ke kanan untuk kembali ke halaman utama."
            textToSpeech.speak(voiceGuide, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    var lastDragTime by remember { mutableLongStateOf(0L) }
    val coroutineScope = rememberCoroutineScope()
    Scaffold(
        modifier = Modifier
            .voiceTextGestureModifier(
                isBlindMode = true,
                textToSpeech = textToSpeech,
                speechRecognizer = speechRecognizer,
                activity = activity,
                onTextCleared = { recognizedText = "Tekan tombol dan berbicaralah..." },
                onTextUpdated = { result -> recognizedText = result },
            )
            .then(if (isBlindMode) {
                Modifier.pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        val currentTime = System.currentTimeMillis()
                        if (dragAmount < 0 && currentTime - lastDragTime > 300) {
                            lastDragTime = currentTime
                            coroutineScope.launch {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            } else {
                Modifier
            })
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Kembali",
                        maxLines = 1,
                        textAlign = TextAlign.Start,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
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
                .background(PrimaryOrange)
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .background(Color.White, shape = RoundedCornerShape(8.dp))
                    .padding(16.dp)
                    .fillMaxHeight(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    BasicTextField(
                        value = recognizedText,
                        onValueChange = { recognizedText = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(color = Color.Black)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .background(PrimaryOrange, CircleShape)
                                .width(56.dp)
                                .height(56.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            try {
                                                isListening = true
                                                startSpeechRecognition(speechRecognizer, activity) { result ->
                                                    recognizedText = result
                                                    textToSpeech.speak(
                                                        recognizedText,
                                                        TextToSpeech.QUEUE_FLUSH,
                                                        null,
                                                        null
                                                    )
                                                }
                                            } finally {
                                                tryAwaitRelease()
                                                isListening = false
                                                speechRecognizer.stopListening()
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_microfont_white),
                                contentDescription = "Add",
                                tint = Color.White,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(PrimaryOrange, CircleShape)
                                .defaultMinSize()
                                .width(56.dp)
                                .height(56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = {
                                    textToSpeech.speak(
                                        recognizedText,
                                        TextToSpeech.QUEUE_FLUSH,
                                        null,
                                        null
                                    )
                                },
                                modifier = Modifier
                                    .padding(16.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_translate),
                                    contentDescription = "Add",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun startSpeechRecognition(
    speechRecognizer: SpeechRecognizer,
    activity: ComponentActivity,
    onResult: (String) -> Unit
) {
    val intent = Intent().apply {
        action = RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("id", "ID"))
    }

    speechRecognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            Toast.makeText(activity, "Silakan berbicara...", Toast.LENGTH_SHORT).show()
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {}

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {}

        override fun onError(error: Int) {
            onResult("Kesalahan pengenalan: $error")
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            onResult(matches?.firstOrNull() ?: "Tidak ada ucapan yang dikenali")
        }

        override fun onPartialResults(partialResults: Bundle?) {}

        override fun onEvent(eventType: Int, params: Bundle?) {}
    })

    speechRecognizer.startListening(intent)
}