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
import com.group24_msd_project.data.AuthResult
import com.group24_msd_project.viewmodel.AuthViewModel
import com.group24_msd_project.viewmodel.authErrorMessage

// TODO(Jonah): the backend is finished, the screen is not. To link it up fully:
//  1. LoginScreen: add a "Forgot password?" link under the password field. Tapping it calls
//     authViewModel.sendPasswordReset(email) with the email already typed in the email field
//     (or open a small dialog or screen that asks for the email and then calls it).
//  2. Watch authViewModel.resetResult with collectAsState(), NOT authResult. LoginScreen moves to the
//     Map when authResult is Success, resetResult is separate so a sent link never looks like a sign in.
//  3. Show the result:
//       Success      -> new string in BOTH strings.xml files, for example "If an account exists, we sent a reset link"
//                       (same text whether or not the email has an account, on purpose)
//       NoNetwork or UnknownError -> authErrorMessage(resetResult), same helper as sign in
//       bad email shape -> already in fieldErrors.emailInvalid, reuse the existing error_email_invalid text
//  4. Reuse authViewModel.loading to show the spinner and turn the link off while waiting.
//  5. Call clearResult() when the screen is left so an old message does not come back.
//  6. Delete this TODO when it is done. Seamus will check the Irish string and test the email on a phone.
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
        ActionButton(
            stringResource(R.string.log_in),
            { authViewModel.signIn(email, password) },
            enabled = !loading
        )
        //Buttons to reset password, and to swap to register page
        AppTextButton(stringResource(R.string.forgot_password)) { }
        AppTextButton(stringResource(R.string.dont_have_an_account), onGoToRegister)
    }
}
