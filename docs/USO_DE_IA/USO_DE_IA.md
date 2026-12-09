# Uso de IA no projeto Atrás do Balcão

Última atualização: 08/12/2026.

## 1. Objetivo

Este documento registra como ferramentas de Inteligência Artificial foram usadas no desenvolvimento do app **Atrás do Balcão**, de forma transparente e rastreável. Ele complementa o `AGENTS.md`, que define as regras que toda IA deve seguir neste repositório, e o Bloco 10 do `docs/CANVAS.md`, que descreve o acordo de trabalho do grupo com IA.

O princípio do grupo (Kaigang) é simples: a IA ajuda a escrever, mas **o grupo decide** e **cada integrante precisa saber explicar tudo o que entrou no projeto**.

## 2. Ferramentas utilizadas

| Ferramenta | Para que foi usada | Recursos |
| :---- | :---- | :---- |
| Gemini (Android Studio) | Implementação do app em Kotlin: telas, entidades, ViewModels e ajustes de configuração, sempre orientada pelo grupo | Chat, Agent Mode, Explain Code |
| Claude Code | Marco M5: tema, ícones, build, `.gitignore` e documentação da assinatura do APK, conforme os registros do plano de commits | Não informado nos registros |
| Claude (Anthropic) | Apoio à documentação: organização de issues, orientação de uso de Git/GitHub e redação deste documento | Chat |

Os recursos de IA permitidos no projeto são **Chat**, **Agent Mode** e **Explain Code**. O uso de qualquer outro recurso (Ask Gemini no Logcat, Generate Unit Tests, Transform UI) deve ser combinado antes com o grupo.

A ferramenta nem sempre foi anotada: dos registros de 47 a 215, só sete trazem o campo "Ferramenta" (todos Gemini, Agent Mode). Nos demais, a ferramenta usada não foi registrada.

## 3. Regras seguidas pelo grupo

Regras gerais definidas no `AGENTS.md`:

1. A IA não pode tomar decisões (arquitetura, bibliotecas, nomes importantes de variáveis, fluxo de telas etc.) sem aprovação do grupo.
2. Todos os integrantes devem compreender o código utilizado. Ninguém deve ter no projeto um trecho que não sabe explicar.
3. A IA não deve adicionar ao código nada que não tenha sido pedido: sem funcionalidades extras, sem melhorias não solicitadas e sem bibliotecas novas por conta própria.

Combinados do grupo:

- Ninguém clica em "Accept" no Agent Mode sem ler a mudança inteira antes.
- Quem aceitou o código escreve o comentário de fronteira daquele arquivo.
- Antes de cada marco do cronograma, o grupo revisa junto se alguém não entende alguma parte do que foi feito.
- Nenhuma chave de API ou senha é colada em um prompt de IA.
- O grupo faz revisões semanais, com um relatório curto de cada integrante sobre o que fez.

## 4. Como os resultados são avaliados e aproveitados

- Toda mudança sugerida pela IA é lida por inteiro antes de ser aceita.
- O código aceito passa a ter um responsável, que o comenta e consegue explicá-lo. O comentário de fronteira (o que faz, por que existe, o que quebra se sumir) estava em 87 dos 129 arquivos `.kt` em 07/12/2026. Os demais estão sendo escritos por quem aceitou cada arquivo.
- Cada integrante é responsável por explicar a sua parte na apresentação final:

| Parte do código | Responsável |
| :---- | :---- |
| Telas (`ui/`) | Ian |
| Dados (`data/`) | Heitor |
| Identidade visual e recursos | Mariah |
| Build e artefatos de loja | Pedro |

- O histórico de commits mostra quem integrou cada parte ao projeto. O `AUTORIA.md` compara isso com a divisão acima e mostra os casos em que quem criou o arquivo não é quem o explica. Nesses casos, o grupo combinou uma revisão cruzada antes da apresentação.

## 5. Prompts originais e reconstruídos

Os registros desta pasta não têm todos a mesma origem. A tabela diz, para cada grupo, se o texto é original ou se foi reconstruído depois. O grupo prefere deixar isso claro a apresentar texto reconstruído como se fosse a conversa real.

| Registros | Quantidade | Situação | Como saber |
| :---- | :---- | :---- | :---- |
| 01 a 46 | 46 pares | **Reconstruídos depois.** Foram escritos a partir de um relatório de prompts do grupo que se declarava simulado. Não são cópias das conversas, e a ferramenta indicada é a que o grupo informou, pois o Git não a registra. | Cada prompt traz "Natureza do registro: reconstruído". |
| 47 a 50 | 4 pares | **Originais.** Foram registrados durante a Atividade 07 ("Os Quatro Estados da Tela"): é o texto enviado ao Gemini no Android Studio e, no registro 47, a resposta que ele devolveu. | Texto do pedido sem resumo; o 47 traz a "Resposta da IA". |
| 51 a 215 | 165 pares | **Registros do plano, não cópias literais.** Cada um traz o pedido feito à IA com as palavras do grupo e o resultado aceito. Os de 57 a 215 trazem o ID do plano (por exemplo, F1-2). Não trazem a resposta original da IA e, na maioria, não informam a ferramenta. | Campo "ID do plano"; ausência do campo "Resposta da IA". |
| 57 a 62 e 64 a 67, arquivos `.md` soltos na pasta | 10 registros | **Reconstruídos depois**, a partir das instruções dadas à IA no plano de commits do marco M5 (Claude Code). Têm o mesmo número de outros registros da tabela, e o arquivo solto os distingue. | O próprio arquivo diz: "Não é cópia literal da conversa". |

No total são 215 pares numerados, mais os 10 registros soltos do M5.

Daqui para a frente, a regra do grupo é registrar o prompt exatamente como foi enviado e a resposta exatamente como foi recebida, no momento do uso, e só marcar como "reconstruído" o que for escrito depois.

## 6. O que foi aproveitado, ajustado e descartado

**Aproveitado**

- Sequência de comandos Git/Git Bash sugerida pelo Claude (criar a branch, mover o arquivo com `git mv`, commit e push). Pedro executou cada comando e conferiu o resultado com `git status`.
- Estrutura da pasta `docs/USO_DE_IA/` com as subpastas `prompts/` e `outputs/`, incluindo arquivos `.gitkeep` para o Git versionar as pastas vazias.
- Comando sugerido pelo Claude para atualizar as referências ao caminho antigo `docs/USO_DE_IA.md` no `docs/CANVAS.md`. Pedro conferiu o resultado com `git diff` e com uma nova busca.
- Atividade 07: a tela principal passou a tratar os quatro estados com um `when`, sem `else`. O resultado foi aceito pelo grupo sem alterações (registro 51).

**Ajustado**

- A primeira resposta do Gemini para o `UiState` (registro 47) veio com nomes em inglês (`Loading`, `Empty`, `Success`, `Error`) e com `List<Any>`. O grupo pediu nomes em português, `Erro` com uma mensagem, `Sucesso` com a lista da entidade que já existia e nenhuma entidade nova (registro 48).
- O Claude não conseguiu abrir o repositório no GitHub. Por isso Pedro rodou comandos no terminal e enviou as saídas, e os textos foram feitos só com o que apareceu nelas.
- O Claude sugeriu copiar um arquivo pronto com `cp`, mas isso não era possível porque o arquivo não estava no computador de Pedro. Ele colou o texto direto no arquivo do repositório.
- O `AGENTS.md` citava o `applicationId` `br.edu.ifpe.atrasdobalcao` e a estrutura `br/edu/ifpe/atrasdobalcao/`, mas o código usa `com.example.portrasdobalcao`. O arquivo foi corrigido e hoje cita o pacote certo.

**Descartado**

- O `else` no `when` dos estados da tela. O grupo o proibiu já no pedido ao Gemini (registro 48), porque ele desliga a verificação do compilador que avisa quando um estado foi esquecido.
- Tratar os 46 primeiros registros como originais. Eles foram reconstruídos depois e estão marcados assim.

## 7. Organização dos registros

Os registros de uso de IA ficam na pasta `docs/USO_DE_IA/`:

```
docs/USO_DE_IA/
├── USO_DE_IA.md   # este documento
├── INDICE.md      # lista dos registros
├── AUTORIA.md     # quem fez cada parte, pelo histórico do Git
├── prompts/       # prompts enviados às ferramentas de IA
└── outputs/       # respostas e resultados gerados pelas ferramentas
```

Prompt e saída com o mesmo número formam um par. Os nomes dos arquivos seguem convenções diferentes porque foram criados por pessoas diferentes, em fases diferentes: os registros de 01 a 46 usam `NN-nome-prompt.md` e `NN-nome-output.md`, e os de 47 em diante usam `NN-prompt` e `NN-output`, sem extensão.

## 8. Responsabilidade

O uso de IA não retira a responsabilidade do grupo sobre o projeto. Qualquer integrante deve ser capaz de abrir o projeto, explicar o que cada parte faz e fazer uma pequena mudança sozinho.
