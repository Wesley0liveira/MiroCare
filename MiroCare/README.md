# 🐶 MiroCare

Assistente completo para gerenciamento de medicamentos do Miro. Android nativo,
Kotlin + Jetpack Compose, Room, AlarmManager, notificações em tela cheia e
widget (Glance) com cores dinâmicas.

## Como abrir o projeto

1. Abra o **Android Studio** (Koala/Ladybug ou mais recente).
2. `File > Open` e selecione a pasta `MiroCare` (a raiz deste projeto).
3. Aguarde o Gradle sincronizar (vai baixar as dependências do Compose BOM
   2024.06, Room 2.6.1, Glance 1.1.0 etc — é necessário estar conectado à
   internet e ter acesso ao repositório `google()`/`mavenCentral()`).
4. Rode em um dispositivo/emulador com **Android 8.0 (API 26) ou superior**.

## O que já está pronto

- ✅ Arquitetura MVVM + Repository Pattern + StateFlow + Room + Compose Navigation
- ✅ Room configurado com 3 tabelas (`medicamentos`, `historico`, `perfil`) e
  **seed automático** dos 3 medicamentos do Miro (SAME 215mg, Bezafibrato 40mg,
  Manipulado Renal) na primeira execução
- ✅ Dashboard com contagem regressiva, cartões de estatística e botão
  "Administrar Agora"
- ✅ Cadastro/edição de medicamentos com todas as frequências pedidas (diário,
  12h, 24h, 48h, semanal, personalizado)
- ✅ Alarmes via `AlarmManager.setExactAndAllowWhileIdle`, com `BootReceiver`
  para re-agendar tudo após reiniciar o aparelho
- ✅ Notificação de alta prioridade + tela de alarme em tela cheia (funciona
  com o aparelho bloqueado), com os botões "JÁ DEI" e "LEMBRAR EM 10 MIN"
- ✅ Histórico agrupado por dia
- ✅ Perfil do Miro
- ✅ Widget Android (Glance/Compose) com cores dinâmicas (verde/amarelo/vermelho)
- ✅ Tema Material Design 3 com paleta azul petróleo + verde veterinário,
  suporte a tema claro/escuro

## ⚠️ Assets que você precisa substituir

Como o projeto foi gerado sem acesso às imagens reais do Miro, os seguintes
arquivos são **placeholders vetoriais** e devem ser substituídos pelos
arquivos reais antes de gerar o APK final:

| Arquivo | Uso |
|---|---|
| `app/src/main/res/drawable/ic_dog_sitting.xml` | Miro sentado (tela inicial) |
| `app/src/main/res/drawable/ic_dog_walking.xml` | Miro andando (próximo medicamento) |
| `app/src/main/res/drawable/ic_dog_smiling.xml` | Miro sorrindo (medicamento administrado) |
| `app/src/main/res/drawable/ic_dog_licking_paw.xml` | Miro lambendo a pata (lembrete de alimentação) |
| `app/src/main/res/drawable/ic_dog_lying.xml` | Miro deitado (nenhum pendente) |
| `app/src/main/res/drawable/ic_miro_photo_placeholder.xml` | Foto de perfil / tela de alarme |
| `app/src/main/res/drawable/ic_launcher_foreground.xml` | Ícone do app (arte circular) |
| `app/src/main/res/raw/alarm_sound.mp3` | Som de alarme (arquivo vazio — substitua por um `.mp3`/`.ogg` real) |

Você pode simplesmente colar arquivos `.png`/`.webp` com os mesmos nomes-base
nas pastas `drawable/` (o Android aceita raster e vetor lado a lado — apenas
apague o `.xml` correspondente ao adicionar o `.png`).

## Permissões em tempo de execução

- **Notificações (Android 13+)**: solicitada automaticamente ao abrir o app.
- **Alarmes exatos (Android 12+)**: se `AlarmScheduler.podeAgendarAlarmesExatos()`
  retornar `false`, direcione o usuário para
  `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM` (tela do sistema) — ponto de
  extensão já isolado em `AlarmScheduler.kt`.

## Estrutura de pastas

```
app/src/main/java/com/mirocare/app/
├── alarm/              AlarmManager, BroadcastReceivers, notificações
├── data/
│   ├── local/           Room (entities, DAOs, database, converters)
│   └── repository/      Repository Pattern
├── ui/
│   ├── theme/            Material Design 3 (cores, tipografia, tema claro/escuro)
│   ├── navigation/       Compose Navigation (NavGraph, rotas)
│   ├── components/       Componentes reutilizáveis (cards, contagem regressiva, ilustrações)
│   └── screens/          Dashboard, Medicamentos, Estatísticas, Perfil, Histórico, Alarme
├── widget/               Widget Android (Jetpack Glance)
└── utils/                Constantes, cálculo de frequência, data/hora
```

## 🌐 Compilar online (sem instalar Android Studio)

Este projeto já inclui um workflow pronto em `.github/workflows/build.yml`
para compilar o APK na nuvem usando **GitHub Actions** (gratuito para
repositórios públicos e com cota gratuita generosa para privados):

1. Crie um repositório novo em [github.com](https://github.com) (pode ser privado).
2. Suba os arquivos deste projeto para o repositório (pela interface web do
   GitHub — "Add file > Upload files" — arraste a pasta descompactada, ou via
   `git push` se preferir linha de comando).
3. Vá na aba **Actions** do repositório. O workflow "Build MiroCare APK" roda
   automaticamente a cada push (ou clique em "Run workflow" para rodar na hora).
4. Quando terminar (ícone verde ✅), abra a execução e baixe o artefato
   **MiroCare-debug-apk** — dentro dele está o `app-debug.apk`, pronto para
   instalar no celular.

Alternativas caso prefira não usar GitHub:
- **Codemagic** ou **Bitrise**: importam um repositório Git e compilam APK/AAB
  na nuvem com poucos cliques (planos gratuitos limitados).
- **GitHub Codespaces** ou **Gitpod**: abrem um VS Code completo no navegador
  com terminal Linux, onde dá para rodar `./gradlew assembleDebug` normalmente.

Em todos os casos, lembre-se de substituir os placeholders de imagem/som
listados na seção anterior antes de gerar o APK final.



No Android Studio: `Build > Build Bundle(s) / APK(s) > Build APK(s)`, ou via
linha de comando (dentro da pasta do projeto, com o Android SDK instalado):

```bash
./gradlew assembleDebug
```

O APK gerado ficará em `app/build/outputs/apk/debug/app-debug.apk`.
