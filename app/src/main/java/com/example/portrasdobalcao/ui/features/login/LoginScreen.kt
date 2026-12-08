package com.example.portrasdobalcao.ui.features.login

import androidx.compose.ui.semantics.semantics
import com.example.portrasdobalcao.ui.theme.Espaco
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.portrasdobalcao.ui.components.larguraDeFormulario
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.ui.components.LogoApp
import com.example.portrasdobalcao.ui.theme.PorTrasDoBalcaoTheme

/*
 * O que faz: tela de entrada, com o botão do Google.
 * Por que existe: é o único caminho para entrar no app.
 * O que quebra se sumir: quem não está logado não passa daqui.
 */
@Composable
fun LoginScreen(
    estado: LoginUiState,
    onEntrar: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .larguraDeFormulario()
                .verticalScroll(rememberScrollState())
                .padding(Espaco.MuitoGrande),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            LogoApp(tamanho = 96.dp)
            Spacer(Modifier.height(Espaco.Grande))
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Espaco.Pequeno))
            // Uma frase diz o que o app faz antes de pedir a conta.
            Text(
                stringResource(R.string.login_frase),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Espaco.MuitoGrande))
            if (estado.entrando) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = onEntrar,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(stringResource(R.string.login_entrar_google), fontWeight = FontWeight.Bold)
                }
            }
            estado.erro?.let {
                Spacer(Modifier.height(Espaco.Medio))
                Text(stringResource(it), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }
        }
    }
}

@Preview(name = "Login claro", showSystemUi = true)
@Composable
private fun LoginClaroPreview() {
    PorTrasDoBalcaoTheme(darkTheme = false) { LoginScreen(LoginUiState(), onEntrar = {}) }
}

@Preview(name = "Login escuro", showSystemUi = true)
@Composable
private fun LoginEscuroPreview() {
    PorTrasDoBalcaoTheme(darkTheme = true) { LoginScreen(LoginUiState(), onEntrar = {}) }
}
