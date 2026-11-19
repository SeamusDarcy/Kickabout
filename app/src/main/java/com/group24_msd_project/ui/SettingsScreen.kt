package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton

@Composable
fun SettingsScreen(onGoLogOut: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ){
        // ToDo : call authViewModel.signOut() before onGoLogOut -> firebase sign out
        Spacer(modifier = Modifier.weight(1f))
        AppButton(stringResource(R.string.log_out), onGoLogOut)
    }
}