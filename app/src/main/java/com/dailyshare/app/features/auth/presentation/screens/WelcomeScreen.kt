package com.dailyshare.app.features.auth.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.zIndex
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailyshare.app.ui.components.DailyShareLogo
import com.dailyshare.app.ui.components.UserAvatar

@Composable
fun WelcomeScreen(
    onCreateAccount: () -> Unit,
    onSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(56.dp))
        FamilyAvatarsIllustration()
        Spacer(modifier = Modifier.height(32.dp))
        DailyShareLogo(fontSizeScale = 1.6f)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Comparte tu día con tu familia: fotos, notas de voz, recordatorios y tareas en un solo lugar.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onCreateAccount,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Crear cuenta nueva")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onSignIn,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Iniciar sesión", color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Al continuar aceptas los Términos y la Política de Privacidad.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/** Three overlapping avatars with story rings, standing in for "your family". */
@Composable
private fun FamilyAvatarsIllustration() {
    // A background-colored halo separates the overlapping avatars; the center one sits on top.
    val halo = Modifier.background(MaterialTheme.colorScheme.background, CircleShape)
    Box(contentAlignment = Alignment.Center) {
        Row(horizontalArrangement = Arrangement.spacedBy((-18).dp)) {
            UserAvatar(name = "Mamá", size = 64.dp, showRing = true, modifier = Modifier.offset(y = 16.dp).then(halo))
            UserAvatar(name = "Daily Share", size = 92.dp, showRing = true, modifier = Modifier.zIndex(1f).then(halo))
            UserAvatar(name = "Papá", size = 64.dp, showRing = true, modifier = Modifier.offset(y = 16.dp).then(halo))
        }
    }
}
