package com.app.sindi.presentation.navigation

import android.annotation.SuppressLint
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.navigation.compose.composable
import com.app.sindi.presentation.navigation.Screen.*
import com.app.sindi.presentation.ui.main.MainScreen
import com.app.sindi.presentation.ui.splash.SplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.app.sindi.data.model.User
import com.app.sindi.presentation.component.LoadingScreen
import com.app.sindi.presentation.ui.assessment.AssessmentScreen
import com.app.sindi.presentation.ui.auth.login.LoginScreen
import com.app.sindi.presentation.ui.auth.AuthViewModel
import com.app.sindi.presentation.ui.main.chat.ChatDetailScreen
import com.app.sindi.presentation.ui.main.chat.ChatViewModel
import com.app.sindi.presentation.ui.main.community.create.CreatePostScreen
import com.app.sindi.presentation.ui.main.profile.ProfileScreen
import com.app.sindi.presentation.ui.auth.register.RegisterScreen
import com.app.sindi.presentation.ui.main.community.CommunityViewModel
import com.app.sindi.presentation.ui.main.community.create.CreatePostViewModel
import com.app.sindi.presentation.ui.main.live_translate.sign_text.SignLanguageViewModel
import com.app.sindi.presentation.ui.main.live_translate.sign_text.SignTextScreen
import com.app.sindi.presentation.ui.main.live_translate.voice_text.VoiceTextScreen
import com.app.sindi.presentation.ui.main.sign_dictionary.abjad.AbjadScreen
import com.app.sindi.presentation.ui.main.sign_dictionary.kata.KataScreen
import com.app.sindi.utils.HandleVoice


@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun AppNavGraph(
    navController: NavHostController,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    activity: ComponentActivity,
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel,
    communityViewModel: CommunityViewModel,
    createPostViewModel: CreatePostViewModel,
    signLanguageViewModel: SignLanguageViewModel,
) {
    val isLoading by authViewModel.isLoading.collectAsState()
    val userList = chatViewModel.userList.value
    val currentUser = authViewModel.currentUser.value

    val isBlindMode = currentUser?.blind
    val isUserLoggedIn by authViewModel.isUserLoggedIn.collectAsState()

    val speechIntent = HandleVoice.rememberSpeechIntent()


    if (isLoading) {
        LoadingScreen()
        return
    }

    val startDestination = when {
        !isUserLoggedIn -> Login.route
        currentUser?.blind == null && isUserLoggedIn -> Assessment.route // ← Perubahan disini
        else -> Main.route
    }

    fun getUserById(userId: String?): User? {
        return userList.find { it.userId == userId }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Splash.route) {
            SplashScreen(navController)
        }
        composable(Register.route) {
            RegisterScreen(authViewModel, navController)
        }
        composable(Login.route) {
            LoginScreen(authViewModel, navController)
        }
        composable(Assessment.route) {
            AssessmentScreen(navController, authViewModel)
        }
        composable(Profile.route) {
            ProfileScreen(authViewModel, navController, currentUser)
        }
        composable(
            route = CreatePost.route,
            arguments = listOf(navArgument("isBlindMode") { defaultValue = isBlindMode ?: false })
        ) {
            CreatePostScreen(navController, createPostViewModel, communityViewModel, textToSpeech, speechRecognizer, isBlindMode ?: false)
        }
        composable(SignText.route) {
            SignTextScreen(navController, textToSpeech, speechRecognizer, activity, signLanguageViewModel)
        }
        composable(VoiceText.route) {
            VoiceTextScreen(navController, textToSpeech, speechRecognizer, activity, isBlindMode ?: false)
        }
        composable(Abjad.route) {
            AbjadScreen(navController, isBlindMode ?: false, speechRecognizer, speechIntent, textToSpeech)
        }
        composable(Kata.route) {
            KataScreen(navController, isBlindMode ?: false, speechRecognizer, speechIntent, textToSpeech)
        }
        composable(ChatDetail.route) { backStackEntry ->
            val selectedUserId = backStackEntry.arguments?.getString("userId")
            val selectedUser = getUserById(selectedUserId)
            if (selectedUser != null) {
                ChatDetailScreen(
                    navController = navController,
                    chatViewModel = chatViewModel,
                    currentUser = currentUser,
                    otherUser = selectedUser
                )
            }
        }
        composable(Main.route) {
            MainScreen(
                textToSpeech,
                speechRecognizer,
                activity,
                navController,
                chatViewModel,
                communityViewModel,
                authViewModel,
            )
        }
    }
}