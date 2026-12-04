# app_ra_integration

Playground de realidade aumentada para Android (Kotlin + Jetpack Compose). O app detecta o chão ou
uma mesa, você monta o playground ali e brinca com objetos virtuais que têm física de verdade:
caem, quicam, empilham e derrubam uns aos outros, com animação e som em cada interação. Roda 100%
offline: não há login, backend nem download.

## Como usar

1. Abra o app e mova o celular devagar apontando para o chão ou uma mesa, até a superfície aparecer.
2. Toque na superfície: o playground é montado ali e o primeiro objeto cai.
3. A partir daí:

| Gesto | O que faz |
|---|---|
| Toque no chão | Cria um objeto da forma e da cor escolhidas (cubo, bola, cilindro, cone) |
| Toque num objeto | Seleciona (ele pulsa); toque de novo para soltar a seleção |
| Arrastar um objeto | Pega e carrega; passando por cima de outro, ele sobe para empilhar |
| Dois dedos | Gira e muda o tamanho do objeto selecionado (0,5× a 2,5×) |
| Lançar bola | Arremessa uma bola da câmera para a frente, para derrubar as pilhas |
| Apagar / Limpar | Remove o selecionado / remove tudo |

O limite é de 40 objetos; objetos que rolam para longe (6 m) somem sozinhos.

## Requisitos

- Android Studio (AGP 9.4, Kotlin 2.4, JDK 17 embutido)
- Celular Android 7.0+ (`minSdk 24`) com Google Play Services for AR (ARCore). Sem ARCore o app
  mostra só o aviso de aparelho incompatível.

## Build

No terminal, aponte o `JAVA_HOME` para o JBR do Android Studio e use o wrapper:

```
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat testDebugUnitTest    # ArchitectureRulesTest (app) + testes do feature:ar
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### APK instalável (release)

O release é assinado com a chave do app, que **não fica no repositório**. O Gradle lê
`~/.ra-integration-signing/keystore.properties` (ou o caminho em `RA_INTEGRATION_SIGNING_PROPERTIES`),
com `storeFile`, `storePassword`, `keyAlias` e `keyPassword`. Sem esse arquivo o release sai sem
assinatura e o Android recusa instalar.

```
.\gradlew.bat assembleRelease     # app/build/outputs/apk/release/app-release.apk
```

## Estrutura

Multi-módulo, um tipo por arquivo e pastas por papel. As regras completas (normativas) estão em
[AGENTS.md](AGENTS.md) e são verificadas pelo `ArchitectureRulesTest` a cada `testDebugUnitTest`.

```
app/                 MainActivity, navigation/AppNavigation
core/
└─ designsystem/     theme/ (RaTheme, RaColors, RaTypography, ...), component/ (PrimaryButton, ...)
feature/
└─ ar/               view/SandboxScreen, viewmodel/SandboxViewModel, state/, component/,
                     helper/ (ToyWorld, ToyPlayground, ToySoundPlayer, ArenaRayTracker),
                     policy/ (física, raio, animação, som), mapper/WavMapper, model/
```

## Como funciona

- **Arena:** o primeiro toque faz um hit test do ARCore num plano horizontal e cria uma âncora
  (`ArenaRayTracker`). Tudo vive no sistema de coordenadas dessa âncora, com o chão em `y = 0`.
- **Física:** `ToyWorld` embrulha o JBullet (Java puro), com passo fixo de 1/120 s. O mundo físico é
  simulado em escala 10× (`ToyPhysicsPolicy.WORLD_SCALE`) porque o Bullet é instável com corpos de
  poucos centímetros.
- **Toque → mundo:** `ScreenRayPolicy` transforma o ponto da tela num raio usando a pose e a projeção da
  câmera; o raio escolhe um objeto (`ToyWorld.pick`) ou um ponto do chão.
- **Carregar:** o objeto pego é puxado por velocidade até o alvo (não é teleportado), então empurra os
  outros de forma natural e sobe antes de andar de lado, para não esbarrar no que vai empilhar.
- **Animação:** `ToyJuicePolicy` dá o "pop" ao nascer (passa do tamanho e volta), o amassado ao bater
  (proporcional à força do impacto) e o pulso do objeto selecionado. `SandboxSessionView` aplica posição,
  rotação e escala em cada nó a cada quadro.
- **Som:** `ToySynthPolicy` sintetiza os 8 sons em PCM (sem arquivos de áudio); `ToySoundPlayer` grava
  WAVs no cache e toca com `SoundPool`. Criar objetos em sequência sobe a nota numa escala pentatônica
  (`ToySoundPolicy`); batidas têm volume pela força do impacto e tom pela forma e pelo tamanho.
- **Vibração:** toque leve ao criar/pegar e mais forte em impactos fortes.
