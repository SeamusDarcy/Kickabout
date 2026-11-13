package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(onGoToLogin: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Main Menu") },
                actions = {
                    TextButton(onClick = onGoToLogin) { Text("Log out") }
                }
            )
        },
        bottomBar = {
            BottomAppBar ()
            {
                TextButton(onClick = { }, modifier = Modifier.weight(1f)) { Text("Map") }
                TextButton(onClick = { }, modifier = Modifier.weight(1f)) { Text("Book") }
                TextButton(onClick = { }, modifier = Modifier.weight(1f)) { Text("Social") }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)   // important, keeps content clear of the bars
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // your menu buttons from before
        }
    }
}