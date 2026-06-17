package com.app.sindi.presentation.ui.main

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.sindi.data.model.User
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.ui.main.community.CommunityScreen
import com.app.sindi.presentation.ui.main.home.HomeScreen
import com.app.sindi.presentation.ui.main.live_translate.LiveTranslateScreen
import com.app.sindi.presentation.ui.main.sign_dictionary.SignDictionaryScreen
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.presentation.ui.main.chat.ChatScreen
import com.app.sindi.presentation.component.BottomNavigationBar
import com.app.sindi.presentation.component.getIconForScreen
import com.app.sindi.presentation.ui.auth.AuthViewModel
import com.app.sindi.presentation.ui.main.chat.ChatViewModel
import com.app.sindi.presentation.ui.main.community.CommunityViewModel
import java.util.Locale
import com.app.sindi.utils.HandleVoice
import com.app.sindi.utils.HandleVoice.Companion.applyGestureModifier

@Composable
fun MainScreen(
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    activity: ComponentActivity,
    navHostController: NavHostController,
    chatViewModel: ChatViewModel,
    communityViewModel: CommunityViewModel,
    authViewModel: AuthViewModel
) {
    val mainNavController = rememberNavController()

    val currentUser by authViewModel.currentUser.collectAsState()
    val isBlindMode = currentUser?.blind ?: false

    val speechIntent = HandleVoice.rememberSpeechIntent()

    val onSpeechResult: (List<String>) -> Unit = { results ->
        results.firstOrNull()?.let { command ->
            HandleVoice.handleVoiceCommand(command.lowercase(Locale.getDefault()), mainNavController, navHostController)
        }
    }

    val recognitionListener = HandleVoice.rememberRecognitionListener(onSpeechResult)

    LaunchedEffect(key1 = speechRecognizer) {
        speechRecognizer.setRecognitionListener(recognitionListener)
    }

    Scaffold(
        bottomBar = { BottomNavBar(mainNavController, isBlindMode) },
        floatingActionButton = { LiveTranslateFAB(mainNavController, isBlindMode) },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
        ) {
            currentUser?.let {
                NavigationHost(
                    innerPadding,
                    mainNavController,
                    navHostController,
                    chatViewModel,
                    it,
                    textToSpeech,
                    speechRecognizer,
                    activity,
                    communityViewModel,
                    isBlindMode,
                    speechIntent
                )
            }
        }
    }
}

@Composable
fun NavigationHost(
    innerPadding: PaddingValues,
    mainNavController: NavHostController,
    navHostController: NavHostController,
    chatViewModel: ChatViewModel,
    currentUser: User,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    activity: ComponentActivity,
    communityViewModel: CommunityViewModel,
    isBlindMode: Boolean,
    speechIntent: Intent
) {
    NavHost(
        modifier = Modifier.padding(innerPadding),
        navController = mainNavController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(mainNavController, navHostController, textToSpeech,speechRecognizer, isBlindMode, currentUser)
        }
        composable(Screen.SignDictionary.route) {
            SignDictionaryScreen(
//                isBlindMode,
//                speechRecognizer,
//                speechIntent,
//                textToSpeech
                navHostController
            )
        }
        composable(Screen.LiveTranslate.route) {
            LiveTranslateScreen(navHostController)
        }
        composable(Screen.Community.route) {
            CommunityScreen(mainNavController, navHostController, communityViewModel, textToSpeech, speechRecognizer, isBlindMode)
        }
        composable(Screen.Chat.route) {
            ChatScreen(
                mainNavController,
                navHostController,
                chatViewModel,
                currentUser,
                textToSpeech,
                speechRecognizer,
                isBlindMode,
                onContactClicked = { selectedUser ->
                    navHostController.navigate("chat_detail/${selectedUser.userId}")
                }
            )
        }
    }
}

@Composable
fun BottomNavBar(
    mainNavController: NavHostController,
    isBlindMode: Boolean
) {
    BottomNavigationBar(navController = mainNavController, isBlindMode)
}

@Composable
fun LiveTranslateFAB(
    mainNavController: NavHostController,
    isBlindMode: Boolean
) {
    FloatingActionButton(
        shape = CircleShape,
        containerColor = PrimaryOrange,

        onClick = {
            if (!isBlindMode) {
                mainNavController.navigate(Screen.LiveTranslate.route) {
                    popUpTo(mainNavController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },

        contentColor = Color.White,
        modifier = Modifier
            .size(56.dp)
            .offset(y = 48.dp)
            .zIndex(1f)
            .clip(CircleShape)
            .border(2.dp, Color.White, CircleShape),
    ) {
        Icon(
            painter = painterResource(id = getIconForScreen(Screen.LiveTranslate)),
            contentDescription = "Live Translate",
            tint = Color.White
        )
    }
}


