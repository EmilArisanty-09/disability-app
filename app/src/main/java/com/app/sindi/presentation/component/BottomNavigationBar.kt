package com.app.sindi.presentation.component

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.app.sindi.R
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.theme.PrimaryOrange

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun BottomNavigationBar(
    navController: NavController,
    isBlindMode: Boolean
) {
    val items = listOf(
        Screen.Home,
        Screen.SignDictionary,
        Screen.LiveTranslate,
        Screen.Community,
        Screen.Chat
    )

    BottomAppBar(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp, 15.dp, 0.dp, 0.dp))
            .then(
                if (isBlindMode) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures { }
                    }
                } else {
                    Modifier
                }
            ),
        tonalElevation = 22.dp,
        contentPadding = PaddingValues(horizontal = 0.dp),
        contentColor = Color.White,
        containerColor = PrimaryOrange
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.filter { it != Screen.LiveTranslate }.forEach { screen ->
//                val isSelected = navController.currentBackStackEntry?.destination?.route == screen.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 0.dp)
                        .clickable(enabled = !isBlindMode) { // Disable clickable in blind mode
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(id = getIconForScreen(screen)),
                                contentDescription = screen.route,
                                tint =  Color.White
                            )
                            Text(
                                text = screen.name.replaceFirstChar { it.uppercase() },
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getIconForScreen(screen: Screen): Int {
    return when (screen) {
        Screen.Home -> R.drawable.ic_home
        Screen.SignDictionary -> R.drawable.ic_book
        Screen.LiveTranslate -> R.drawable.ic_translate
        Screen.Community -> R.drawable.ic_community
        Screen.Chat -> R.drawable.ic_message
        else -> R.drawable.ic_home // Default icon for unsupported screens
    }
}