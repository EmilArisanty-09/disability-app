package com.app.sindi.presentation.ui.main.sign_dictionary.abjad

import android.content.Intent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.navigation.NavHostController
import com.app.sindi.R
import com.app.sindi.presentation.component.DictionaryItem
import com.app.sindi.presentation.theme.PrimaryOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbjadScreen(
    navHostController: NavHostController,
    isBlindMode: Boolean,
    speechRecognizer: SpeechRecognizer,
    speechIntent: Intent,
    textToSpeech: TextToSpeech
) {
    val letters = ('A'..'Z').map { it.toString() }
    var showDetail by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(0) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    if (showDetail) {
        DictionaryDetailScreen(
            letters = letters,
            initialIndex = selectedIndex,
            onBack = { showDetail = false }
        )
    } else {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Abjad",
                            maxLines = 1,
                            textAlign = TextAlign.Start,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {  navHostController.popBackStack() }) {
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
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(8.dp)
            ) {
                items(letters) { letter ->
                    DictionaryItem(letter = letter, isBlindMode, speechRecognizer, speechIntent, textToSpeech, onClick = {
                        selectedIndex = letters.indexOf(letter)
                        showDetail = true
                    })
                }
            }
        }

    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryDetailScreen(letters: List<String>, initialIndex: Int, onBack: () -> Unit) {
    var currentIndex by remember { mutableIntStateOf(initialIndex) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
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
                    IconButton(onClick = {  onBack() }) {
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

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val imageResId = when (letters[currentIndex].lowercase()) {
                        "a" -> R.drawable.a
                        "b" -> R.drawable.b
                        "c" -> R.drawable.c
                        "d" -> R.drawable.d
                        "e" -> R.drawable.e
                        "f" -> R.drawable.f
                        "g" -> R.drawable.g
                        "h" -> R.drawable.h
                        "i" -> R.drawable.i
                        "j" -> R.drawable.j
                        "k" -> R.drawable.k
                        "l" -> R.drawable.l
                        "m" -> R.drawable.m
                        "n" -> R.drawable.n
                        "o" -> R.drawable.o
                        "p" -> R.drawable.p
                        "q" -> R.drawable.q
                        "r" -> R.drawable.r
                        "s" -> R.drawable.s
                        "t" -> R.drawable.t
                        "u" -> R.drawable.u
                        "v" -> R.drawable.v
                        "w" -> R.drawable.w
                        "x" -> R.drawable.x
                        "y" -> R.drawable.y
                        "z" -> R.drawable.z
                        else -> R.drawable.img_logo
                    }

                    Image(
                        painter = painterResource(id = imageResId),
                        contentDescription = "Letter ${letters[currentIndex]}",
                        modifier = Modifier.size(280.dp)
                    )

                    Text(
                        text = letters[currentIndex],
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = {
                        if (currentIndex > 0) currentIndex--
                    },
                    enabled = currentIndex > 0
                ) {
                    Text(text = "Sebelumnya")
                }

                Button(
                    onClick = {
                        if (currentIndex < letters.size - 1) currentIndex++
                    },
                    enabled = currentIndex < letters.size - 1
                ) {
                    Text(text = "Selanjutnya")
                }
            }
        }
    }

}