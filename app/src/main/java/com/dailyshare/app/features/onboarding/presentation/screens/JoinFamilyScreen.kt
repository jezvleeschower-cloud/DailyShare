package com.dailyshare.app.features.onboarding.presentation.screens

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
import com.dailyshare.app.features.onboarding.presentation.viewmodels.OnboardingViewModel

@Composable
fun JoinFamilyScreen(
    onBack: () -> Unit,
    onJoinedOrSkipped: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back") }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Enter your invite code", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Ask the family administrator for the code and type it below.", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onJoinedOrSkipped, modifier = Modifier.fillMaxWidth()) {
            Text("Join this family")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onJoinedOrSkipped, modifier = Modifier.fillMaxWidth()) {
            Text("Continue without a family")
        }
    }
}
