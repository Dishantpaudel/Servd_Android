package com.example.servd.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.Color
import com.example.servd.ui.ServdViewModelProvider
import com.example.servd.ui.theme.ServdCard
import com.example.servd.ui.theme.ServdDark
import com.example.servd.ui.theme.ServdGold
import com.example.servd.ui.theme.ServdGoldBorder
import com.example.servd.ui.theme.ServdRed
import com.example.servd.ui.theme.ServdTextDim

/**
 * Email/password gate. Toggles between Login and Register against the same Firebase backend.
 * On success it calls [onAuthenticated] so the nav graph can move on to the app.
 */
@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    vm: AuthViewModel = viewModel(factory = ServdViewModelProvider.Factory)
) {
    val state by vm.state.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }

    // Already authenticated (or just succeeded) → leave the gate.
    LaunchedEffect(state) {
        if (state is AuthUiState.Authenticated) onAuthenticated()
    }

    val loading = state is AuthUiState.Loading
    val errorMessage = (state as? AuthUiState.Error)?.message

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ServdDark)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("SERVD", color = ServdGold, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 6.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isRegister) "Create your account" else "Welcome back",
                color = ServdTextDim,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(40.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Email", color = ServdTextDim) },
                colors = goldFieldColors(),
                isError = errorMessage != null
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Password", color = ServdTextDim) },
                visualTransformation = PasswordVisualTransformation(),
                colors = goldFieldColors(),
                isError = errorMessage != null
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(errorMessage, color = ServdRed, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (isRegister) vm.register(email, password) else vm.login(email, password)
                },
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = ServdGold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.height(20.dp))
                } else {
                    Text(
                        text = if (isRegister) "Create Account" else "Log In",
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = { isRegister = !isRegister }) {
                Text(
                    text = if (isRegister) "Already have an account? Log in"
                    else "New here? Create an account",
                    color = ServdGold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun goldFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ServdGold,
    unfocusedBorderColor = ServdGoldBorder,
    focusedContainerColor = ServdCard,
    unfocusedContainerColor = ServdCard,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = ServdGold
)
