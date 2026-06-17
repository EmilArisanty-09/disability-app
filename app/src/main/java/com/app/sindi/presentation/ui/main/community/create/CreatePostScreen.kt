package com.app.sindi.presentation.ui.main.community.create

import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.ui.auth.AuthViewModel
import com.app.sindi.presentation.ui.main.community.CommunityViewModel
import com.app.sindi.utils.HandleVoice
import com.app.sindi.utils.HandleVoice.Companion.applyGestureModifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    navController: NavController,
    createPostViewModel: CreatePostViewModel,
    communityViewModel: CommunityViewModel,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    isBlindMode: Boolean
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var lastDragTime by remember { mutableLongStateOf(0L) }

    var isPostCreated by remember { mutableStateOf(false) }
    var post by remember { mutableStateOf("") }
    val postStatus by createPostViewModel.postStatus.observeAsState()
    val isLoading by createPostViewModel.isLoading.observeAsState(false)

    val onPostCreated: (String) -> Unit = { result ->
        if (result.isNotBlank() && !isLoading && !isPostCreated) {
            coroutineScope.launch {
                createPostViewModel.createPost(result)
                isPostCreated = true
            }
        }
    }

    val recognitionListener = remember {
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {}
            override fun onResults(results: Bundle?) {
                results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.let {
                    post = it[0]
                    textToSpeech.speak(
                        "Hasil rekaman: ${it[0]}. Usap ke kiri untuk mengirim",
                        TextToSpeech.QUEUE_FLUSH,
                        null, null
                    )
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    val speechIntent = HandleVoice.rememberSpeechIntent()

    LaunchedEffect(key1 = Unit, key2 = postStatus, key3 = speechRecognizer) {
        if (isBlindMode) {
            val voiceGuide = "Anda berada di fitur Unggah Postingan. Untuk membuat postingan, tekan dan tahan layar untuk mulai merekam suara Anda. Setelah selesai, usap layar ke kanan untuk mengirim postingan. Jika Anda ingin merekam ulang, tekan dan tahan layar lagi. Silakan mulai merekam ketika siap."
            textToSpeech.speak(voiceGuide, TextToSpeech.QUEUE_FLUSH, null, null)

            speechRecognizer.setRecognitionListener(recognitionListener)
        }
        postStatus?.let { success ->
            if (success) {
                textToSpeech.stop()
                navController.popBackStack()
                createPostViewModel.resetPostStatus()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Post created successfully!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .applyGestureModifier(
                isBlindMode = isBlindMode,
                speechRecognizer = speechRecognizer,
                speechIntent = speechIntent,
                textToSpeech = textToSpeech,
            )
            .then(if(isBlindMode){
                Modifier.pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        val currentTime = System.currentTimeMillis()

                        if (dragAmount < 0 && post.isNotEmpty() && !isLoading) {
                            onPostCreated(post)
                        }

                        if (dragAmount > 0 && currentTime - lastDragTime > 300) {
                            lastDragTime = currentTime
                            coroutineScope.launch {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }else{
                Modifier
            })
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Tulis Postingan baru",
                        maxLines = 1,
                        textAlign = TextAlign.Start,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Localized description"
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            createPostViewModel.createPost(post)
                        },
                        enabled = post.isNotEmpty() && !isLoading,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text("Kirim")
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .height(180.dp)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            BasicTextField(
                value = post,
                onValueChange = { post = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.Black)
            )

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

