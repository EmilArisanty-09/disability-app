package com.app.sindi

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.app.sindi.data.remote.ApiClient
import com.app.sindi.data.store.DataStoreManager
import com.app.sindi.data.repository.ChatRepository
import com.app.sindi.data.repository.CommunityRepository
import com.app.sindi.data.repository.SignLanguageRepository
import com.app.sindi.data.repository.UserAuthRepository
import com.app.sindi.data.repository.UserRepository
import com.app.sindi.presentation.navigation.AppNavGraph
import com.app.sindi.presentation.theme.SindiAppTheme
import com.app.sindi.presentation.ui.auth.AuthViewModelFactory
import com.app.sindi.presentation.ui.auth.AuthViewModel
import com.app.sindi.presentation.ui.main.chat.ChatViewModel
import com.app.sindi.presentation.ui.main.chat.ChatViewModelFactory
import com.app.sindi.presentation.ui.main.community.CommunityViewModel
import com.app.sindi.presentation.ui.main.community.CommunityViewModelFactory
import com.app.sindi.presentation.ui.main.community.create.CreatePostViewModel
import com.app.sindi.presentation.ui.main.community.create.CreatePostViewModelFactory
import com.app.sindi.presentation.ui.main.live_translate.sign_text.SignLanguageViewModel
import com.app.sindi.presentation.ui.main.live_translate.sign_text.SignLanguageViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
//import kotlinx.coroutines.flow.internal.NoOpContinuation.context
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var textToSpeech: TextToSpeech
    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var dataStoreManager: DataStoreManager

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    // Inisialisasi requestPermissionLauncher untuk audio
    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Audio permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Audio permission denied", Toast.LENGTH_SHORT).show()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestAudioPermission()
        requestCameraPermission()

        dataStoreManager = DataStoreManager(this)
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val chatRepository = ChatRepository()
        val communityRepository = CommunityRepository()
        val userRepository = UserRepository()
        val signLanguageRepository = SignLanguageRepository(ApiClient.apiService)

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.language = Locale("id", "ID")
            }
        }
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (!isGranted) {
                Toast.makeText(this, "Izin diperlukan untuk merekam suara", Toast.LENGTH_SHORT).show()
            }
        }

        setContent {

            val chatViewModel: ChatViewModel = viewModel(
                factory = ChatViewModelFactory(chatRepository)
            )
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModelFactory(
                    UserAuthRepository(auth, firestore, dataStoreManager),
                    dataStoreManager
                )
            )
            val communityViewModel: CommunityViewModel = viewModel(
                factory = CommunityViewModelFactory(communityRepository, userRepository)
            )
            val createPostViewModel: CreatePostViewModel = viewModel(
                factory = CreatePostViewModelFactory(communityRepository, communityViewModel)
            )

            val signLanguageViewModel: SignLanguageViewModel = viewModel(
                factory = SignLanguageViewModelFactory(signLanguageRepository)
            )

            SindiAppTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavGraph(
                        rememberNavController(),
                        textToSpeech,
                        speechRecognizer,
                        this,
                        authViewModel,
                        chatViewModel,
                        communityViewModel,
                        createPostViewModel,
                        signLanguageViewModel,
                    )
                }
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        textToSpeech.shutdown()
        speechRecognizer.destroy()
    }

    private fun requestCameraPermission() {
        if (!checkCameraPermission()) {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        } else {
            Toast.makeText(this, "Camera permission already granted", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestAudioPermission() {
        if (!checkAudioPermission()) {
            audioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        } else {
            Toast.makeText(this, "Audio permission already granted", Toast.LENGTH_SHORT).show()
        }
    }
}


@SuppressLint("ObsoleteSdkInt")
fun ComponentActivity.checkCameraPermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        ContextCompat.checkSelfPermission(
            this, android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

@SuppressLint("ObsoleteSdkInt")
fun ComponentActivity.checkAudioPermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        ContextCompat.checkSelfPermission(
            this, android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

