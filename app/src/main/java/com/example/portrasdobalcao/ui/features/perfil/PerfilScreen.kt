package com.example.portrasdobalcao.ui.features.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.example.portrasdobalcao.R
import com.example.portrasdobalcao.domain.model.Papel
import com.example.portrasdobalcao.domain.podeEditarLoja
import com.example.portrasdobalcao.domain.podeGerirEquipe
import com.example.portrasdobalcao.domain.podeVerCusto
import com.example.portrasdobalcao.data.prefs.TemaApp
import com.example.portrasdobalcao.ui.components.BarraTopo
import com.example.portrasdobalcao.ui.components.CampoComRotulo
import com.example.portrasdobalcao.ui.components.CartaoApp
import com.example.portrasdobalcao.ui.components.DivisorFino
import com.example.portrasdobalcao.ui.components.SeletorSegmentado
import com.example.portrasdobalcao.ui.components.TituloSecao
import com.example.portrasdobalcao.ui.components.rotulo
import com.example.portrasdobalcao.ui.theme.PorTrasDoBalcaoTheme
import com.example.portrasdobalcao.util.formatarMoeda

// Desenha o Perfil; o que cada pessoa vê depende do papel.
@Composable
fun PerfilScreen(
    estado: PerfilUiState,
    onTemaChange: (TemaApp) -> Unit,
    onAbrirEditarDados: () -> Unit,
    onAbrirEquipe: () -> Unit,
    onAbrirSobre: () -> Unit,
    mostrarImportacao: Boolean,
    onImportar: () -> Unit,
    onPedirSair: () -> Unit,
    onConfirmarSair: () -> Unit,
    onPedirSairDaLoja: () -> Unit,
    onConfirmarSairDaLoja: () -> Unit,
    onPedirExcluirConta: () -> Unit,
    onConfirmarExcluirConta: () -> Unit,
    onFecharDialogo: () -> Unit,
    onEditNomeLojaChange: (String) -> Unit,
    onEditCategoriaChange: (String) -> Unit,
    onSalvarDados: () -> Unit,
    onMensagemConsumida: () -> Unit,
    onTentarDeNovo: () -> Unit,
    // Preferências deste aparelho, desenhadas por quem monta a tela.
    secoesDoAparelho: @Composable () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val contexto = LocalContext.current

    LaunchedEffect(estado.mensagem) {
        val mensagem = estado.mensagem ?: return@LaunchedEffect
        val texto = when (mensagem) {
            MensagemPerfil.DADOS_SALVOS -> contexto.getString(R.string.perfil_dados_salvos)
            MensagemPerfil.ERRO_SALVAR -> contexto.getString(R.string.perfil_erro_salvar)
            MensagemPerfil.DONO_PRECISA_PASSAR -> contexto.getString(R.string.perfil_dono_precisa_passar)
            MensagemPerfil.ERRO_EXCLUIR -> contexto.getString(R.string.perfil_erro_excluir)
        }
        snackbarHostState.showSnackbar(texto)
        onMensagemConsumida()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraTopo(titulo = stringResource(R.string.perfil_titulo)) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val usuario = estado.usuario
        when {
            estado.carregando || estado.ocupado -> EstadoCarregando(Modifier.padding(padding))

            estado.erro || usuario == null -> Column(
                Modifier.padding(padding).fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.comum_erro_carregar), textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onTentarDeNovo) { Text(stringResource(R.string.comum_tentar_de_novo)) }
            }

            else -> Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                // Cabeçalho
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(usuario.iniciais)
                    Spacer(Modifier.height(12.dp))
                    Text(usuario.nomeLoja, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "${usuario.nomeUsuario} · ${usuario.categoria} · ${stringResource(estado.papel.rotulo)}",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(24.dp))
                TituloSecao(stringResource(R.string.perfil_secao_resumo))
                CartaoApp(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(16.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.perfil_resumo_produtos),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                estado.totalProdutos.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        if (estado.papel.podeVerCusto()) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    stringResource(R.string.perfil_resumo_investido),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    formatarMoeda(estado.totalInvestido),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }

                if (estado.papel.podeEditarLoja() || estado.papel.podeGerirEquipe()) {
                    Spacer(Modifier.height(20.dp))
                    TituloSecao(stringResource(R.string.perfil_secao_conta))
                    CartaoApp(Modifier.fillMaxWidth()) {
                        if (estado.papel.podeEditarLoja()) {
                            LinhaMenu(Icons.Outlined.Edit, stringResource(R.string.perfil_editar_dados), onAbrirEditarDados)
                        }
                        if (estado.papel.podeGerirEquipe()) {
                            DivisorFino()
                            LinhaMenu(Icons.Outlined.Group, stringResource(R.string.equipe_titulo), onAbrirEquipe)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                TituloSecao(stringResource(R.string.perfil_secao_aparencia))
                SeletorSegmentado(
                    opcoes = listOf(
                        TemaApp.CLARO to stringResource(R.string.perfil_tema_claro),
                        TemaApp.ESCURO to stringResource(R.string.perfil_tema_escuro),
                        TemaApp.SISTEMA to stringResource(R.string.perfil_tema_sistema),
                    ),
                    selecionado = estado.tema,
                    onSelecionar = onTemaChange,
                )

                secoesDoAparelho()

                Spacer(Modifier.height(20.dp))
                TituloSecao(stringResource(R.string.perfil_secao_app))
                CartaoApp(Modifier.fillMaxWidth()) {
                    if (mostrarImportacao) {
                        LinhaMenu(Icons.Outlined.Download, stringResource(R.string.importacao_menu), onImportar)
                        DivisorFino()
                    }
                    LinhaMenu(Icons.Outlined.Info, stringResource(R.string.perfil_sobre), onAbrirSobre)
                }

                Spacer(Modifier.height(20.dp))
                OutlinedButton(
                    onClick = onPedirSair,
                    modifier = Modifier.fillMaxWidth(),
                    perigo = true,
                    icone = Icons.AutoMirrored.Filled.Logout,
                )

                // ── Conta: saídas que não se desfazem ──
                BotaoTexto(
                    texto = stringResource(R.string.perfil_sair_loja),
                    onClick = onPedirSairDaLoja,
                    modifier = Modifier.fillMaxWidth(),
                    perigo = true,
                )
                BotaoTexto(
                    texto = stringResource(R.string.perfil_excluir_conta),
                    onClick = onPedirExcluirConta,
                    modifier = Modifier.fillMaxWidth(),
                    perigo = true,
                )
            }
        }
    }

    when (estado.dialogo) {
        DialogoPerfil.NENHUM -> Unit

        DialogoPerfil.SAIR -> AlertDialog(
            onDismissRequest = onFecharDialogo,
            title = { Text(stringResource(R.string.perfil_sair_titulo)) },
            text = { Text(stringResource(R.string.perfil_sair_texto)) },
            confirmButton = {
                TextButton(onClick = onConfirmarSair) {
                    Text(stringResource(R.string.perfil_sair), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = onFecharDialogo) { Text(stringResource(R.string.comum_cancelar)) } },
        )

        DialogoPerfil.SAIR_DA_LOJA -> DialogoConfirmacao(
            titulo = stringResource(R.string.perfil_sair_loja_titulo),
            texto = stringResource(R.string.perfil_sair_loja_texto),
            rotuloConfirmar = stringResource(R.string.perfil_sair_loja),
            onConfirmar = onConfirmarSairDaLoja,
            onCancelar = onFecharDialogo,
            perigo = true,
        )

        DialogoPerfil.EXCLUIR_CONTA -> DialogoConfirmacao(
            titulo = stringResource(R.string.perfil_excluir_titulo),
            texto = stringResource(R.string.perfil_excluir_texto),
            rotuloConfirmar = stringResource(R.string.perfil_excluir_conta),
            onConfirmar = onConfirmarExcluirConta,
            onCancelar = onFecharDialogo,
            perigo = true,
        )

        DialogoPerfil.EDITAR_DADOS -> AlertDialog(
            onDismissRequest = onFecharDialogo,
            title = { Text(stringResource(R.string.perfil_editar_titulo)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_nome),
                        valor = estado.editNomeLoja,
                        onValorChange = onEditNomeLojaChange,
                        isError = estado.nomeLojaVazio,
                        mensagemErro = if (estado.nomeLojaVazio) stringResource(R.string.comum_campo_vazio) else null,
                    )
                    Spacer(Modifier.height(12.dp))
                    CampoComRotulo(
                        rotulo = stringResource(R.string.loja_categoria),
                        valor = estado.editCategoria,
                        onValorChange = onEditCategoriaChange,
                        isError = estado.categoriaVazia,
                        mensagemErro = if (estado.categoriaVazia) stringResource(R.string.comum_campo_vazio) else null,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onSalvarDados) { Text(stringResource(R.string.comum_salvar)) }
            },
            dismissButton = { TextButton(onClick = onFecharDialogo) { Text(stringResource(R.string.comum_cancelar)) } },
        )
    }
}

@Composable
private fun LinhaMenu(icone: ImageVector, texto: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Text(texto, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// Iniciais da loja sobre a cor primária.
@Composable
private fun Avatar(iniciais: String) {
    Box(
        Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            iniciais,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

private val estadoPreview = PerfilUiState(
    carregando = false,
    usuario = UsuarioUi("HangHigh", "Nico Bellic", "Roupas", null),
    papel = Papel.DONO,
    totalProdutos = 1,
    totalInvestido = 200.0,
)

@Composable
private fun PerfilPreviewConteudo() {
    PerfilScreen(
        estado = estadoPreview,
        onTemaChange = {}, onAbrirEditarDados = {}, onAbrirEquipe = {}, onAbrirSobre = {}, mostrarImportacao = false, onImportar = {}, cadastros = emptyList(), onPedirSair = {},
        onConfirmarSair = {}, onPedirSairDaLoja = {}, onConfirmarSairDaLoja = {}, onPedirExcluirConta = {},
        onConfirmarExcluirConta = {}, onFecharDialogo = {}, onEditNomeLojaChange = {}, onEditCategoriaChange = {}, onEditDiasParadoChange = {},
        onSalvarDados = {}, onMensagemConsumida = {}, onTentarDeNovo = {},
    )
}

@Preview(name = "Perfil claro", showSystemUi = true)
@Composable
private fun PerfilClaroPreview() {
    PorTrasDoBalcaoTheme(darkTheme = false) { PerfilPreviewConteudo() }
}

@Preview(name = "Perfil escuro", showSystemUi = true)
@Composable
private fun PerfilEscuroPreview() {
    PorTrasDoBalcaoTheme(darkTheme = true) { PerfilPreviewConteudo() }
}
