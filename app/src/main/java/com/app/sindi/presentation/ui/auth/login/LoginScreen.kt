package com.app.sindi.presentation.ui.auth.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.app.sindi.R
import com.app.sindi.presentation.component.CustomButton
import com.app.sindi.presentation.navigation.Screen
import com.app.sindi.presentation.theme.PrimaryGrey
import com.app.sindi.presentation.theme.PrimaryOrange
import com.app.sindi.presentation.theme.TertiaryOrange
import com.app.sindi.presentation.ui.auth.AuthViewModel


@Composable
fun LoginScreen(authViewModel: AuthViewModel, navController: NavHostController){

    Scaffold { innerPadding ->
        LoginContent(
            innerPadding,
            authViewModel,
            navController
        )
    }
}

@Composable
fun LoginContent(
    innerPadding: PaddingValues,
    authViewModel: AuthViewModel,
    navHostController: NavHostController
){
    val ctx = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val isLoading by authViewModel.isLoading.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()
    val isUserLoggedIn by authViewModel.isUserLoggedIn.collectAsState()


    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show()
            authViewModel.resetErrorMessage()
        }
    }

    LaunchedEffect(isUserLoggedIn) {
        if (isUserLoggedIn) {
            navHostController.navigate(Screen.Main.route) {
                popUpTo(navHostController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    if (isLoading) {
        CircularProgressIndicator()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .width(200.dp)
                    .height(200.dp)
                    .background(PrimaryOrange, shape = CircleShape),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ){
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
                text = "Welcome to SINDI",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Keep your data safe",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                    color = PrimaryGrey
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TertiaryOrange,
                    unfocusedBorderColor = TertiaryOrange,
                    unfocusedTextColor = TertiaryOrange,
                    focusedTextColor = TertiaryOrange
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TertiaryOrange,
                    unfocusedBorderColor = TertiaryOrange,
                    unfocusedTextColor = TertiaryOrange,
                    focusedTextColor = TertiaryOrange
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CustomButton(
                    text = "Masuk",
                    fullWidth = true,
                    onClick = {
                        authViewModel.login(email, password)
//                        navHostController.navigate(Screen.Main.route)
                    }
                )

            }
            Row {
                Text(
                    text = "Belum punya akun? ",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Daftar",
                    style = MaterialTheme.typography.bodyLarge.copy(color = PrimaryOrange),
                    modifier = Modifier.clickable {
                        navHostController.navigate("register")
                    }
                )
            }
        }
    }
}
