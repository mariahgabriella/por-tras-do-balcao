# Por Trás do Balcão

> Controle de estoque para quem tem loja e não tem tempo para caderno, planilha ou calculadora.

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)

## O que é

Um app Android para loja pequena saber **o que tem, o que está acabando, quanto investiu e quanto vendeu**.
O dono entra com a conta Google, cria a loja e convida a equipe. O uso diário funciona sem internet e sincroniza quando a conexão volta.

```mermaid
flowchart LR
    A[Cadastrar produto] --> B[Estoque por local]
    F[Receber pedido] --> B
    B --> C[Vender ou movimentar]
    C --> D[Relatórios e análises]
    B --> E{Abaixo do mínimo?}
    E -->|Sim| G[Aviso, widget e reposição]
```

## O que dá para fazer

- Cadastrar produtos com foto, código de barras, SKU, unidade, categorias e variações.
- Registrar entrada, saída, ajuste e transferência entre locais, e fazer inventário.
- Cadastrar fornecedores, montar pedidos de compra e receber a mercadoria.
- Vender e ver receita, lucro, margem, curva ABC, giro e produtos parados.
- Exportar CSV e PDF e importar produtos por CSV.
- Receber aviso de estoque baixo, usar widget e atalhos e bloquear o app.
- Usar em português do Brasil, no celular ou no tablet.

Papéis: **Dono** (tudo), **Gerente** (catálogo, compras e relatórios) e **Funcionário** (consulta, movimenta e vende, sem ver custo).

## Como rodar

Você precisa do JDK 25, do Android SDK 35 e de um projeto no Firebase.

### 1. Firebase

1. Crie um projeto no [console do Firebase](https://console.firebase.google.com), **sem Google Analytics**.
2. Adicione um app Android com o pacote `com.kaigang.balcao`.
3. Cadastre o SHA-1 e o SHA-256 da sua chave de debug (cada computador tem a sua):
   ```bash
   ./gradlew signingReport
   ```
   Procure `Variant: debug` e cole os dois valores em Configurações do projeto → Seus apps.
4. Em Authentication, ative o provedor **Google**.
5. Crie o Firestore em modo produção, na região `southamerica-east1`.
6. Storage é opcional: ele exige o plano Blaze. Sem ele, a foto do produto fica só no aparelho.
7. Baixe o `google-services.json` e coloque em `app/`. Baixe de novo depois de mudar um SHA ou um provedor. O arquivo não vai para o Git.
8. Publique regras e índices com a Firebase CLI:
   ```bash
   firebase use --add
   firebase deploy --only firestore,storage
   ```
   Não rode `firebase init`: ele pode sobrescrever as regras do repositório.

Se o `signingReport` ou o build não achar o SDK, defina `ANDROID_HOME`.

### 2. Compilar

```bash
./gradlew assembleDebug lintDebug
```

### 3. Testar o release

```bash
./gradlew assembleRelease -PassinarComDebug
```

Isso assina com a chave de debug, só para teste no aparelho. A chave de publicação fica **fora do repositório**.
Depois de publicar na Play, copie o SHA-1 e o SHA-256 de "Assinatura de apps" do Play Console para o Firebase; sem isso o login Google falha na versão da loja.

## Documentos

| Arquivo | Conteúdo |
| :--- | :--- |
| `docs/PRD.md` | Requisitos, telas, dados e arquitetura |
| `docs/CANVAS.md` | Visão do produto |
| `docs/loja/` | Política de privacidade e texto da loja |
| `AGENTS.md` | Regras e convenções do código |
| `alteracoes.md` | Histórico de mudanças |

## Equipe

Grupo **Kaigang**, turma 3º ano B. Cada integrante precisa saber explicar a própria parte.

| Integrante | Responsabilidade no plano v2 |
| :--- | :--- |
| **Heitor** | Núcleo de dados, sessão, Room legado, PDFs e release |
| **Pedro** | Login, loja e equipe, compras, avisos e widget |
| **Ian** | Catálogo, estoque, inventário e bloqueio do app |
| **Mariah** | Vendas, relatórios e CSV |

O projeto é feito com apoio de ferramentas de IA, sob as regras combinadas pelo grupo (pasta `docs/`).
