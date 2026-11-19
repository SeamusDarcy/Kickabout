package com.group24_msd_project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

@Composable
fun LoginScreen(onGoToRegister: () -> Unit, onGoToMenu: () -> Unit) {
    // Displays the login screen, called on startup and can be called from register page
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    FieldsColumn{
        // ToDo add AuthViewModel, call .signIn(email, password) and only go to menu if it passes
        //Header text
        Text("Welcome Back", fontSize = 28.sp)
        Spacer(Modifier.height(24.dp))
        //Email entry field
        EmailField(email, {email = it})
        Spacer(Modifier.height(24.dp))
        //Password entry field
        PasswordField(password, {password = it})
        Spacer(Modifier.height(24.dp))
        //Button to submit login
        AppButton(stringResource(R.string.log_in), onGoToMenu, Modifier.fillMaxWidth())
        //Buttons to reset password, and to swap to register page
        AppTextButton(stringResource(R.string.forgot_password)) { }
        AppTextButton(stringResource(R.string.dont_have_an_account), onGoToRegister)
    }
}
