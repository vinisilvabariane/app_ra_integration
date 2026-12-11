# Toca Aí (app_ra_integration) — Padrão de arquitetura

Referência normativa do projeto. Segue o mesmo padrão do Iris Mobile (Clean Architecture, contrato
separado de implementação, um tipo por arquivo, pastas por papel, sufixo por papel). O teste
`ArchitectureRulesTest` (módulo `app`) verifica as regras abaixo; não afrouxe o teste para acomodar
código fora do padrão.

## 1. Um tipo por arquivo

- Cada arquivo `.kt` tem **exatamente uma declaração de topo** (class, data class, interface,
  sealed interface, enum class, object ou função `@Composable`) e o **nome do arquivo é o nome dela**.
- Proibido no topo do arquivo: outra classe, `val`/`const val`, função utilitária, `typealias`.
  Constantes vão para o `companion object` do dono ou para um `object XxxDefaults`/`XxxStyle`.
  Funções auxiliares viram membros de um `object` com nome de papel (`XxxReader`, `XxxPolicy`).
- Única exceção: os subtipos de uma `sealed interface`/`sealed class` ficam aninhados nela
  (a hierarquia é um tipo só). Qualquer outro tipo aninhado vai para arquivo próprio.
- Composable: uma função por arquivo. Telas são públicas; peças de tela ficam em `component/`
  como `internal`. As peças do `core:designsystem` são públicas porque as features as usam.
- A regra vale para todos os source sets, inclusive testes: em `app/src/screenshotTest` cada
  `@PreviewTest` fica no próprio arquivo e as constantes de preview em
  `object PreviewDevices`. O `ArchitectureRulesTest` verifica `src/main` de todos os módulos e
  `app/src/screenshotTest`.

## 2. Módulos e direção das dependências

```
app ──► feature:music ──► core:designsystem      feature nunca depende de outra feature
                    └────► core:domain ──► core:data
core:designsystem                           core nunca depende de feature; designsystem sem dependência interna
```

- `core:data`: `model/LearningProgress` (Kotlin puro), `contract/IProgressStore`, `store/PrefsProgressStore`
  (SharedPreferences) e `mapper/StarsMapper`.
- `core:domain`: `ILoadProgressUseCase`/`ICompleteLessonUseCase`, `StreakPolicy` e `ProgressErrors`; expõe
  `core:data` via `api`. O `AppContainer` (`app/di`) instancia store e casos de uso.

`app` é a raiz de composição: só ele conhece todos os módulos e monta a navegação.

O app é **offline**: sem login, backend, rede ou download (não há permissão `INTERNET`).
Quando uma feature precisar de I/O (disco, sensor, modelo de ML), o contrato vai para um `core:*`
novo seguindo as seções 4–6; não reintroduza `core:network`/`core:auth` sem decisão explícita.

## 3. Pastas por papel

Pastas permitidas dentro do pacote de cada módulo (crie só as que tiverem arquivo):

| Pasta | O que guarda | Sufixo/forma |
|---|---|---|
| `contract/` | **somente interfaces**: clientes, stores e casos de uso | prefixo `I`: `IAuthClient`, `ITokenStore`, `ILoginUseCase` |
| `usecase/` | implementação de um caso de uso (uma operação) | `*UseCase` implementando `I*UseCase` |
| `error/` | mensagens de negócio/erro do módulo como constantes | `*Errors` (`object`) |
| `client/` | implementação HTTP de um contrato | `Http` + nome: `HttpAuthClient : IAuthClient` |
| `store/` | implementação de persistência local | `Prefs` + nome: `PrefsTokenStore : ITokenStore` |
| `http/` | infraestrutura HTTP compartilhada | `RaHttp`, `AuthSession`, `ApiException`, `TokenExpiryReader` |
| `dto/` | formato de request/response do servidor | `*Request`, `*Response` |
| `mapper/` | conversão de formato (JSON, WAV, base64) ⇄ modelo | `*JsonMapper`, `WavMapper` |
| `model/` | modelo de domínio (só dados, sem org.json/Android) | substantivo: `ToyBody`, `ToyImpact` |
| `policy/` | regra pura, sem estado e sem I/O | `*Policy` |
| `helper/` | lógica com estado de uma feature | `*Tracker`, `*Player`, `ToyWorld`, `ToyPlayground` |
| `view/` | tela/diálogo de topo da feature | `*Screen`, `*Dialog` |
| `component/` | peça de tela usada pela própria feature (ou pelo design system) | substantivo + papel: `SandboxToolbar`, `PrimaryButton` |
| `state/` | estado de UI, ações da tela e dados estáticos da tela | `*UiState`, `*Actions`, `ToyShape` |
| `viewmodel/` | `ViewModel` da tela | `*ViewModel` |
| `controller/` | orquestrador de escopo de aplicação (vive fora de uma tela) | `*Controller` |
| `service/` | **somente** subclasses de `android.app.Service` | `*Service` |
| `di/`, `navigation/` | só no `app` | `AppContainer` (quando houver), `AppNavigation` |
| `screenshot/` | só em `app/src/screenshotTest`: um `@PreviewTest` por arquivo | `*Preview`, `PreviewDevices` |
| `theme/` | tema do `core:designsystem` (cores, tipografia, raios, movimento) | `RaTheme`, `RaColors` |

Em `core:*` e `feature:*` todo arquivo fica dentro de uma pasta de papel; nada solto na raiz do pacote.

Proibido: `utils/`, `common/`, `misc/`, `helpers/` genérico, `Manager` como saco de responsabilidades.

## 4. Fluxo único e casos de uso

```
View (Composable) ──► ViewModel / Controller ──► I*UseCase ──► I*Client / I*Store ──► Http* / Prefs*
```

- **Um caso de uso é uma operação.** Cada `*UseCase` tem exatamente um método público,
  `execute(...)` (`suspend` ou não), e recebe no construtor só o que essa operação usa.
  Interface `I*UseCase` em `core:domain/contract/`, implementação `*UseCase` em
  `core:domain/usecase/`, mensagens em `core:domain/error/` (crie o módulo `core:domain` quando
  surgir o primeiro caso de uso).
- **ViewModel/Controller são finos:** chamam o caso de uso, tratam sucesso/falha e publicam estado.
  Não importam `client/`, `store/` nem os contratos de cliente/store — só `I*UseCase` e modelos.
- Regra de negócio fica no caso de uso ou numa `policy/`; a View só desenha e repassa ações.

## 5. Contratos e injeção

- Toda interface vive em `contract/` com prefixo `I`; `contract/` não tem classe concreta.
- Crie contrato quando a dependência fala com o mundo externo (servidor, disco) ou é um caso de
  uso. Não crie interface para data class nem para regra pura (`policy/`).
- Dependa do contrato, nunca da implementação. Contratos pequenos e por área (segregação de
  interface): cada área da API tem seu cliente.
- Injeção manual pelo construtor. Só o `AppContainer` (no `app`) instancia implementações.

## 6. Resultados e erros

- **Erro esperado é retornado, não lançado:** o caso de uso devolve `Result<T>`
  (`runCatching`/`Result.failure`), e quem chama trata `onSuccess`/`onFailure`.
- Exceção de infraestrutura (I/O) é capturada no caso de uso e vira `Result.failure`.
- **Mensagem de negócio é constante** em `error/*Errors` do módulo, nunca literal solta no ViewModel.

## 7. Modelos e nomes

- `model/` é Kotlin puro: nada de `org.json`, `Context` ou tipos de rede. Um `core:model`, se criado,
  é Kotlin puro (sem `import android`).
- Parsing (JSON etc.) só em `mapper/`.
- Sufixos proibidos: `Manager`, `Util`, `Utils`, `Helper` (como nome de classe), `Impl`, `Service`
  fora de `service/`.
- Código em inglês, textos de tela em português, sem comentários.

## 8. Interface

- Splash do sistema (ícone da marca) seguida da `IntroScreen` animada; depois a `MusicScreen` com cinco
  abas (`MusicTab`): **Trilha** (padrão), **Estudo**, **Treino**, **Afinador** e **Metrônomo**.
- **Trilha** é o foco do app, no estilo de aprendizado por lições: `LearnPane` mostra sequência de dias,
  XP e estrelas (`LearnHeader`), unidades coloridas (`LearnUnit` → `UnitBanner` com `UnitArt`, cor em
  `RaColors.Trail`) e lições em zigue-zague ligadas por caminho pontilhado (`Lesson` → `LessonNode`,
  geometria em `MusicLayout.NodeRow/NodeCenter`), com troféu no fim da unidade (`TrophyNode`). Uma lição
  libera a seguinte (`LessonPolicy.unlocked`). A `LessonScreen` tem `LessonPolicy.size(lesson)` perguntas
  geradas por `QuizPolicy` (`QUESTIONS` de teoria, `PRACTICE_QUESTIONS` nas lições `practice`), `HEARTS`
  vidas, feedback verde/vermelho e 1–3 estrelas. O estado da lição é `LessonRun`, movido só por
  `LessonPolicy.pick/check/heard/skip/advance`; o `LearnViewModel` salva pelo `ICompleteLessonUseCase`.
- **Lições de prática** (`Lesson.practice`): o app pede para tocar (`QuizVisual.Play`, um acorde) ou
  tocar/cantar uma nota (`QuizVisual.PlayNote`) e confere pelo microfone (`ListenCard` + `ListenMeter`).
  Não tiram vida: acertar vale `PLAY_BONUS` de XP; "Não posso tocar agora" pula sem penalidade.
- **Estudo** abre em cards (`LibraryPane`/`TopicCard`, `LibraryTopic`): Acordes (`ChordsPane`),
  Escalas e Modos gregos (`ScalesPane` filtrado por família) e CAGED (`CagedPane`, formas de
  `CagedPolicy`). Voltar (gesto ou chip) fecha o assunto.
- Responsivo: abaixo de `MusicLayout.RailWidth` a navegação é a barra inferior (`MusicNavBar`); acima,
  trilho lateral (`MusicNavRail`). Acordes e Escalas viram duas colunas a partir de
  `MusicLayout.TwoColumns`. O app gira (sem trava de orientação).
- Visual de palco escuro e roxo: fundo `RaColors.Stage`/`StageDeep` com brilho `AccentGlow`, cartões
  `StagePanel`, destaque em gradiente `Accent` → `AccentDeep`, verde `Tune` para afinado, amarelo
  `Near` para a tônica. Fonte única Nunito Sans. Controles respondem ao toque com mola (`spring`).
- Sem biblioteca de ícones: marca, glyphs das abas, mostrador, diagrama de acorde, tablatura, braço e
  pêndulo são desenhados em `Canvas` (`BrandMark`, `TabGlyph`, `LearnGlyph`, `UnitArt`, `TunerDial`,
  `ChordDiagram`, `TabStaff`, `Fretboard`, `FretSpot`, `BeatPulse`, `ListenMeter`).
- Cores, fontes, raios e curvas vêm só de `core:designsystem/theme/`; nenhuma cor literal em feature.

## 9. Áudio

- O app se chama **Toca Aí** ("seu professor de música de bolso: você toca, ele escuta"); a marca é a
  colcheia roxa com régua e pêndulo de metrônomo (`BrandMark`, ícones em `app/src/main/res/mipmap-*`).
  Permissões: `RECORD_AUDIO` e `VIBRATE`. Nada é gravado em disco nem enviado.
- `MicFeed` lê o microfone (`AudioRecord`, 44,1 kHz mono PCM16) numa thread própria, em janelas de
  `PitchPolicy.WINDOW` amostras com passo `HOP`, e entrega o tom na thread principal (`start`) ou o
  cromagrama de 12 notas (`startChroma`, janela `ChromaPolicy.WINDOW`).
- Reconhecimento de acorde: `SpectrumPolicy` (FFT radix-2 com janela de Hann) → `ChromaPolicy.chroma`
  (picos do espectro entre `MIN_HZ` e `MAX_HZ`, interpolados e somados por classe de nota) → semelhança
  de cosseno com um modelo do acorde que inclui os 6 primeiros harmônicos. Acerta quando o acorde pedido
  passa de `MIN_SIMILARITY` e fica a até `MARGIN` do melhor candidato. `ListenSession` suaviza
  (`ListenPolicy.SMOOTHING`) e exige `HOLD_FRAMES` leituras seguidas; ignora o microfone enquanto a
  referência toca (`MUTE_*_MS`).
- Afinador por vibração (acessibilidade, para quem não escuta bem): `HapticPolicy.pulse` vira o desvio em
  um padrão (`HapticPulse`): vibração longa = grave, tremidinho = agudo, dois toques = afinado; quanto mais
  perto, mais rápido. `HapticPlayer` toca o padrão; `HapticToggle` liga e mostra GRAVE/AGUDO/AFINADO grande.
- A detecção de altura é o algoritmo **YIN** (`PitchPolicy.detect`), entre `MIN_HZ` e `MAX_HZ`, com
  silêncio abaixo de `SILENCE_RMS`. `PitchTracker` suaviza com mediana das últimas leituras e segura a
  nota por um instante depois do som parar.
- `NotePolicy` converte Hz ⇄ MIDI ⇄ nome (C/Dó) e calcula cents; afinado = `IN_TUNE_CENTS`. Cada
  `Instrument` lista as cordas soltas em MIDI; o cromático usa a nota mais próxima.
- Treino de ouvido (`TrainerSession` + `TrainerPolicy`): sorteia uma nota da faixa (`TrainerRange`), a
  pessoa canta ou toca, e acerta segurando a nota dentro de `TOLERANCE_CENTS` por `HOLD_MS`. Ao tocar
  a referência, o microfone é ignorado enquanto o som toca (`mute`).
- Sons são sintetizados (`TonePolicy.pluck`, `MetronomePolicy.click`) e tocados por `AudioTrack`
  (`TonePlayer`, `MetronomePlayer`); não adicione arquivos de áudio nem downloads. O metrônomo gera o
  áudio amostra a amostra para não atrasar, e a tela acompanha pelo `playbackHeadPosition`.
- Teoria musical em `TheoryPolicy` (nomes, campo harmônico, progressões por `MusicStyle`, fórmulas de
  `ScaleKind`, incluindo os sete modos gregos). As posições de acorde são **geradas**, não tabeladas:
  `ChordShapePolicy.shapes` varre janelas de `SPAN` casas em cada instrumento e pontua as digitações
  (baixo na tônica em 5+ cordas, no máximo 4 dedos, pestana, cordas soltas). Vale para todo `Instrument`.
- Toda regra de áudio e teoria vive em `policy/`, sem Android, com teste na JVM (`MusicPoliciesTest`, `TheoryPoliciesTest`,
  `LearnPoliciesTest`, `ListenPoliciesTest`, que sintetiza acordes e confere o reconhecimento). Mudou
  um limiar, rode `testDebugUnitTest`.
