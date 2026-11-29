package com.dailyshare.app.features.auth.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dailyshare.app.features.auth.presentation.viewmodels.AuthViewModel

@Composable
fun SignInScreen(
    onBack: () -> Unit,
    onSignedIn: () -> Unit,
    onJoinWithCode: () -> Unit,
    onCreateAccount: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Welcome back", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Sign in to see your day, your family's tasks and the shared board.", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onSignedIn, modifier = Modifier.fillMaxWidth()) {
            Text("Sign in")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onJoinWithCode, modifier = Modifier.fillMaxWidth()) {
            Text("Join with an invite code")
        }
        TextButton(onClick = onCreateAccount, modifier = Modifier.fillMaxWidth()) {
            Text("New here? Create account")
        }
    }
}
