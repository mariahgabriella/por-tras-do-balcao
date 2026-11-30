# Alterações

## 2026-11-30 — F0-1 — aplica o plugin de serviços

- Membro do commit: Heitor
- Commit: `fix(F0-1): aplica o plugin de serviços`
- Branch: adicoes-firebase
- Registro de IA: 62

### O que foi feito
Apliquei o plugin de serviços do Google no módulo `app`.

### Arquivos e configurações alterados
- `app/build.gradle.kts`: troquei o comentário por `alias(libs.plugins.google.services)`.
- `app/google-services.json`: colocado pelo grupo. Não foi alterado e fica fora do repositório (`.gitignore`).

### Por que
O arquivo de configuração agora existe, com o pacote `com.kaigang.balcao` e o cliente Web.

### Contexto e pendências
Quem não tiver o `google-services.json` não compila. Falta publicar as regras,
conferir no console e abrir o app num aparelho.

### Verificação
`./gradlew assembleDebug` passou, com a tarefa `processDebugGoogleServices`. `lintDebug` falha com JDK 25 (erro `25.0.3`), como antes. Numa cópia com JDK 21, sobrou 1 erro antigo (`PerfilScreen.kt:381`) e nenhum erro novo.

## 2026-11-30 — F0-5 — índices do Firestore e firebase.json

- Membro do commit: Heitor
- Commit: `chore(F0-5): índices do Firestore e firebase.json`
- Branch: adicoes-firebase
- Registro de IA: 61

### O que foi feito
Criei o `firestore.indexes.json` com os 5 índices da tabela do plano e o
`firebase.json` apontando para regras e índices.

### Arquivos e configurações alterados
- `firestore.indexes.json` (novo): índices de `movimentacoes`, `produtos` e `vendas`.
- `firebase.json` (novo): caminhos usados pelo deploy.

### Por que
Escrevi o `firebase.json` à mão porque a Firebase CLI não está instalada.

### Contexto e pendências
O deploy **não foi feito**. Depois de criar o projeto, rodar
`firebase deploy --only firestore,storage`.

### Verificação
`./gradlew assembleDebug` passou. `lintDebug` falha com JDK 25 (erro `25.0.3`), igual antes da mudança. Numa cópia com JDK 21, sobrou 1 erro antigo (`PerfilScreen.kt:381`) e nenhum erro novo. A verificação foi feita com a F0 completa (F0-1 a F0-5).

## 2026-11-30 — F0-4 — regras de segurança do Storage

- Membro do commit: Heitor
- Commit: `feat(F0-4): regras de segurança do Storage`
- Branch: adicoes-firebase
- Registro de IA: 60

### O que foi feito
Criei o `storage.rules` copiando o bloco do plano sem alterar nada.

### Arquivos e configurações alterados
- `storage.rules` (novo): leitura para membros; envio de JPEG até 2 MB para dono e gerente.

### Por que
As fotos precisam de regra própria no servidor.

### Contexto e pendências
Regras **não publicadas**. O bucket depende de o grupo aprovar o plano Blaze.

### Verificação
`./gradlew assembleDebug` passou. `lintDebug` falha com JDK 25 (erro `25.0.3`), igual antes da mudança. Numa cópia com JDK 21, sobrou 1 erro antigo (`PerfilScreen.kt:381`) e nenhum erro novo. A verificação foi feita com a F0 completa (F0-1 a F0-5).

## 2026-11-30 — F0-3 — regras de segurança do Firestore

- Membro do commit: Heitor
- Commit: `feat(F0-3): regras de segurança do Firestore`
- Branch: adicoes-firebase
- Registro de IA: 59

### O que foi feito
Criei o `firestore.rules` copiando o bloco do plano sem alterar nada.

### Arquivos e configurações alterados
- `firestore.rules` (novo): permissões por papel e por loja.

### Por que
As regras são quem garante as permissões no servidor. Mantive o texto do plano
para não decidir segurança sozinho.

### Contexto e pendências
Regras **não publicadas** e não testadas em emulador. Limite conhecido do plano:
o funcionário consegue ler o campo de custo.

### Verificação
`./gradlew assembleDebug` passou. `lintDebug` falha com JDK 25 (erro `25.0.3`), igual antes da mudança. Numa cópia com JDK 21, sobrou 1 erro antigo (`PerfilScreen.kt:381`) e nenhum erro novo. A verificação foi feita com a F0 completa (F0-1 a F0-5).

## 2026-11-30 — F0-2 — App.kt e permissão de internet

- Membro do commit: Heitor
- Commit: `feat(F0-2): App.kt e permissão de internet`
- Branch: adicoes-firebase
- Registro de IA: 58

### O que foi feito
Criei o `App.kt` com a classe `App` vazia, registrei em `android:name` e declarei
a permissão `INTERNET`.

### Arquivos e configurações alterados
- `app/src/main/java/com/example/portrasdobalcao/App.kt` (novo): classe Application com comentário de fronteira.
- `app/src/main/AndroidManifest.xml`: `android:name=".App"` e `INTERNET`.

### Por que
A nuvem precisa de internet, e o plano usa a classe Application como ponto de
partida. Não criei pastas vazias: o plano diz que elas nascem com o primeiro arquivo.

### Contexto e pendências
O `AppContainer` só muda na F1-7. Falta abrir o app num aparelho.

### Verificação
`./gradlew assembleDebug` passou. `lintDebug` falha com JDK 25 (erro `25.0.3`), igual antes da mudança. Numa cópia com JDK 21, sobrou 1 erro antigo (`PerfilScreen.kt:381`) e nenhum erro novo. A verificação foi feita com a F0 completa (F0-1 a F0-5).

## 2026-11-30 — F0-1 — catálogo com Firebase e remove Retrofit

- Membro do commit: Heitor
- Commit: `chore(F0-1): catálogo com Firebase e remove Retrofit`
- Branch: adicoes-firebase
- Registro de IA: 57

### O que foi feito
Adicionei ao catálogo o Firebase BoM 35.2.0, o Firestore, o plugin de serviços
4.6.0, o coroutines-play-services 1.10.2, o DataStore 1.1.7 e o
lifecycle-runtime-compose 2.8.7. Coloquei as bibliotecas no módulo `app` e tirei
o Retrofit e o conversor Gson. Declarei o plugin na raiz com `apply false`.

### Arquivos e configurações alterados
- `gradle/libs.versions.toml`: versões, bibliotecas e plugin novos.
- `build.gradle.kts`: plugin de serviços com `apply false`.
- `app/build.gradle.kts`: dependências novas, Retrofit removido, comentário sobre o plugin.

### Por que
O Retrofit não tinha uso no código. As versões estáveis mais novas do
lifecycle (2.11.1), do DataStore (1.3.0) e do coroutines (1.11.0) não compilam
com AGP 8.7.3 e Kotlin 2.0.21. Usei versões que compilam, sem atualizar AGP nem
Kotlin, porque isso é decisão do grupo.

### Contexto e pendências
O plugin **não** foi aplicado no módulo `app`, porque não há
`app/google-services.json`. O grupo precisa criar o projeto no console
(applicationId `com.kaigang.balcao`) e depois aplicar o plugin. O grupo também
precisa aprovar as versões abaixo das mais novas.

### Verificação
`./gradlew assembleDebug` passou. `lintDebug` falha com JDK 25 (erro `25.0.3`), igual antes da mudança. Numa cópia com JDK 21, sobrou 1 erro antigo (`PerfilScreen.kt:381`) e nenhum erro novo. A verificação foi feita com a F0 completa (F0-1 a F0-5).
