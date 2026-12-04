<!-- Context: project-intelligence/technical | Priority: critical | Version: 1.5 | Updated: 2026-12-04 -->

# Technical Domain

> Tech stack, architecture, and development patterns for DemoKMP.

## Quick Reference

- **Purpose**: Understand how DemoKMP works technically
- **Update When**: Stack changes, new patterns, architecture decisions
- **Audience**: Developers, AI agents

---

## Primary Stack

| Layer         | Technology                           | Version        | Rationale                            |
|---------------|--------------------------------------|----------------|--------------------------------------|
| Language      | Kotlin (Multiplatform)               | 2.4.21         | Shared code across targets           |
| UI            | Compose Multiplatform                | 1.13.0         | One declarative UI for all targets   |
| Material      | Compose Material 3                   | 1.13.0         | Material 3 across targets            |
| ViewModel     | JetBrains AndroidX Lifecycle         | 2.11.0         | MPP ViewModel + Navigation3          |
| Targets       | Android (SDK 26–37.2) + Desktop JVM 21 | —            | PC (Win/Linux) + Android             |
| DI            | Koin                                 | 4.2.2          | Multiplatform-friendly DI            |
| Network       | Ktor + Ktorfit                       | 3.6.2 / 2.7.5  | HTTP/WebSocket client; type-safe API |
| HTTP engine   | OkHttp                               | 5.5.1          | Ktor engine for Desktop + Android    |
| Serialization | kotlinx.serialization                | 1.13.0         | Kotlin-native JSON                   |
| Database      | Room + SQLite bundled                | 2.8.5 / 2.7.1  | Cross-platform SQL persistence       |
| Preferences   | Multiplatform Settings               | 1.3.0          | Key-value storage                    |
| Navigation    | AndroidX Navigation3                 | 1.2.0          | Type-safe navigation                 |
| Images        | Coil 3 + ZoomImage                    | 3.6.3 / 1.7.0  | Async loading; zoomable image gallery |
| Async         | Coroutines                           | 1.11.0         | Concurrency                          |
| Build config  | BuildKonfig                          | 0.24.1         | Generated BuildConfig                |
| Build tool    | Gradle / AGP                         | 9.8.2 / 9.4.1  | Build + Android plugin               |
| Codegen       | KSP                                  | 2.3.14         | Room + Ktorfit code generation       |
| Charts        | Vico                                 | 3.4.0          | Chart rendering                      |
| Markdown      | multiplatform-markdown-renderer      | 0.46.0         | Markdown rendering                   |
| Coverage      | Kover                                | 0.9.11         | Line/branch coverage reports         |

**Desktop-only**: PDFBox 3.0.8 · FileKit 0.17.1 · JNA 5.19.1 · Logback 1.6.8

**Android-only**: CameraX 1.7.0 · MLKit barcode 17.3.0 · Chucker 4.4.0 · Accompanist permissions 0.37.3 · desugaring 2.1.5

**Test-only**: Robolectric 4.18.1 · JUnit 4.13.2 · Espresso 3.7.0 · Compose UI test (`junit4` / `ui-test-manifest` 1.13.1)

**AndroidX**: activity-compose 1.13.0 · preference-ktx 1.2.1

## Architecture

**Type**: Layered Clean Architecture — 3 layers sharing `commonMain`.

Dependency rule: `app → domain ← data` (domain never depends on data).

### Project Structure (AGP 9)

| Module | Role |
|--------|------|
| `:androidApp` | Android application entry point (Activity, manifest, launcher resources, signing/APK packaging). Android app tasks (`assembleDebug`, `installDebug`) live here. |
| `:composeApp` | Shared KMP library: `commonMain`/`androidMain`/`desktopMain`, Compose UI, desktop distribution and tests. Android host tests stay here in `androidHostTest`; desktop tasks are unchanged. |
| `:launcher` | Kotlin/Native desktop launcher (Windows/Linux), unchanged by the migration. |

The legacy AGP 8 DSL and built-in-Kotlin opt-out flags were removed from `gradle.properties`; the AGP 9 new DSL and built-in Kotlin are used directly (no Kotlin Android plugin applied).

```
composeApp/src/
├── commonMain/kotlin/ru/rznnike/demokmp/   # shared code
├── androidMain/                             # Android expect/actual + camera/MLKit UI
├── desktopMain/                             # Desktop expect/actual + window/COM/shell
├── commonTest/                              # platform-independent tests + fakes (130 files / 111 test classes)
├── desktopTest/                             # desktop-bound tests + Compose UI smoke (30 / 30)
└── androidHostTest/                         # host-JVM Android tests, Robolectric (12 / 12)
```

> `expect`/`actual` implementations stay in `composeApp/src/androidMain` with their common declarations; only the Android entry point moved to `:androidApp`.
> No `androidTest` / `androidInstrumentedTest` source set exists — device-bound camera, ML Kit and permission flows remain untested.

### Package Map

| Package                                                 | Contents                                                                                                                                                                                     |
|---------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `app/viewmodel/**`                                      | Feature VMs: chartexample, customui, dbexample, global (configuration, profile, hotkeys), home, httpexample, navigation, pdfexample, settings, splash, wsexample + desktop `ui/viewmodel/**` |
| `app/ui/{view,item,dialog,theme}`                       | Compose screens, list items, dialogs, theme; shared `ImageGallery` + `expect/actual ImageGalleryDialog` host |
| `app/barcode/**` *(androidMain)*                        | `BarcodeAnalyzer`, scanner view, `BarcodeScannerViewModel` |
| `app/permission/**` *(androidMain)*                     | `PermissionHandler` |
| `app/ui/{activity,screen}` *(androidMain)*              | Android activity host + per-feature screens |
| `app/ui/{desktop,screen,window}` *(desktopMain)*        | Desktop host, per-feature screens, window management (`WindowUtils`, main/logger windows)                                                                                                                                                  |
| `app/error`                                             | `ErrorHandler` interface + `ErrorHandlerImpl` (error → message mapping)                                                                                                                      |
| `app/di`                                                | 8 Koin modules: AppComponent, AppModule, DatabaseModule, GatewayModule, InteractorModule, NetworkModule, PreferenceModule, ViewModelModule + platform `.android`/`.desktop` leaves |                                                   |
| `app/dispatcher/{event,notifier}`                       | `EventDispatcher` (typed pub/sub), `Notifier` (system messages)                                                                                                                              |
| `app/common/viewmodel`                                  | `BaseViewModel`, `BaseUiViewModel`                                                                                                                                                           |
| `app/{model,utils}`                                     | Shared models, Compose/platform utils                                                                                                                                                        |
| `domain/interactor/**`                                  | UseCases per feature: app, chartexample, comobjectexample, dbexample, file, httpexample, log, pdfexample, preferences, wsexample                                                             |
| `domain/common/interactor`                              | `UseCase`, `UseCaseWithParams`, `FlowUseCase`, `FlowUseCaseWithParams`, `UseCaseResult`                                                                                                      |
| `domain/gateway`                                        | Gateway interfaces (implemented in `data`)                                                                                                                                                   |
| `domain/log` + `domain/log/extension`                   | `Logger` (single-consumer queue), `LoggerExtension` base + 4 sinks (Console/File/Database/MemoryCache)                                                                                       |
| `domain/{model,utils}`                                  | Domain models (`chart`, `common`, `db`, `print`, `websocket`), pure utilities |                                                                                                                                                                |
| `data/{gateway,network,storage,preference,shell,utils}` | Implementations; `network` has `model`, 4 interceptors + `CustomServerException`; `shell` = `ShellManager` (`expect`) + desktop `PCShell`/`PowerShellWrapper` |
| `data/comobject` *(desktopMain)*                        | JNA COM wrapper (`COMObjectWrapper`)                                                                                            |

## Code Standards

- Clean Architecture: `app → domain ← data`; domain exposes gateway interfaces, data implements.
- One Koin module per concern: `AppModule`, `NetworkModule`, `DatabaseModule`, `GatewayModule`, `InteractorModule`, `PreferenceModule`, `ViewModelModule`.
- UseCases extend `UseCase`/`UseCaseWithParams`/`FlowUseCase*`, return `UseCaseResult` (errors-as-values, no exceptions across layers).
- Suspend work runs on injected `DispatcherProvider.io`, never hard-coded dispatchers.
- ViewModels extend `BaseViewModel`/`BaseUiViewModel`, expose immutable `StateFlow` UI state; `progressDelayMs` is overridable for tests.
- Platform code via `expect`/`actual` (`androidMain`/`desktopMain`).
- Errors are surfaced through the `ErrorHandler` interface (`ErrorHandlerImpl` in `app/error`), so ViewModels depend on an interface.
- Room entities + DAOs in `data/storage`, mapped to domain models via extension functions.
- KSP generates Room + Ktorfit code.
- Logging via `Logger` + `LoggerExtension` sinks; `Logger` serializes messages through one consumer coroutine (ordered, one timestamp per message).
- Navigation screens log their name on resume (`NavigationScreen` + `Logger.withTag("Navigation")`).
- Cross-screen communication via `EventDispatcher` (typed `AppEvent`), system messages via `Notifier`.
- Tests use handwritten fakes, not mocks; ViewModels are tested through `ViewModelTestRule` (`Dispatchers.setMain`) — see `testing-strategy.md`.
- UI tests use `createComposeRule()` from `androidx.compose.ui.test.junit4.v2`; desktop tests use `PreviewDesktopAppTheme` (DI-free). Screen composition is an accepted gap.
- Android host tests live in `composeApp/src/androidHostTest` and use Robolectric (`@RunWith(RobolectricTestRunner::class)`, `@GraphicsMode(NATIVE)`, `@Config(application = Application::class)`); no instrumented source set.
- Coverage via Kover 0.9.11: merged `desktopDebug` variant (desktop + android), advisory per-layer ratchets (domain 97 %, data 93 %, app 40 % LINE); `dev` source set excluded.
- Android Lint strict: `abortOnError = true`, `checkAllWarnings = true`.

## Testing

| Aspect      | Detail                                                                                                    |
|-------------|-----------------------------------------------------------------------------------------------------------|
| Stack       | `kotlin("test")`, `kotlinx-coroutines-test`, `multiplatform-settings-test`, `ktor-mock`, `koin-test`, Compose UI test, Robolectric, Kover |
| Source sets | `commonTest` (130 files / 111 classes / 679 tests), `desktopTest` (30 / 30 / 176), `androidHostTest` (12 / 12 / 38) |
| Doubles     | Hand-written `Fake*` gateways (10), `FakeShellManager`, `FakeDispatcherProvider`, `FakeCoroutineScopeProvider`, `FakeErrorHandler`, `StubResponseInterceptor` |
| Scale       | 893 `@Test` cases at source level; `desktopTest` runs 141 suites / 855 tests; `:composeApp:testAndroidHostTest` runs 123 / 717 (both 0 failures, verified 2026-12-04) |
| Gap         | No `androidTest` — camera/MLKit/permissions UI is untested; screen-level composition unverified           |

Full detail: `testing-strategy.md`.

## Security Requirements

- Signing: `demokmp.jks` keystore; passwords via Gradle properties (`PROJECT_KEYSTORE_PASSWORD`, `PROJECT_KEY_PASSWORD`) configured in `androidApp/build.gradle.kts`.
- R8/ProGuard minification + obfuscation for `staging` and `release`.
- Network over HTTPS/WSS only (Ktor client); no cleartext endpoints.
- Bundled signing key is a stub — replace before any real release (see README); signing passwords come from `gradle.properties` stubs and can be overridden with placeholder Gradle properties (`<your-key-password>` / `<your-keystore-password>`), never real secrets.
- Network logger (Chucker) code lives in shared `composeApp/src/androidMain` as a `compileOnly` dependency (the single-variant Android-KMP library cannot swap artifacts per build type); `:androidApp` selects the runtime artifact: real `library` in `debug`/`staging`, `library-no-op` in `release`.

## 📂 Codebase References

| Context        | Code                                                         |
|----------------|--------------------------------------------------------------|
| Modules        | `settings.gradle.kts` (`:androidApp`, `:composeApp`, `:launcher`) |
| Stack versions | `gradle/libs.versions.toml`, `composeApp/build.gradle.kts`, `androidApp/build.gradle.kts` |
| DI modules     | `app/di/*.kt`                                                |
| API / network  | `data/network/AppApi.kt`, `data/network/error/*.kt`          |
| UseCase base   | `domain/common/interactor/*.kt`                              |
| ViewModels     | `app/viewmodel/**`, `app/common/viewmodel/*.kt`              |
| Room DB        | `data/storage/MainDB.kt`, `data/storage/entity/*.kt`         |
| Navigation     | `app/navigation/*.kt`                                        |
| UI components  | `app/ui/view/*.kt`, `app/ui/item/*.kt`                       |
| Errors         | `app/error/ErrorHandler.kt`, `app/error/ErrorHandlerImpl.kt` |
| Logging        | `domain/log/**`, `domain/log/extension/*.kt`                 |
| Events         | `app/dispatcher/event/EventDispatcher.kt`                    |
| Tests          | `composeApp/src/{commonTest,desktopTest,androidHostTest}/`   |
| UI test hosts  | `desktopTest/.../ComposeUtilsTest.kt`, `androidHostTest/.../ComposeUiHostSmokeTest.kt` |
| Coverage       | `composeApp/build.gradle.kts` (`kover`)                     |

## Related Files

- `code-patterns.md` · `testing-strategy.md` · `business-domain.md` · `business-tech-bridge.md` · `decisions-log.md` · `living-notes.md`
