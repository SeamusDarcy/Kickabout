package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
    // Forgot password answer, kept apart from authResult so a sent link never counts as a sign in
    val resetResult by authViewModel.resetResult.collectAsState()
    // Wrong details, no network or unknown, all shown above the button
    // only one of the two is ever set, the ViewModel clears the other on each press
    val firebaseMessage = authErrorMessage(authResult) ?: authErrorMessage(resetResult)

    // Goes to menu once sign in works, clears the result first so it doesnt fire twice
    LaunchedEffect(authResult) {
        if (authResult is AuthResult.Success) {
            authViewModel.clearResult()
            onGoToMenu()
        }
    }

    // Wipes any message when the screen closes, so Register or a later Login starts clean
    DisposableEffect(Unit) {
        onDispose { authViewModel.clearResult() }
    }

    FieldsColumn{
        //Header text
        // stringResource reads the string for the phone language, so this shows in Irish on an Irish phone
        Text(stringResource(R.string.login_welcome_back), fontSize = 28.sp)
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
        //Reset link sent, plain Text not FieldError because it is not an error
        //says the same thing whether or not the email has an account
        if (resetResult is AuthResult.Success) {
            Text(stringResource(R.string.reset_link_sent), modifier = Modifier.fillMaxWidth())
        }
        //Spinner while waiting on Firebase
        if (loading) {
            CircularProgressIndicator()
        }
        //Button to submit login, off while loading so it cant be pressed twice
        ActionButton(
            stringResource(R.string.log_in),
            { authViewModel.signIn(email, password) },
            enabled = !loading
        )
        //Buttons to reset password, and to swap to register page
        // taps are ignored while signing in or sending a link, same idea as Sign in being off while loading
        // checked in the lambda instead of an enabled flag so AppTextButton doesnt need a new parameter
        AppTextButton(stringResource(R.string.forgot_password)) { if (!loading) authViewModel.sendPasswordReset(email) }
        AppTextButton(stringResource(R.string.dont_have_an_account), onGoToRegister)
    }
}
