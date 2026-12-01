package com.dailyshare.app.features.onboarding.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.features.onboarding.domain.entities.AccountRole
import com.dailyshare.app.features.onboarding.presentation.components.OnboardingTopBar
import com.dailyshare.app.features.onboarding.presentation.components.RoleOptionCard
import com.dailyshare.app.features.onboarding.presentation.viewmodels.OnboardingViewModel

@Composable
fun AccountTypeScreen(
    onBack: () -> Unit,
    onContinue: (AccountRole) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        OnboardingTopBar(title = "Tipo de cuenta", onBack = onBack)
        Spacer(modifier = Modifier.height(16.dp))
        Text("¿Cómo usarás la app?", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Elige cómo quieres configurar tu experiencia en DailyShare.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        RoleOptionCard(
            title = "Administrador familiar",
            description = "Crea un grupo familiar, invita miembros y asigna tareas compartidas.",
            icon = Icons.Default.Groups,
            isSelected = state.selectedRole == AccountRole.FAMILY_ADMIN,
            onClick = { viewModel.selectRole(AccountRole.FAMILY_ADMIN) }
        )
        Spacer(modifier = Modifier.height(14.dp))
        RoleOptionCard(
            title = "Usuario regular",
            description = "Lleva tu diario personal o únete a una familia existente con un código.",
            icon = Icons.Default.Person,
            isSelected = state.selectedRole == AccountRole.REGULAR_USER,
            onClick = { viewModel.selectRole(AccountRole.REGULAR_USER) }
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(state.selectedRole) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(25.dp)
        ) {
            Text("Continuar")
        }
    }
}