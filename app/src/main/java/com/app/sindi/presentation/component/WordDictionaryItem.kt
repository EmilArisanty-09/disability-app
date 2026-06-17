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
fun WordDictionaryItem(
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
                "ayo" -> R.drawable.ayo
                "bagaimana" -> R.drawable.bagaimana
                "hati-hati" -> R.drawable.hatihati
                "haus" -> R.drawable.haus
                "hebat" -> R.drawable.hebat
                "izin" -> R.drawable.izin
                "kamu" -> R.drawable.kamu
                "kapan" -> R.drawable.kapan
                "lapar" -> R.drawable.lapar
                "maaf" -> R.drawable.maaf
                "mengapa" -> R.drawable.mengapa
                "mohon" -> R.drawable.mohon
                "nama" -> R.drawable.nama
                "sabar" -> R.drawable.sabar
                "saya" -> R.drawable.saya
                "terima kasih" -> R.drawable.terimakasih
                "tolong" -> R.drawable.tolong
                "tunggu" -> R.drawable.tunggu
                // Tambahkan lebih banyak mapping di sini sesuai kebutuhan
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
                    .size(64.dp)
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