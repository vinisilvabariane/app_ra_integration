# Gravita (app_ra_integration) — Padrão de arquitetura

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
app ──► feature:ar ──► core:designsystem      feature nunca depende de outra feature
core:designsystem                           core nunca depende de feature; sem dependência interna
```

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

- Playground interativo sobre a imagem da câmera, sem vínculo com escola/estudo. Sobre a câmera, os painéis são
  escuros translúcidos (`RaColors.Overlay`) com texto branco; fora dela, superfícies claras planas.
  Um único azul de destaque (`Primary`), fonte única Nunito Sans. Controles respondem ao toque com
  mola (`spring`), sem exagero.
- Compose Material 3 + Foundation, sem biblioteca de ícones: glyphs e a marca são desenhados em
  `Canvas` (`ArGlyph`, `BrandMark`).
- Cores, fontes, raios e curvas de movimento vêm só de `core:designsystem/theme/`
  (`RaColors`, `RaFonts`, `RaTypography`, `RaRadius`,
  `RaMotion`); nenhuma cor literal em feature.
- O app é só claro (não há tema escuro): a `MainActivity` roda com `enableEdgeToEdge()` forçando
  `SystemBarStyle.light` nas duas barras, independentemente do modo escuro do sistema
  (`RaColors.Overlay` é o scrim da barra de navegação em API 24–25).
- As telas aplicam `statusBarsPadding()` e `navigationBarsPadding()`.

## 9. Playground de RA

- O app se chama **Gravita** (`app_name`); a marca é o anel branco com a bola amarela (`BrandMark`, ícones
  em `app/src/main/res/mipmap-*`). São três telas: o lobby (`LobbyScreen`: marca, como jogar, escolha da
  câmera, botões dos dois modos), o modo Palco (`SandboxScreen`) e o modo Espaço (`SpaceScreen`). O
  `AppNavigation` alterna entre elas por `PlayMode`; voltar num modo retorna ao lobby.
- No modo Palco não há ARCore, âncora, detecção de plano, marcador impresso nem QR code: os objetos
  vivem num palco preso à tela, por cima da imagem da câmera, e a interação é a mão rastreada
  (MediaPipe) + toque na tela. A mão não é desenhada na tela; o retorno é a reação dos objetos, o som
  e a vibração.
- O modo Espaço usa o ARCore **só para saber onde o celular está** (motion tracking, câmera traseira):
  detecção de plano, profundidade, âncoras e Instant Placement ficam desligados, e o app não tenta
  entender o que é mesa, chão ou parede. Os objetos ficam estacionados num mapa virtual (`SpaceMap`):
  uma grade 3D de células de `SpaceGridPolicy.CELL_METERS` em coordenadas de mundo do ARCore, uma
  célula por objeto. Cada objeto está livre na mão ou estacionado numa célula; ao soltar, fica
  onde foi solto e ocupa a célula daquele ponto (se ela já tiver dono, vai para a célula livre mais próxima). Não há física nem gravidade nesse modo.
- No modo Espaço a mão vem da imagem de CPU do ARCore (`SpaceHandTracker`: YUV → bitmap em pé →
  MediaPipe). `SpaceLens` guarda a pose e a projeção da câmera do quadro; `SpaceViewPolicy` converte
  pixel em ponto do mundo e de volta. A distância da mão é **estimada pelo tamanho dela na imagem**
  (`SpaceViewPolicy.handDistance`, limitada a 0,2–1,2 m); não há medida de profundidade. O objeto pego
  mantém a distância que tinha e só se aproxima ou afasta pela variação relativa da mão
  (`SpaceViewPolicy.carryDistance`). Nesse modo a mão ganha um cursor (`SpaceHandCursor`): anel aberto =
  mão vista, ponto azul = pinça.
- `SpaceMap`, `SpacePlayground`, `SpaceLens`, `SpaceGripTracker` e as policies `Space*`/`ImageTurnPolicy`
  não importam Android nem ARCore e têm teste na JVM. O ARCore é opcional no manifesto
  (`com.google.ar.core = optional`): sem ele o modo Palco continua funcionando.
- O palco é um plano 2D em metros (`StagePolicy`): chão em `y = 0`, paredes nas bordas da tela, câmera
  virtual fixa. `ToyWorld` trava todos os corpos em `z = 0`; só a rotação é 3D.
- Câmera pelo CameraX (`HandCameraFeed`): preview em `PreviewView` (modo `COMPATIBLE`) e análise em
  640×480, as duas em 4:3 para que `CameraFitPolicy` converta ponto da imagem em ponto da tela. A câmera
  frontal é espelhada. O `SceneView` fica por cima, transparente (`TextureSurface`, `isOpaque = false`).
- A mão vira esferas cinemáticas em `ToyWorld` (pontas, juntas e palma, `HandGesturePolicy.colliders`),
  com velocidade limitada (`PUSHER_MAX_SPEED`) para um salto do rastreio não explodir a cena. Pinça
  (polegar + indicador) pega o objeto mais próximo; abrir a mão solta com a velocidade do movimento.
- `feature/ar/src/main/assets/hand/hand_landmarker.task` é o modelo oficial do MediaPipe Hand Landmarker
  (float16, versão 1, SHA-256 `fbc2a300…cde1`). Vai sem compressão no APK (`androidResources.noCompress`
  em `app`); trocar o arquivo exige testar os limiares de `HandGesturePolicy` de novo. A inferência roda
  no executor do `HandCameraFeed`, fora da thread principal.
- `ToyWorld` (JBullet) e as `policy/` não importam Android, CameraX nem MediaPipe: toda regra de física,
  palco, mão, animação e som tem teste de unidade na JVM. Mudou um limiar em `ToyPhysicsPolicy`,
  `HandGesturePolicy`, `ToyJuicePolicy` ou `ToySoundPolicy`, rode os testes.
- O mundo físico roda em escala 10× (`ToyPhysicsPolicy.WORLD_SCALE`); só `ToyWorld` conhece essa escala.
- Sons são sintetizados em `ToySynthPolicy`; não adicione arquivos de áudio nem downloads.
- A física e a pose dos nós rodam no `onFrame` do `SceneView`; os nós são posicionados de forma
  imperativa (`Node.position/quaternion/scale`), não por estado do Compose.
- As cores dos objetos são `RaColors.Toys`; os números das cenas 3D não levam cor literal.
