package com.app.sindi.presentation.ui.main.live_translate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.app.sindi.presentation.theme.PrimaryOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTranslateScreen(
    navHostController: NavHostController
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Terjemah",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        ),
                    )
                },
                colors =  TopAppBarDefaults.topAppBarColors(Color.White),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
       Column (
            modifier = Modifier
                .padding(innerPadding)
                .padding(top = 8.dp)
       ) {
           Card(
               modifier = Modifier
                   .fillMaxWidth()
                   .padding(horizontal = 8.dp, vertical = 4.dp)
                   .background(Color.White)
                   .clickable {
                       navHostController.navigate("voice_text")
                   },
               colors = CardColors(
                   Color.White,
                   Color.Black,
                   Color.White,
                   Color.White,
               )
           ) {
               Row(
                   verticalAlignment = Alignment.CenterVertically,
                   horizontalArrangement = Arrangement.SpaceBetween,
                   modifier = Modifier.padding(16.dp).fillMaxWidth()
               ) {
                  Row (
                      verticalAlignment = Alignment.CenterVertically,
                  ){
                      Icon(
                          imageVector = Icons.Filled.Person,
                          contentDescription = "Profile Icon",
                          modifier = Modifier
                              .size(40.dp)
                              .padding(end = 16.dp),
                          tint = Color.Gray
                      )
                      Text(text = "Terjemah Suara")
                  }

                   Icon(
                       imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                       contentDescription = "Profile Icon",
                       modifier = Modifier
                           .size(40.dp)
                           .padding(end = 16.dp),
                       tint = Color.Gray
                   )
               }
           }

           Card(
               modifier = Modifier
                   .fillMaxWidth()
                   .padding(horizontal = 8.dp, vertical = 4.dp)
                   .background(Color.White)
                   .clickable {
                       navHostController.navigate("sign_text")
                   },
               colors = CardColors(
                   Color.White,
                   Color.Black,
                   Color.White,
                   Color.White,
               )
           ) {
               Row(
                   verticalAlignment = Alignment.CenterVertically,
                   horizontalArrangement = Arrangement.SpaceBetween,
                   modifier = Modifier.padding(16.dp).fillMaxWidth()
               ) {
                   Row (
                       verticalAlignment = Alignment.CenterVertically,
                   ){
                       Icon(
                           imageVector = Icons.Filled.Person,
                           contentDescription = "Profile Icon",
                           modifier = Modifier
                               .size(40.dp)
                               .padding(end = 16.dp),
                           tint = Color.Gray
                       )
                       Text(text = "Terjemah Isyarat")
                   }

                   Icon(
                       imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                       contentDescription = "Profile Icon",
                       modifier = Modifier
                           .size(40.dp)
                           .padding(end = 16.dp),
                       tint = Color.Gray
                   )
               }
           }
       }
    }
}