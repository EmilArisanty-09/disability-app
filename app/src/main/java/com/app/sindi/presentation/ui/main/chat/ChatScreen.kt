package com.app.sindi.presentation.ui.main.chat

import android.content.Intent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.app.sindi.R
import com.app.sindi.data.model.User
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.utils.HandleVoice
import com.app.sindi.utils.HandleVoice.Companion.applyGestureModifier
import com.app.sindi.utils.HandleVoice.Companion.disableInteraction
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    navController: NavController,
    navHostController: NavHostController,
    chatViewModel: ChatViewModel,
    currentUser: User,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    isBlindMode: Boolean,
    onContactClicked: (User) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    val speechIntent = HandleVoice.rememberSpeechIntent()

    val onSpeechResult: (List<String>) -> Unit = { results ->
        results.firstOrNull()?.let { command ->
            HandleVoice.handleVoiceCommand(command.lowercase(Locale.getDefault()), navController, navHostController)
        }
    }

    val recognitionListener = HandleVoice.rememberRecognitionListener(onSpeechResult)

    LaunchedEffect(key1 = Unit) {
        if (isBlindMode) {
            val voiceGuide = "Anda sekarang berada pada halaman chat. \n" +
                    "Anda memiliki n pesan yang belum dibaca. dari\n" +
                    "nama kontak dan jumlah pesan (diulang sebanyak pesan yang belum dibaca)\n" +
                    "\n" +
                    "Interaksi yang anda bisa lakukan yaitu sebutkan nama teman untuk mengobrol, usap ke kiri untuk menambahkan teman. dan usapkan ke kanan untuk kembali ke halaman utama."
            textToSpeech.speak(voiceGuide, TextToSpeech.QUEUE_FLUSH, null, null)
            speechRecognizer.setRecognitionListener(recognitionListener)
        }
    }

    Scaffold(
        modifier = Modifier
            .applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pesan",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        ),
                    )
                },
//                modifier = Modifier.background(Color.White),
                colors =  TopAppBarDefaults.topAppBarColors(Color.White),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LaunchedEffect(Unit) {
            chatViewModel.loadUsers()
        }
        val users = chatViewModel.userList.value
//        Log.d("ChatScreen", "Loaded users: ${users.size}") // Log untuk memastikan data telah dimuat
        Box(
            modifier = Modifier
                .applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
                .padding(innerPadding),
        ){
            LazyColumn (
                modifier = Modifier
                    .applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
                    .padding(top = 8.dp),
                userScrollEnabled = !isBlindMode
            ) {
                items(users) { user ->
                    if (user.userId != currentUser.userId) { // Lewati user yang sedang login
                        ContactListItem(
                            user = user,
                            onClick = {
                                onContactClicked(user)
                            },
                            isBlindMode, speechRecognizer, speechIntent, textToSpeech
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactListItem(
    user: User,
    onClick: () -> Unit,
    isBlindMode: Boolean,
    speechRecognizer: SpeechRecognizer,
    speechIntent: Intent,
    textToSpeech: TextToSpeech
) {
//    Log.d("ChatScreen", "UserItemClicked: ${user.username}, ID: ${user.userId}")
    Card(
        modifier = Modifier
            .applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .background(Color.White)
            .clickable(enabled = !isBlindMode) { onClick() },
        colors = CardColors(
            Color.White,
            Color.Black,
            Color.White,
            Color.White,
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            // Profile icon
            Icon(
                imageVector = Icons.Filled.Person, // Material Design Icon for Person
                contentDescription = "Profile Icon",
                modifier = Modifier
                    .size(40.dp)
                    .padding(end = 16.dp),
                tint = Color.Gray // You can change the color of the icon if needed
            )

            // User text
            Text(text = user.username)
        }
    }
}