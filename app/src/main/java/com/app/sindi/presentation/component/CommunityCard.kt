package com.app.sindi.presentation.component

import android.content.Intent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.app.sindi.data.model.Community
import com.app.sindi.data.model.User
import com.app.sindi.presentation.theme.Black
import com.app.sindi.presentation.theme.Grey
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.utils.HandleVoice.Companion.applyGestureModifier

@Composable
fun CommunityCard(
    post: Community,
    user: User,
    isBlindMode: Boolean,
    speechRecognizer: SpeechRecognizer,
    speechIntent: Intent,
    textToSpeech: TextToSpeech
) {
    val interactionModifier = if (isBlindMode) {
        Modifier.applyGestureModifier(isBlindMode, speechRecognizer, speechIntent, textToSpeech)
    } else {
        Modifier
    }
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardColors(
            contentColor = Color.White,
            containerColor = Color.White,
            disabledContentColor = Color.White,
            disabledContainerColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(vertical = 8.dp)
            .then(interactionModifier)
    ) {
        Column(modifier = Modifier.padding(16.dp)){
            Box(
            ) {
                Row (
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(color = PrimaryOrange, shape = CircleShape)
                    ) {
                        Text(
                            text = "letter",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            modifier = Modifier
                                .align(Alignment.Center)
                        )
                    }
                    Column (
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = user.username,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimaryOrange
                            ),
                            modifier = Modifier
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.padding(vertical = 12.dp)
            ){
                Text(
                    text = post.post,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Normal,
                        color = PrimaryOrange
                    ),
                    modifier = Modifier
                )
            }

            HorizontalDivider(thickness = 1.dp, color = Grey, modifier = Modifier.padding(vertical = 16.dp))

            Box(
            ) {
                Row (
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_love_empty),
                            contentDescription = "like",
                            tint = Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column (
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Suka",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Normal,
                                color = PrimaryOrange
                            ),
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
}