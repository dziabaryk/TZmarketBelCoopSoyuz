package com.dzianis.tzmarketbelcoopsoyuz.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.AuthState
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.AuthViewModel

@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onSignUpSuccess: () -> Unit
) {
    var surname by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var patronymic by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var attemptRegister by remember { mutableStateOf(false) }

    fun String.capitalize() = this.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }


    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            viewModel.resetState()
            onSignUpSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Регистрация", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = surname,
            onValueChange = { surname = it.capitalize() },
            label = { Text("Фамилия") },
            modifier = Modifier.fillMaxWidth(),
            isError = attemptRegister && surname.isBlank(),
            supportingText = { if (attemptRegister && surname.isBlank()) Text("Укажите фамилию") },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
        )
        Spacer(modifier = Modifier.height(2.dp))
        
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.capitalize() },
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth(),
            isError = attemptRegister && name.isBlank(),
            supportingText = { if (attemptRegister && name.isBlank()) Text("Укажите имя") },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
        )
        Spacer(modifier = Modifier.height(2.dp))
        
        OutlinedTextField(
            value = patronymic,
            onValueChange = { patronymic = it.capitalize() },
            label = { Text("Отчество (если имеется)") },
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
        )
        Spacer(modifier = Modifier.height(2.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Логин (Email)") },
            modifier = Modifier.fillMaxWidth(),
            isError = attemptRegister && email.isBlank(),
            supportingText = { if (attemptRegister && email.isBlank()) Text("Укажите логин (Email)") },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
        )
        Spacer(modifier = Modifier.height(2.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) androidx.compose.material.icons.Icons.Filled.Visibility else androidx.compose.material.icons.Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = "Показать пароль")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            isError = attemptRegister && password.isBlank(),
            supportingText = { if (attemptRegister && password.isBlank()) Text("Укажите пароль") },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (authState is AuthState.Error) {
            Text(
                (authState as AuthState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = { 
                attemptRegister = true
                if (surname.isNotBlank() && name.isNotBlank() && email.isNotBlank() && password.isNotBlank()) {
                    viewModel.register(email, password, surname, name, patronymic.ifEmpty { null }) 
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
            enabled = authState !is AuthState.Loading
        ) {
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text("Зарегистрироваться", fontSize = androidx.compose.ui.unit.TextUnit(16f, androidx.compose.ui.unit.TextUnitType.Sp))
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Войти",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            modifier = Modifier.clickable { onNavigateToLogin() }
        )
    }
}