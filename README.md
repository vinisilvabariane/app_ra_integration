# app_ra_integration

App Android nativo (Kotlin + Jetpack Compose) de realidade aumentada. Roda 100% offline: não há
login, backend nem página web. Abre direto numa lista de modelos 3D e coloca-os no mundo real com
ARCore + SceneView (Filament).

## Requisitos

- Android Studio (AGP 9.4, Kotlin 2.4, JDK 17 embutido)
- Celular Android 7.0+ (`minSdk 24`) com Google Play Services for AR para a câmera de AR; sem ARCore o app
  ainda mostra os modelos em 3D sem câmera

## Build

No terminal, aponte o `JAVA_HOME` para o JBR do Android Studio e use o wrapper:

```
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug                      # app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat testDebugUnitTest                  # ArchitectureRulesTest (app) + testes do feature:ar
.\gradlew.bat :app:validateDebugScreenshotTest   # compara as telas com as referências em app/src/screenshotTestDebug/reference
.\gradlew.bat :app:updateDebugScreenshotTest     # regenera as referências depois de mudar a UI de propósito
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### APK instalável (release)

O release é assinado com a chave do app, que **não fica no repositório**. O Gradle lê
`~/.claramente-signing/keystore.properties` (ou o caminho em `CLARAMENTE_SIGNING_PROPERTIES`), com
`storeFile`, `storePassword`, `keyAlias` e `keyPassword`. Sem esse arquivo o release sai sem
assinatura e o Android recusa instalar.

```
.\gradlew.bat assembleRelease     # app/build/outputs/apk/release/app-release.apk
```

Suba `versionCode` (e `versionName`) em `app/build.gradle.kts` a cada versão distribuída.

Os screenshot tests (plugin `com.android.compose.screenshot`) vivem em
`app/src/screenshotTest/kotlin/.../screenshot/`: um `@PreviewTest` por arquivo (`ArHomePreview`) e o
tamanho de tela em `PreviewDevices`. A flag `android.experimental.enableScreenshotTest=true` precisa estar
em `gradle.properties` e em `experimentalProperties` de `app/build.gradle.kts`.

## Estrutura

Multi-módulo, um tipo por arquivo e pastas por papel. As regras completas (normativas) estão em
[AGENTS.md](AGENTS.md) e são verificadas pelo `ArchitectureRulesTest` a cada `testDebugUnitTest`.

```
app/                 MainActivity, navigation/ (AppNavigation, Routes)
core/
└─ designsystem/     theme/ (ClaramenteTheme, ClaramenteColors, ClaramenteTypography, ...),
                     component/ (PrimaryButton, SecondaryButton, BrandCard, ScreenTitle, ArGlyph, ...)
feature/
└─ ar/               view/ (ArHomeScreen, ArLaunchDialog, ArExperienceScreen), component/, helper/,
                     policy/, state/ (ArModels, ArMode), viewmodel/ArExperienceViewModel
```

## Realidade aumentada

`ArHomeScreen` (`Routes.HOME`) lista os modelos de exemplo (Sistema Solar, Molécula de água, Sólidos
geométricos) e o atalho "Ler QR codes". Tocar num modelo abre a `ArLaunchDialog`, que escolhe o modo;
"Abrir câmera" leva à `ArExperienceScreen` em tela cheia (`Routes.AR_EXPERIENCE`).

| Modo | Como funciona |
|---|---|
| Mão (padrão) | O modelo aparece flutuando 0,5 m à frente da câmera. O MediaPipe Hand Landmarker (`HandLandmarkTracker`, modelo `feature/ar/src/main/assets/hand/hand_landmarker.task`, float16, offline) lê até 2 mãos em cada quadro da sessão ARCore (~20 fps, imagem YUV reduzida pela metade em `YuvBitmapMapper`). `HandGesturePolicy` classifica: **pinça** (polegar + indicador) agarra e move o modelo no plano da câmera, mantendo a profundidade (`HandMotionPolicy`); **punho fechado** gira; **pinça com as duas mãos** aproxima/afasta. O esqueleto da mão é desenhado por cima (`HandSkeletonOverlay`). |
| Marcador | Augmented Images com `feature/ar/src/main/assets/ar/marker.jpg` (12 cm, `release/marcador.pdf`). O modelo aparece sobre a folha impressa. |
| Cubo | 6 faces (`cube-face-1..6.jpg`, 5 cm, `release/cubo.pdf`). Uma face ativa por vez (`CubeFacePolicy`); o modelo fica no centro do cubo. |
| QR code | O ML Kit lê o QR dentro da sessão ARCore (`QrFrameScanner`). `claramente:<id>` ou o id cru (`ModelQrPolicy`) escolhe o modelo, ancorado sobre o QR (`QrPlacementPolicy`). Até 4 modelos lado a lado (`QrLayoutPolicy`). Folha pronta: `release/qrcodes.pdf` (`release/make_qr_pdf.py`). |
| Ver em 3D | Sem câmera nem ARCore (`ModelViewerView`). Oferecido também quando o aparelho não tem ARCore, nega a câmera ou a sessão falha. |

Gestos de toque (`OrbitGestureSurface` + `OrbitTracker`, regras em `OrbitPolicy`): arrastar gira o modelo, pinça
aproxima/afasta (0,5× a 3×), soltar com velocidade gira com inércia, toque duplo recentraliza. "Girar sozinho"
liga o giro automático.

Estabilidade: nós só aparecem em `TRACKING`, poses suavizadas (`ArSceneDefaults.POSE_SMOOTHING_SPEED`), QR só é
ancorado após 12 quadros estáveis (`PlacementReadinessPolicy`) e perdas de rastreamento viram dica
(`TrackingHintPolicy`). O manifest declara a AR como opcional; o release leva só `arm64-v8a`.
