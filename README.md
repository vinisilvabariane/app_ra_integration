# Toca Aí

**Seu professor de música de bolso: você toca, ele escuta.** Uma trilha de lições curtas (XP, estrelas,
sequência de dias) em que o app pede "toque um Lá menor" e confere pelo microfone se você tocou certo,
no instrumento de verdade. Também tem estudo de acordes, escalas, modos gregos e CAGED, afinador (com
modo por vibração para quem não escuta bem), treino de ouvido e metrônomo. Android, 100% offline, roda
em celular simples. A proposta de impacto está em [PITCH.md](PITCH.md).

## Como usar

| Aba | O que faz |
|---|---|
| **Trilha** | 9 unidades e 29 lições: primeiros passos, **mão no instrumento** (tocar cordas soltas e os primeiros acordes), ouvido (intervalos, maior × menor, cantar de volta), ritmo, acordes, escalas, modos gregos, CAGED e harmonia (até tocar a progressão I–V–vi–IV). Lições de teoria têm 6 perguntas e 3 vidas; nas lições de prática o app escuta você tocar, sem tirar vida, e dá XP extra. A próxima lição abre quando você termina a anterior; o progresso fica salvo no aparelho. |
| **Afinador** | Escolha o instrumento (violão, ukulele, cavaquinho, baixo, violino ou cromático) e toque uma corda. A agulha mostra a distância em cents; fica verde quando está afinado. **Afinar pela vibração**: o celular vibra longo se está grave, tremido se está agudo e dá dois toques quando afina. |
| **Estudo → Acordes** | Escolha instrumento, tônica e tipo (16 tipos: maior, menor, 7, 7M, m7, 6, sus, 9, diminutos, aumentado, power chord…). Veja o diagrama com os graus em cada dedo, até 4 posições pelo braço, a tablatura e ouça o acorde ou o arpejo. Em "Progressões por estilo" (pop, rock, blues, sertanejo, samba, bossa, forró, jazz, reggae) a sequência aparece no tom escolhido, em tablatura, e pode ser tocada. |
| **Estudo → Escalas / Modos gregos** | Os sete modos gregos (com grau de origem e nota característica), menores harmônica e melódica, pentatônicas e blues em qualquer tônica: notas com graus, fórmula de tons e semitons, o desenho no braço do instrumento e o campo harmônico. |
| **Estudo → CAGED** | As cinco formas (C, A, G, E, D) de qualquer acorde maior pelo braço do violão, em diagrama, e as notas do acorde no braço inteiro. |
| **Treino** | O app sorteia uma nota. Ouça a referência, cante ou toque e segure a nota na faixa verde por 1 segundo. A trilha mostra a sua afinação ao vivo; o placar conta acertos, sequência e recorde. |
| **Metrônomo** | 30 a 240 BPM, 2/3/4/6 tempos com o primeiro acentuado, ajuste fino e "Bater o tempo" para descobrir o andamento de uma música. |

## Requisitos

- Android Studio (AGP 9.4, Kotlin 2.4, JDK 17 embutido)
- Celular Android 7.0+ (`minSdk 24`) com microfone. Sem internet: permissões só de `RECORD_AUDIO` e `VIBRATE`.

## Build

```
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat testDebugUnitTest    # ArchitectureRulesTest (app) + MusicPolicies/TheoryPolicies/LearnPolicies/ListenPolicies + ProgressRulesTest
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

Multi-módulo, um tipo por arquivo e pastas por papel. As regras completas estão em
[AGENTS.md](AGENTS.md) e são verificadas pelo `ArchitectureRulesTest`.

```
app/                 MainActivity, di/AppContainer, navigation/AppNavigation
core/
├─ designsystem/     theme/ (RaTheme, RaColors, ...), component/ (BrandMark, ...)
├─ data/             model/LearningProgress, contract/IProgressStore, store/PrefsProgressStore
└─ domain/           Load/CompleteLesson use cases, policy/StreakPolicy
feature/
└─ music/            view/(MusicScreen, LessonScreen), viewmodel/(Music, Learn), state/, component/ (TunerDial,
                     PitchTrail, BeatPulse, ListenMeter, ...), helper/ (MicFeed, PitchTracker, ListenSession,
                     TrainerSession, TonePlayer, MetronomePlayer, HapticPlayer), policy/ (Pitch, Spectrum,
                     Chroma, Listen, Haptic, Note, Tone, Metronome, Trainer, Dial, Theory, ChordShape, Quiz,
                     Lesson, Caged), model/, error/
```

## Como funciona

1. `MicFeed` lê o microfone em janelas de 4096 amostras (44,1 kHz), avançando 1024 por vez (~43 leituras/s).
2. `PitchPolicy.detect` aplica o YIN: função de diferença, normalização cumulativa, primeiro vale abaixo
   do limiar e interpolação parabólica para precisão abaixo de 1 cent.
3. `PitchTracker` tira a mediana das últimas leituras para a agulha não tremer.
4. `NotePolicy` converte a frequência em nota e cents em relação à corda mais próxima do instrumento.
5. Notas de referência e cliques do metrônomo são sintetizados na hora (`TonePolicy`, `MetronomePolicy`).
6. Para reconhecer acordes, `MicFeed.startChroma` usa janelas de 8192 amostras: `SpectrumPolicy` faz a FFT,
   `ChromaPolicy` junta os picos do espectro nas 12 notas (cromagrama) e compara, por cosseno, com o modelo
   de cada acorde já contando os harmônicos da corda. `ListenSession` suaviza e só aceita depois de ~0,3 s
   seguidos no acorde certo.
