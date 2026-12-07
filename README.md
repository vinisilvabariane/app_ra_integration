# Gravita

Playground interativo para Android (Kotlin + Jetpack Compose). A câmera fica ao fundo e objetos
virtuais com física de verdade ficam por cima, num palco preso à tela: você empurra, pega e arremessa
com a mão na frente da câmera, ou com o dedo na tela. Eles caem, quicam, empilham e derrubam uns aos
outros, com animação e som em cada interação. Há também o **modo Espaço**, em que os objetos ficam
estacionados no lugar do ambiente onde você os soltou. Roda 100% offline: não há login, backend nem
download.

## Como usar

1. No lobby, escolha a câmera e toque em **Jogar no palco**. Permita a câmera; três objetos caem no palco.
2. Câmera frontal (padrão): apoie o celular em pé e fique na frente dele, com as mãos livres.
   Câmera traseira: segure o celular e ponha a outra mão na frente. Os botões no topo trocam a
   câmera, o som e voltam ao menu.

| Gesto | O que faz |
|---|---|
| Mão aberta | Empurra e derruba os objetos (dedos e palma colidem com eles) |
| Pinça (polegar + indicador) perto de um objeto | Pega; mova a mão para carregar |
| Abrir a mão | Solta; se a mão estava em movimento, arremessa |
| Toque num espaço vazio | Cria um objeto da forma e da cor escolhidas (cubo, bola, cilindro, cone) |
| Toque num objeto | Seleciona (ele pulsa); toque de novo para soltar a seleção |
| Arrastar um objeto com o dedo | Pega e carrega |
| Dois dedos | Gira e muda o tamanho do objeto selecionado (0,5× a 2×) |
| Lançar bola | Arremessa uma bola de um canto do palco, para derrubar as pilhas |
| Apagar / Limpar | Remove o selecionado / remove tudo |

O limite é de 16 objetos.

### Modo Espaço

No lobby, toque em **Modo Espaço**. Ele usa a câmera traseira e o ARCore para saber onde o celular
está no ambiente; mova o celular devagar no começo até a dica sumir.

| Gesto | O que faz |
|---|---|
| Toque num espaço vazio / Criar aqui | Cria um objeto a meio metro da câmera |
| Pinça (polegar + indicador) sobre um objeto | Pega; ele acompanha a mão, perto ou longe |
| Abrir a mão | Estaciona o objeto naquele ponto do ambiente |
| Arrastar um objeto com o dedo | Move mantendo a distância |
| Toque num objeto | Seleciona, para apagar |

O objeto fica onde foi deixado: ande pela sala, volte, e ele continua lá. O radar no topo mostra os
objetos ao redor (a seta é você). O app não reconhece móveis nem superfícies: ele guarda a posição
num mapa virtual, então um objeto deixado embaixo da mesa fica lá porque aquele ponto do mapa é
dele, e ele aparece por cima da imagem mesmo quando há algo real na frente. O limite é de 24 objetos
e o mapa vale enquanto o modo estiver aberto.

## Requisitos

- Android Studio (AGP 9.4, Kotlin 2.4, JDK 17 embutido)
- Celular Android 7.0+ (`minSdk 24`) com câmera. O modo Palco não precisa de ARCore; o modo Espaço
  precisa de um aparelho compatível com o Google Play Services para RA.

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
└─ ar/               view/ (LobbyScreen, SandboxScreen, SpaceScreen), viewmodel/SandboxViewModel, state/,
                     component/, helper/ (ToyWorld, ToyPlayground, ToySoundPlayer, HandCameraFeed,
                     HandLandmarkTracker, SpaceMap, SpacePlayground, SpaceLens, SpaceHandTracker),
                     policy/ (física, palco, espaço, mão, animação, som), mapper/, model/, error/
```

## Como funciona

- **Palco:** não há âncora nem detecção de plano. `StagePolicy` define um plano 2D em metros preso à
  tela (chão em `y = 0`, paredes nas bordas) e converte pixel da tela em ponto do palco. O `SceneView`
  (Filament) desenha os objetos 3D por cima do preview da câmera, com fundo transparente.
- **Câmera e mão:** `HandCameraFeed` usa o CameraX para o preview e para entregar quadros 640×480 ao
  MediaPipe Hand Landmarker (`HandLandmarkTracker`), fora da thread principal. `CameraFitPolicy` leva os
  21 pontos da mão para a tela (espelhando na câmera frontal) e `HandGesturePolicy` suaviza o tremor e
  detecta a pinça.
- **Mão na física:** pontas dos dedos, juntas e palma viram esferas cinemáticas no `ToyWorld`, com
  velocidade limitada. Elas empurram os objetos como um corpo sólido. Na pinça, o objeto mais próximo é
  puxado por velocidade até a mão (não é teleportado), então empurra os outros de forma natural.
- **Física:** `ToyWorld` embrulha o JBullet (Java puro), com passo fixo de 1/120 s e todos os corpos
  travados no plano do palco. O mundo físico é simulado em escala 10× (`ToyPhysicsPolicy.WORLD_SCALE`)
  porque o Bullet é instável com corpos de poucos centímetros.
- **Animação:** `ToyJuicePolicy` dá o "pop" ao nascer (passa do tamanho e volta), o amassado ao bater
  (proporcional à força do impacto) e o pulso do objeto selecionado. `SandboxSessionView` aplica posição,
  rotação e escala em cada nó a cada quadro.
- **Som:** `ToySynthPolicy` sintetiza os 8 sons em PCM (sem arquivos de áudio); `ToySoundPlayer` grava
  WAVs no cache e toca com `SoundPool`. Criar objetos em sequência sobe a nota numa escala pentatônica
  (`ToySoundPolicy`); batidas têm volume pela força do impacto e tom pela forma e pelo tamanho.
- **Vibração:** toque leve ao criar/pegar e mais forte em impactos fortes.
- **Modo Espaço:** o `ARSceneView` roda o ARCore só com rastreio de movimento (sem planos, sem
  profundidade, sem âncoras). `SpaceMap` é uma grade 3D de células de 12 cm em coordenadas de mundo;
  cada objeto está na mão ou estacionado numa célula, e ao soltar vai para a célula livre mais
  próxima. `SpaceHandTracker` manda a imagem de CPU do ARCore ao MediaPipe; `SpaceViewPolicy` lança o
  raio da câmera pelo ponto da pinça e estima a distância pelo tamanho da mão na imagem.
