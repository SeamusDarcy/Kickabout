package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.AppTextButton
import com.group24_msd_project.components.EmailField
import com.group24_msd_project.components.FieldError
import com.group24_msd_project.components.FieldsColumn
import com.group24_msd_project.components.PasswordField
import com.group24_msd_project.data.AuthResult
import com.group24_msd_project.viewmodel.AuthViewModel
import com.group24_msd_project.viewmodel.authErrorMessage

@Composable
fun LoginScreen(onGoToRegister: () -> Unit, onGoToMenu: () -> Unit, authViewModel: AuthViewModel = viewModel()) {
    // Displays the login screen, called on startup and can be called from register page
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    // Watches the view model, screen redraws when any of these change
    val fieldErrors by authViewModel.fieldErrors.collectAsState()
    val loading by authViewModel.loading.collectAsState()
    val authResult by authViewModel.authResult.collectAsState()
    // Wrong details, no network or unknown, all shown above the button
    val firebaseMessage = authErrorMessage(authResult)

    // Goes to menu once sign in works, clears the result first so it doesnt fire twice
    LaunchedEffect(authResult) {
        if (authResult is AuthResult.Success) {
            authViewModel.clearResult()
            onGoToMenu()
        }
    }

    FieldsColumn{
        //Header text
        Text("Welcome Back", fontSize = 28.sp)
        Spacer(Modifier.height(24.dp))
        //Email entry field
        EmailField(email, {email = it})
        FieldError(fieldErrors.emailInvalid, stringResource(R.string.error_email_invalid))
        Spacer(Modifier.height(24.dp))
        //Password entry field
        PasswordField(password, {password = it})
        Spacer(Modifier.height(24.dp))
        //Wrong details, no network or unknown error
        if (firebaseMessage != null) {
            FieldError(true, stringResource(firebaseMessage))
        }
        //Spinner while waiting on Firebase
        if (loading) {
            CircularProgressIndicator()
        }
        //Button to submit login, off while loading so it cant be pressed twice
        AppButton(
            stringResource(R.string.log_in),
            { authViewModel.signIn(email, password) },
            Modifier.fillMaxWidth(),
            enabled = !loading
        )
        //Buttons to reset password, and to swap to register page
        AppTextButton(stringResource(R.string.forgot_password)) { }
        AppTextButton(stringResource(R.string.dont_have_an_account), onGoToRegister)
    }
}
