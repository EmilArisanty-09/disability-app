package com.app.sindi.presentation.ui.main.live_translate.sign_text

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import android.util.Size
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.app.sindi.R
import com.app.sindi.presentation.theme.PrimaryOrange
import kotlinx.coroutines.delay
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.util.Locale
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignTextScreen(
    navController: NavController,
    textToSpeech: TextToSpeech,
    speechRecognizer: SpeechRecognizer,
    activity: ComponentActivity,
    signLanguageViewModel: SignLanguageViewModel,
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    val prediction by signLanguageViewModel.prediction
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())


    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(activity, "Camera permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(activity, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    // Minta izin kamera saat screen pertama kali dibuka
    LaunchedEffect(Unit) {
        activity.requestCameraPermission(cameraPermissionLauncher)
    }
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
                    IconButton(onClick = {  navController.popBackStack() }) {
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
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Tampilkan kamera di latar belakang
            CameraPreview(
                context = LocalContext.current,
                lifecycleOwner = LocalLifecycleOwner.current,
                onCapture = {
                    Log.d("SignTextScreen", "New bitmap captured")
                    bitmap = it
                    signLanguageViewModel.detectSignLanguage(it)
                }
            )

            // Tampilkan teks prediksi di atas kamera
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter) // Posisikan teks di bagian atas layar
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (prediction) {
                    "No Prediction" -> Text(
                        text = "Tidak Terdeteksi...",
                        color = Color.White, // Warna teks putih agar terlihat jelas
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    "Error" -> Text(
                        text = "Terjadi Kesalahan",
                        color = Color.Red, // Warna teks merah untuk pesan error
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    else -> Text(
                        text = "Prediction: $prediction",
                        color = Color.White, // Warna teks putih
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }


}

@Composable
fun CameraPreview(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    onCapture: (Bitmap) -> Unit
) {
    var previewUseCase: Preview? by remember { mutableStateOf(null) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraProvider = remember { cameraProviderFuture.get() }

    val preview = remember {
        Preview.Builder()
            .setTargetResolution(Size(1280, 720))
            .build()
    }

    previewUseCase = preview
    imageCapture = remember { ImageCapture.Builder().build() }

    val cameraSelector = remember { CameraSelector.DEFAULT_FRONT_CAMERA }

    LaunchedEffect(Unit) {
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner, cameraSelector, previewUseCase, imageCapture
            )
            Log.d("CameraPreview", "Camera successfully bound to lifecycle")
        } catch (e: Exception) {
            Log.e("CameraPreview", "Failed to bind camera use cases", e)
        }
    }

    val previewView = remember { PreviewView(context) }
    previewUseCase?.setSurfaceProvider(previewView.surfaceProvider)

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }) {
            it.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    LaunchedEffect(Unit) {
        val interval = 1000L
        while (true) {
            delay(interval)
            Log.d("CameraPreview", "Attempting to capture frame")
            captureFrame(imageCapture, onCapture)
        }
    }
}

private fun captureFrame(imageCapture: ImageCapture?, onCapture: (Bitmap) -> Unit) {
    imageCapture?.takePicture(
        Executors.newSingleThreadExecutor(),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                super.onCaptureSuccess(image)
                Log.d("captureFrame", "Image captured successfully")
                val bitmap = imageToBitmap(image)
                if (bitmap != null) {
                    Log.d("captureFrame", "Bitmap created successfully")
                    onCapture(bitmap)
                } else {
                    Log.e("captureFrame", "Failed to create bitmap from image")
                }
                image.close()
            }

            override fun onError(exception: ImageCaptureException) {
                super.onError(exception)
                Log.e("captureFrame", "Error capturing image", exception)
            }
        })
}

private fun imageToBitmap(image: ImageProxy): Bitmap? {
    val buffer: ByteBuffer = image.planes[0].buffer
    val byteArray = ByteArray(buffer.remaining())
    buffer.get(byteArray)
    return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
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

fun ComponentActivity.requestCameraPermission(launcher: ActivityResultLauncher<String>) {
    if (!checkCameraPermission()) {
        launcher.launch(android.Manifest.permission.CAMERA)
    } else {
        Toast.makeText(this, "Camera permission already granted", Toast.LENGTH_SHORT).show()
    }
}