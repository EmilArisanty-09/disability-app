package com.app.sindi.presentation.component

import android.content.Intent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.sindi.R
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.utils.HandleVoice.Companion.applyGestureModifier

@Composable
fun DictionaryItem(
    letter: String,
    isBlindMode: Boolean,
    speechRecognizer: SpeechRecognizer,
    speechIntent: Intent,
    textToSpeech: TextToSpeech,
    onClick: (String) -> Unit
) {

    val interactionModifier = if (isBlindMode) {
        Modifier.applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
    } else {
        Modifier.clickable {
            onClick(letter)
        }
    }

    Card(
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(width = 1.dp, color = PrimaryOrange),
        colors = CardColors(
            contentColor = Color.White,
            containerColor = Color.White,
            disabledContentColor = Color.White,
            disabledContainerColor = Color.White
        ),
        modifier = Modifier
            .size(180.dp)
            .padding(4.dp)
            .then(interactionModifier)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(bottom = 8.dp)

        ) {
            val imageResId = when (letter.lowercase()) {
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
                contentDescription = "Letter ${letter}",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(42.dp)
                    .background(color = PrimaryOrange, shape = CircleShape)
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    modifier = Modifier
                        .align(Alignment.Center)
                )
            }
        }
    }
}