package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group24_msd_project.R
import com.group24_msd_project.components.ActionButton
import com.group24_msd_project.components.AppTextButton
import com.group24_msd_project.components.EmailField
import com.group24_msd_project.components.FieldError
import com.group24_msd_project.components.FieldsColumn
import com.group24_msd_project.components.PasswordField
import com.group24_msd_project.components.UsernameField
import com.group24_msd_project.data.AuthResult
import com.group24_msd_project.viewmodel.AuthViewModel
import com.group24_msd_project.viewmodel.authErrorMessage

// authViewModel: AuthViewModel = viewModel() is passing viewmodel object to screen, like asking Spring for a Bean in Springboot instead of new
@Composable
fun RegisterScreen(onGoToLogin: () -> Unit, onGoToMenu: () -> Unit, authViewModel: AuthViewModel = viewModel()) {
    // Displays the register screen, can be called from login page
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    // Watches the view model, screen redraws when any of these change
    val fieldErrors by authViewModel.fieldErrors.collectAsState()
    val loading by authViewModel.loading.collectAsState()
    val authResult by authViewModel.authResult.collectAsState()
    // Firebase message, email in use and username taken go under their field, the rest above the button
    val firebaseMessage = authErrorMessage(authResult)
    val shownUnderField = authResult == AuthResult.EmailInUse || authResult == AuthResult.UsernameTaken

    // Goes to menu once sign up works, clears the result first so it doesnt fire twice
    LaunchedEffect(authResult) {
        if (authResult is AuthResult.Success) {
            authViewModel.clearResult()
            onGoToMenu()
        }
    }

    FieldsColumn {
        //Header text
        // reuses the register string the button already uses
        Text(stringResource(R.string.register), fontSize = 28.sp)
        Spacer(modifier = Modifier.height(24.dp))
        //Username entry field
        UsernameField(username, {username = it})
        FieldError(fieldErrors.usernameInvalid, stringResource(R.string.error_username_invalid))
        FieldError(authResult == AuthResult.UsernameTaken, stringResource(R.string.error_username_taken))
        Spacer(modifier = Modifier.height(24.dp))
        //Email entry field
        EmailField(email, {email = it})
        FieldError(fieldErrors.emailInvalid, stringResource(R.string.error_email_invalid))
        FieldError(authResult == AuthResult.EmailInUse, stringResource(R.string.error_email_in_use))
        Spacer(modifier = Modifier.height(24.dp))
        //Password entry field
        PasswordField(password, onValueChange = {password = it})
        FieldError(fieldErrors.passwordTooShort, stringResource(R.string.error_password_short))
        Spacer(modifier = Modifier.height(24.dp))
        //Confirm password entry field
        PasswordField(confirmPassword, onValueChange = {confirmPassword = it}, label = stringResource(R.string.confirm_password_field))
        FieldError(fieldErrors.passwordsDoNotMatch, stringResource(R.string.error_passwords_differ))
        Spacer(modifier = Modifier.height(24.dp))
        //No network or unknown error
        if (firebaseMessage != null && !shownUnderField) {
            FieldError(true, stringResource(firebaseMessage))
        }
        //Spinner while waiting on Firebase
        if (loading) {
            CircularProgressIndicator()
        }
        //Button to confirm registration, off while loading so it cant be pressed twice
        ActionButton(
            stringResource(R.string.register),
            { authViewModel.signUp(email, password, confirmPassword, username) },
            enabled = !loading
        )
        //Button to switch to login page
        AppTextButton(stringResource(R.string.already_have_an_account), onGoToLogin)
    }
}
