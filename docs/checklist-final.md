# Checklist final do redesenho

Este arquivo reúne o que foi verificado por código e o que ainda precisa ser testado em aparelho.
Ele fecha o redesenho (R0 a R3). Marque cada caixa só depois de testar de fato.

**Testado em:** *(modelo e versão do Android, pelo menos 2 aparelhos)*

## 1. Verificação feita (sem aparelho)

- [x] `./gradlew assembleDebug lintDebug` passou, em cópia de build com JDK 21. Com o JDK 25 o lint também passa desde que `gradle.properties` tenha `android.experimental.lint.version=9.5.3` (conferido em 2026-12-01, na rodada Q).
- [x] Imports de `com.google.firebase` só em `data/` e no `AppContainer`.
- [x] Dinheiro em `Long` (centavos). `Double` só aparece em percentuais e razões (margem, giro, variação) e no modelo legado da v1.0.
- [x] Nenhum `await()` em escrita do Firestore (o único `await()` encontrado é uma leitura, na importação).
- [x] `google-services.json` e `local.properties` ficam fora do Git (`.gitignore`). Nenhum `.jks`, `.keystore`, `.apk` ou `.aab` no projeto.
- [x] Só existe `res/values/` (pt-BR). `locales_config.xml` lista só `pt-BR`.

## 2. Testes em aparelho (com a Mel)

### Sessão e entrada (R2-1, R2-6, R3-13)

- [ ] Abrir Perfil, Vender e o formulário de produto; matar o app com `adb shell am kill com.kaigang.balcao` em segundo plano e reabrir. Carrega, ou mostra erro com "Tentar de novo".
- [ ] Entrar sem loja e tocar em "Sair da conta".
- [ ] Primeiro acesso em modo avião: a splash mostra erro depois de 10 s.
- [ ] Falha real da biometria (várias tentativas erradas) mostra mensagem; cancelar não mostra erro.

### Produtos e foto (R2-2, R2-3, R2-5, R3-1, R3-2, R3-3)

- [ ] Produto com quantidade 1, 4, 1000 e 99999 e nome longo, com fonte em 200%.
- [ ] Cadastrar com foto da câmera e da galeria; ver a foto em Produtos, Estoque e Vender; trocar a foto e conferir.
- [ ] Ocultar todos os produtos e restaurar um; ocultar um produto que está no carrinho.
- [ ] Formulário: teclado sobre o botão Salvar, fonte em 200%, voltar com o gesto (aviso de descartar).
- [ ] Detalhe do produto com os três papéis; o funcionário não vê custo.
- [ ] Lista de Produtos com muitas categorias (o menu Ordenar pode ficar longo).

### Estoque e vendas (R2-4, R3-4, R3-5)

- [ ] +/− no Estoque com um e com vários locais; Desfazer volta a unidade.
- [ ] Finalizar uma venda e ver "Venda registrada"; ocultar um produto e ver o aviso certo.
- [ ] Vender em modo avião: o saldo muda na hora e sincroniza depois.

### Históricos e relatórios (R3-6, R3-7, R3-8)

- [ ] Históricos agrupados por dia, com a virada de dia e o fuso.
- [ ] Resumo: tocar no marcador do gráfico; voltar do segundo plano depois da meia-noite e conferir o "Hoje".
- [ ] Análises: giro com estoque médio decimal (por exemplo, "Vendeu 5 de 12,5").

### Perfil, compras e conferência (R3-9 a R3-12)

- [ ] Perfil com os três papéis.
- [ ] Pedido de compra em cada situação, e leitura de um código que não existe.
- [ ] Conferir estoque com e sem Google Play Services (aviso do leitor, progresso, "Concluir conferência").
- [ ] Ocultar fornecedor (confirmação sem Desfazer) e trocar o papel de um membro.

### Notificação, widget e Sobre (R3-14)

- [ ] Widget em tema claro e em tema escuro.
- [ ] Aviso de sincronização com a barra de baixo visível e escondida (a posição é fixa, 80 dp).
- [ ] Sobre mostra Heitor, Mariah, Pedro e Ian.

## 3. Acessibilidade e aparelhos

- [ ] TalkBack: login, criar produto, movimentar, vender e ler um relatório.
- [ ] Accessibility Scanner nas telas novas.
- [ ] Tablet (emulador) e paisagem no celular, sem corte.
- [ ] Build `release` assinado com a chave de debug (`./gradlew assembleRelease -PassinarComDebug`): login, produto, venda, foto, scanner, exportar, notificação.

## 4. Pendências abertas do M5 (fora do redesenho)

Assinatura com keystore, testes de corredor em `docs/teste-instalacao.md` (arquivo ainda não existe), issue, PR e release `v0.9-beta` e divergência de cor no Canvas (`#FFFC99`). O `.kotlin/` já está no `.gitignore`.

## 4. Correções da rodada Q (revisão geral)

Tudo abaixo foi feito só por código; nenhuma caixa foi testada em aparelho.

- [ ] Produto com custo zero salva; editar só o preço em um aparelho e só o nome em outro não desfaz a mudança do primeiro (Q1-1).
- [ ] Importar CSV com SKU repetido no arquivo mostra o motivo; importar com quantidade grava produto e histórico sem erro de regra (Q1-2).
- [ ] Convite: a primeira pessoa entra; a segunda, com o mesmo código, recebe "Convite inválido" (Q1-3). Publicar antes as regras: `firebase deploy --only firestore`.
- [ ] Venda feita offline que o servidor recusa mostra "O servidor não aceitou a última venda" (Q1-4).
- [ ] Estoque em "Todos os locais": o − tira de um local que tem saldo; no filtro por local, a linha mostra o total; a busca por nome acha o produto (Q2-1).
- [ ] Restaurar um produto cujo SKU foi usado por outro mostra o aviso e não restaura (Q2-2).
- [ ] Vender com o teclado aberto: busca e botão Finalizar continuam visíveis (Q2-3).
- [ ] Sair da loja como funcionário e como dono (com e sem outro dono); Tornar dono em Equipe (Q2-4, Q2-5).
- [ ] Excluir conta com internet, em modo avião e escolhendo outra conta no Google; conferir no console do Firebase que o usuário sumiu de Authentication (Q2-4, Q2-5, Q2-6).
- [ ] Botão flutuante legível nos temas claro e escuro, em Produtos, Categorias, Locais e Fornecedores (Q3-1).
- [ ] Publicar as regras do Firestore antes de testar convite, sair da loja e excluir conta; sem isso a regra antiga nega as três.
