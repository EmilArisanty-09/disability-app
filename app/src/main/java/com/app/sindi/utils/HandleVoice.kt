package com.app.sindi.utils

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.ui.main.live_translate.voice_text.startSpeechRecognition
import java.util.Locale

class HandleVoice{

    companion object {

        fun Modifier.disableInteraction(): Modifier = this.then(
            Modifier.pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent()
                    }
                }
            }
        )

        fun handleVoiceCommand(command: String, navController: NavController, navHostController: NavHostController) {
            when {
                command.contains("beranda") -> navController.navigate(Screen.Home.route)
                command.contains("terjemah") -> navHostController.navigate(Screen.VoiceText.route)
                command.contains("komunitas") -> navController.navigate(Screen.Community.route)
//                command.contains("akun") -> navHostController.navigate(Screen.Profile.route)
            }
        }

        @Composable
        fun rememberSpeechIntent(): Intent {
            return remember {
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                }
            }
        }

        @Composable
        fun rememberRecognitionListener(onSpeechResult: (List<String>) -> Unit): RecognitionListener {
            return remember {
                object : RecognitionListener {
                    override fun onReadyForSpeech(p0: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(p0: Float) {}
                    override fun onBufferReceived(p0: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onError(p0: Int) {}
                    override fun onResults(results: Bundle?) {
                        results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.let {
                            onSpeechResult(it)
                        }
                    }
                    override fun onPartialResults(p0: Bundle?) {}
                    override fun onEvent(p0: Int, p1: Bundle?) {}
                }
            }
        }

        @SuppressLint("ModifierFactoryUnreferencedReceiver")
        @Composable
        fun Modifier.applyGestureModifier(isBlindMode: Boolean, speechRecognizer: SpeechRecognizer, speechIntent: Intent, textToSpeech: TextToSpeech): Modifier {
            return if (isBlindMode) {
                Modifier.pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            textToSpeech.stop()
                        },
                        onPress = {
                            awaitRelease()
                            speechRecognizer.startListening(speechIntent)
                        },
                        onLongPress = {
                            speechRecognizer.startListening(speechIntent)
                        }
                    )
                }
            } else {
                Modifier
            }
        }

        @SuppressLint("ModifierFactoryUnreferencedReceiver")
        @Composable
        fun Modifier.applySwipeModifier(
            isBlindMode: Boolean,
            navHostController: NavHostController
        ): Modifier {
            var isNavigating by remember { mutableStateOf(false) }

            return if (isBlindMode) {
                Modifier.pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount < 0 && !isNavigating) { // Geser ke kiri
                            isNavigating = true
                            navHostController.navigate(Screen.CreatePost.route) {
                                // Bersihkan back stack
                                popUpTo(navHostController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                            isNavigating = false
                        }
                    }
                }
            } else {
                Modifier
            }
        }

        @SuppressLint("ModifierFactoryUnreferencedReceiver")
        @Composable
        fun Modifier.voiceTextGestureModifier(
            isBlindMode: Boolean,
            textToSpeech: TextToSpeech,
            speechRecognizer: SpeechRecognizer,
            activity: ComponentActivity,
            onTextCleared: () -> Unit,
            onTextUpdated: (String) -> Unit,
        ): Modifier {
            return this.then(
                if (isBlindMode) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                onTextCleared()
                                textToSpeech.speak(
                                    "Pesan telah dihapus",
                                    TextToSpeech.QUEUE_FLUSH,
                                    null,
                                    null
                                )
                            },
                            onLongPress = {
                                // Handle long press to start recording
                                startSpeechRecognition(
                                    speechRecognizer = speechRecognizer,
                                    activity = activity,
                                    onResult = { result ->
                                        onTextUpdated(result) // Memperbarui teks dengan hasil rekaman
                                        textToSpeech.speak(
                                            result,
                                            TextToSpeech.QUEUE_FLUSH,
                                            null,
                                            null
                                        )
                                    }
                                )
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
        }
    }
}

