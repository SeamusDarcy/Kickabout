package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group24_msd_project.R
import com.group24_msd_project.components.AppButton
import com.group24_msd_project.components.AppTextButton
import com.group24_msd_project.components.EmailField
import com.group24_msd_project.components.FieldsColumn
import com.group24_msd_project.components.PasswordField
import com.group24_msd_project.components.UsernameField

@Composable
fun RegisterScreen(onGoToLogin: () -> Unit, onGoToMenu: () -> Unit) {
    // Displays the register screen, can be called from login page
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    FieldsColumn {
        // ToDo : add confirm password to fit fireStore requirements, add AuthViewModel and call .signUp
        // ToDo : show error under each box when AuthFieldErrors."field" is true, each of 4 fields have a boolean in AuthFieldErrors.kt that will run itself when you run sign in through view model
        // ToDo : two new messages for email in use and username in use, backend logic already done
        //Header text
        Text("Register", fontSize = 28.sp)
        Spacer(modifier = Modifier.height(24.dp))
        //Username entry field
        UsernameField(username, {username = it})
        Spacer(modifier = Modifier.height(24.dp))
        //Email entry field
        EmailField(email, {email = it})
        Spacer(modifier = Modifier.height(24.dp))
        //Password entry field
        PasswordField(password, onValueChange = {password = it})
        Spacer(modifier = Modifier.height(24.dp))
        //Button to confirm registration
        AppButton(stringResource(R.string.register), onGoToMenu, Modifier.fillMaxWidth())
        //Button to switch to login page
        AppTextButton(stringResource(R.string.already_have_an_account), onGoToLogin)
    }
}