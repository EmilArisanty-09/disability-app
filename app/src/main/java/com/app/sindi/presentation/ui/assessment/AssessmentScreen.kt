package com.app.sindi.presentation.ui.assessment

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.app.sindi.R
import com.app.sindi.presentation.component.CustomButton
import com.app.sindi.presentation.component.CustomButtonRegister
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.theme.PrimaryGrey
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.presentation.ui.auth.AuthViewModel

@Composable
fun AssessmentScreen (
    navHostController: NavHostController,
    authViewModel: AuthViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userId = currentUser?.userId ?: ""
    val isUpdatingBlind by authViewModel.isUpdatingBlind.collectAsState()

    LaunchedEffect(currentUser?.blind) {
        if (currentUser?.blind != null) {
            navHostController.navigate(Screen.Main.route) {
                popUpTo(Screen.Assessment.route) { inclusive = true }
            }
        }
    }

    Log.d("Assessment", "AssessmentScreen: $userId")

    Scaffold { innerPadding ->
        AssessmentContent(
            innerPadding = innerPadding,
            navHostController = navHostController,
            authViewModel = authViewModel,
            userId = currentUser?.userId ?: "",
            isLoading = isUpdatingBlind
        )
    }
}

@Composable
fun AssessmentContent(
    innerPadding: PaddingValues,
    navHostController: NavHostController,
    authViewModel: AuthViewModel,
    userId: String,
    isLoading: Boolean
){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = PrimaryOrange
            )
        } else {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .width(200.dp)
                    .height(200.dp)
                    .background(PrimaryOrange, shape = CircleShape),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_logo),
                    contentDescription = "Hero Image",
                    modifier = Modifier
                        .width(120.dp)
                        .height(120.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Selamat Datang",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "“Apakah kamu bisa membaca tulisan ini?”",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                    color = PrimaryGrey
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CustomButtonRegister(
                    text = "Ya, Bisa?",
                    fullWidth = false,
                    enabled = !isLoading,
                    onClick = {
                        authViewModel.updateBlindStatus(userId, false)
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CustomButtonRegister(
                    text = "Tidak",
                    fullWidth = false,
                    enabled = !isLoading,
                    onClick = {
                        authViewModel.updateBlindStatus(userId, true)
                    }
                )
            }
        }
    }
}