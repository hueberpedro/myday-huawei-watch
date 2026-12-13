# MyDay — app Lite Wearable para Huawei Watch GT 7 Pro

Protótipo pessoal, em português, de um app **Lite Wearable** (FA model,
HML/CSS/JS) para tela redonda de **466×466**, acompanhado de um app
companheiro Android em **Kotlin** e de ferramentas em **Python**.

A ideia é simples: reunir no pulso, em telas rápidas de ler, um resumo
do dia — agenda, sono, corpo, contas e uma meta financeira — a partir
de um único arquivo JSON validado por um contrato de dados.

> **Dados de exemplo:** todos os valores do código e do
> `myday-data.example.json` são fictícios e genéricos (passos, sono,
> contas e meta de exemplo). Nenhum dado real de saúde ou de finanças
> faz parte deste projeto.

## Telas do relógio

Tema escuro minimalista (fundo preto, destaque turquesa, texto branco),
com um menu inicial e cinco telas:

| Tela | O que mostra |
| --- | --- |
| **Hoje** | Dia da semana e data em destaque, com a lista de compromissos (hora e título). |
| **Sono** | Resumo do sono: duração total em destaque, número de despertares, qualidade e uma frase-resumo em português. |
| **Corpo** | Passos, batimentos (bpm), oxigênio no sangue (SpO₂) e nível de estresse em português, com o valor numérico. |
| **Contas** | Lista de contas com nome, valor e vencimento em linguagem simples (ex.: “hoje”, “em 3 dias”). |
| **Meta** | Título da meta, percentual atingido em destaque, valor guardado e valor-alvo. |

As imagens de pré-visualização das telas e os ícones binários não estão
nesta cópia de vitrine, porque o envio utilizado aceita apenas arquivos
de texto UTF-8; por isso as telas são descritas acima em texto.

## Arquitetura

O relógio não busca dados sozinho. O fluxo planejado é:

```text
gerador externo -> myday.json -> companheiro Android (importa/valida)
    -> pacotes de até 1 KB -> Wear Engine P2P (Bluetooth)
    -> MyDay no relógio monta, valida e exibe
```

- **Contrato de dados:** `myday-data.example.json` (versão 1), com as
  seções `hoje`, `sono`, `corpo`, `contas` e `meta`.
- **Protocolo de pacotes:** como as mensagens P2P para lite wearable
  têm limite de 1 KB, o JSON é dividido em pacotes
  `{"tipo":"myday","parte":1,"total":N,"dados":"<trecho>"}`; ao
  concatenar os campos `dados` na ordem, o JSON original é remontado.
- **Recepção no relógio:** `common/receber.js` monta os pacotes
  (aceitando chegada fora de ordem e duplicados), valida o JSON —
  seções obrigatórias, resumo do sono, nível de estresse e faixas de
  valores — e atualiza o `common/store.js` que alimenta as telas.
- **Companheiro Android:** tela única em Kotlin para colar ou importar
  o `myday.json`, validar o contrato e empacotar para envio
  (`Contrato.kt`, `EnviadorRelogio.kt`, `MainActivity.kt`).

## Estrutura do repositório

- `entry/src/main/js/MainAbility/pages/` — menu (`index`) e as telas
  `hoje`, `sono`, `corpo`, `contas` e `meta`, cada uma com
  HML + CSS + JS.
- `entry/src/main/js/MainAbility/common/` — `store.js` (dados exibidos,
  de exemplo) e `receber.js` (montagem, validação e atualização).
- `entry/src/main/config.json` — configuração do módulo Lite Wearable
  e registro das páginas.
- `AppScope/`, `hvigor/`, `build-profile.json5`, `oh-package.json5`,
  `hvigorfile.ts` — configuração do projeto HarmonyOS/DevEco.
- `companheiro-android/` — app Android em Kotlin com projeto Gradle e
  script de build manual de debug (`build-debug.sh`, que lê a senha da
  keystore de debug da variável de ambiente
  `DEBUG_KEYSTORE_PASSWORD`; nenhuma chave ou senha fica no código).
- `tools/` — `gerar-myday-json.py` (gera/valida o `myday.json`) e
  `empacotar-myday.py` (divide o JSON em pacotes de até 1 KB).
- `myday-data.example.json` — exemplo completo e fictício do contrato.

## Como experimentar as ferramentas

```bash
python3 tools/gerar-myday-json.py            # gera myday.json de exemplo
python3 tools/empacotar-myday.py myday.json  # mostra os pacotes de até 1 KB
```

O app do relógio é aberto/importado no DevEco Studio como projeto Lite
Wearable (módulo `entry`), e o companheiro pode ser aberto no Android
Studio a partir de `companheiro-android/`.

## Estado do projeto

Protótipo em desenvolvimento, com transparência sobre o que já existe:

- ✅ Telas do relógio, contrato de dados, validação e protocolo de
  pacotes de 1 KB implementados e testados localmente.
- ✅ Companheiro Android importa, valida e empacota o JSON; o envio
  atual é um **teste local** que apenas registra os pacotes.
- ⏳ Envio real via Wear Engine ainda não ligado: depende de permissão
  Wear Engine, assinatura do app e registro do dispositivo — etapas
  documentadas como TODO em `EnviadorWearEngine.kt` e em `app.js`,
  sem inventar APIs não confirmadas na documentação oficial.

## Tecnologias

HML · CSS · JavaScript · Kotlin · Python · HarmonyOS Lite Wearable ·
Huawei Wear Engine (planejado) · Android

---

Projeto de portfólio de **Hueber Pedro**.
