package com.app.sindi.presentation.navigation

sealed class Screen(val route: String, val name: String) {
    data object Splash : Screen("splash", "splash")
    data object Register : Screen("register", "register")
    data object Assessment : Screen("assessment", "Assessment")
    data object Login : Screen("login", "login")
    data object Home : Screen("home", "Beranda")
    data object Chat : Screen("chat", "Chat")
    data object Community : Screen("community", "Komunitas")
    data object Profile : Screen("profile", "Profile")
    data object SignDictionary : Screen("sign_dictionary", "Kamus")
    data object LiveTranslate : Screen("live_translate", "Live Translate")
    data object Main : Screen("main", "Main")
    data object CreatePost : Screen ("create_post?isBlindMode={isBlindMode}", "Posting")
    data object ChatDetail : Screen("chat_detail/{userId}", "Chat Detail")
    data object SignText : Screen("sign_text", "Sign Text")
    data object VoiceText : Screen("voice_text", "Voice Text")
    data object Abjad : Screen("abjad", "Abjad")
    data object Kata : Screen("kata", "Kata")
}