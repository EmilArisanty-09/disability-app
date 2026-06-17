package com.app.sindi.presentation.ui.main.community

import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.app.sindi.presentation.component.CommunityCard
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.utils.HandleVoice
import com.app.sindi.utils.HandleVoice.Companion.applyGestureModifier
import com.app.sindi.utils.HandleVoice.Companion.applySwipeModifier
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    navController: NavController,
    navHostController: NavHostController,
    communityViewModel: CommunityViewModel,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    isBlindMode: Boolean
) {
    val communityPosts by communityViewModel.communityPosts.observeAsState(emptyList())
    val isLoading by communityViewModel.isLoading.observeAsState(false)

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    val hasReadPosts = remember { mutableStateOf(false) }

    val speechIntent = HandleVoice.rememberSpeechIntent()

    val onSpeechResult: (List<String>) -> Unit = { results ->
        results.firstOrNull()?.let { command ->
            if (command.lowercase(Locale.getDefault()) == "baca postingan" && communityPosts.isNotEmpty()) {
                val postsToRead = communityPosts.take(5)

                val postDescriptions = postsToRead.joinToString("\n") { communityWithUser ->
                    communityWithUser.post.post
                }

                val voiceGuide = "Berikut adalah 5 postingan teratas di komunitas:\n$postDescriptions"
                textToSpeech.speak(voiceGuide, TextToSpeech.QUEUE_FLUSH, null, null)

                hasReadPosts.value = true
            }
            HandleVoice.handleVoiceCommand(command.lowercase(Locale.getDefault()), navController, navHostController)
        }
    }

    val recognitionListener = HandleVoice.rememberRecognitionListener(onSpeechResult)

    LaunchedEffect(key1 = Unit) {
        if (isBlindMode) {
            val voiceGuide = "Anda sekarang berada di Komunitas. Di sini, Anda dapat membaca postingan teman atau mengunggah postingan baru. Untuk membaca postingan, katakan 'Baca postingan'. Untuk mengunggah postingan, geser layar dari kanan ke kiri. Silakan pilih aksi yang Anda inginkan"
            textToSpeech.speak(voiceGuide, TextToSpeech.QUEUE_FLUSH, null, null)
            speechRecognizer.setRecognitionListener(recognitionListener)
        }
    }
    Scaffold (
        modifier = Modifier
            .applyGestureModifier(
                isBlindMode,
                speechRecognizer,
                speechIntent,
                textToSpeech,
            )
            .applySwipeModifier(isBlindMode, navHostController)
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { CommunityTopBar() },
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                containerColor = PrimaryOrange,
                onClick = {
                    navHostController.navigate("create_post")
                },
                contentColor = Color.White,
                modifier = Modifier
                    .size(56.dp)
                    .offset(y = (10).dp)
                    .zIndex(1f)
                    .clip(CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Live Translate",
                    tint = Color.White
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = PrimaryOrange
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    communityPosts.forEach { communityWithUser ->
                        CommunityCard(
                            post = communityWithUser.post,
                            user = communityWithUser.user,
                            isBlindMode,
                            speechRecognizer,
                            speechIntent,
                            textToSpeech
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityTopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Text(
                text = "Komunitas",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                ),
            )
        }
    }
}
