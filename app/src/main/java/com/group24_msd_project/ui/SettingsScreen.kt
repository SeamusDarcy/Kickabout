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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.viewmodel.AuthViewModel

@Composable
fun SettingsScreen(onGoLogOut: () -> Unit, authViewModel: AuthViewModel = viewModel()) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ){
        Spacer(modifier = Modifier.weight(1f))
        // Signs out of Firebase first, then goes back to login
        AppButton(stringResource(R.string.log_out), {
            authViewModel.signOut()
            onGoLogOut()
        })
    }
}
