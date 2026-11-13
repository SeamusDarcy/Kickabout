package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(onGoToLogin: () -> Unit) {
    Scaffold(
        topBar =
            {
            TopAppBar(
                title = { Text("Main Menu") },
                actions = { TextButton(onClick = onGoToLogin) { Text("Log out") } }
            )
        },
        bottomBar =
            {
            NavigationBar()
            {
                NavigationBarItem(selected = false, onClick = { }, icon = { Icon(Icons.Default.Map, contentDescription = "Map")}, label = { Text("Map", textAlign = TextAlign.Center)})
                NavigationBarItem(selected = false, onClick = { }, icon = { Icon(Icons.Default.SportsTennis, contentDescription = "Open Games")}, label = { Text("Open Games", textAlign = TextAlign.Center)})
                NavigationBarItem(selected = false, onClick = { }, icon = { Icon(Icons.Default.DateRange, contentDescription = "My Bookings")}, label = { Text("My Bookings", textAlign = TextAlign.Center)})
                NavigationBarItem(selected = false, onClick = { }, icon = { Icon(Icons.Default.People, contentDescription = "Friends")}, label = { Text("Friends", textAlign = TextAlign.Center)})
            }
        }
    )
    {
        innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        }
    }
}