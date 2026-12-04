<!-- Context: project-intelligence/decisions | Priority: medium | Version: 1.5 | Updated: 2026-12-04 -->

# Decisions Log

> Architectural decisions for DemoKMP with context. Format: Context → Decision → Rationale → Alternatives → Impact.

## Quick Reference

- **Purpose**: why key choices were made
- **Status**: Decided | Pending | Deprecated

## Decision: Kotlin Multiplatform for shared code

**Date**: 2026-10-15 · **Status**: Decided
- **Context / Decision**: One codebase for PC (Windows/Linux JVM) and Android → Kotlin Multiplatform (`commonMain` + `androidMain` + `desktopMain`).
- **Rationale**: Maximizes shared Kotlin while allowing platform code via `expect/actual`.
- **Alternatives**: Separate native apps (2x code, drift); Flutter (Dart, weaker JVM interop).
- **Impact**: ✅ One codebase · ⚠️ `expect/actual` boilerplate, platform divergence risk.

## Decision: Compose Multiplatform for UI

**Date**: 2026-10-15 · **Status**: Decided
- **Context / Decision**: UI must run on Desktop and Android without duplicate view code → Compose Multiplatform with Material 3.
- **Rationale**: Single declarative UI layer; familiar Compose skills.
- **Alternatives**: Native UI per platform (2x work); Compose + Swing (two toolkits).
- **Impact**: ✅ Shared UI · ⚠️ Some desktop-specific caveats.

## Decision: Clean Architecture layering (app/domain/data)

**Date**: 2026-10-15 · **Status**: Decided
- **Context / Decision**: The demo must show a maintainable, testable structure → three layers with dependency rule `app → domain ← data`.
- **Rationale**: Decouples business rules from frameworks; makes the pattern copyable.
- **Alternatives**: Flat feature-by-feature structure — mixes concerns.
- **Impact**: ✅ Clear boundaries · ⚠️ More files/interfaces.

## Decision: Koin for dependency injection

**Date**: 2026-10-15 · **Status**: Decided
- **Context / Decision**: Need DI that works across Android and Desktop → Koin, one module per concern.
- **Rationale**: Multiplatform-friendly, no codegen, simple DSL.
- **Alternatives**: Manual DI (boilerplate); Kodein (extra learning curve).
- **Impact**: ✅ Simple wiring · ⚠️ Runtime (not compile-time) resolution.

## Decision: Room for local persistence

**Date**: 2026-10-15 · **Status**: Decided
- **Context / Decision**: Need cross-platform SQL storage with a familiar API → Room (KSP) + bundled SQLite.
- **Rationale**: KMP support, compile-time-verified queries, Android familiarity.
- **Alternatives**: SQLDelight (different DSL); raw SQLite (manual, unsafe).
- **Impact**: ✅ Typed queries · ⚠️ KSP codegen step before compile.

## Decision: Errors-as-values via UseCaseResult

**Date**: 2026-10-15 · **Status**: Decided
- **Context / Decision**: Error handling must be consistent and testable across layers → UseCases return `UseCaseResult<R>` (data or error), not thrown exceptions.
- **Rationale**: Explicit; no hidden control flow across boundaries; easy to map to UI.
- **Alternatives**: Exceptions (implicit, easy to leak); Kotlin `Result` (less domain context).
- **Impact**: ✅ Explicit errors · ⚠️ Wrapper at each use site.

## Decision: Shared test source set with kotlin.test

**Date**: 2026-10-16 · **Status**: Decided
- **Context / Decision**: Regression safety without a heavy multiplatform test framework → `commonTest` with `kotlin("test")` + `kotlinx-coroutines-test`; platform-bound tests in `desktopTest` / `androidHostTest`.
- **Rationale**: Platform-independent tests run on every target; `kotlin.test` keeps dependencies minimal.
- **Alternatives**: Per-target duplicated test sets (drift); Kotest/MockK (heavier setup).
- **Impact**: ✅ 893 source-level tests over 3 source sets · ⚠️ Android platform code remains thin.

## Decision: Handwritten fakes over a mocking framework

**Date**: 2026-10-16 · **Status**: Decided
- **Context / Decision**: Gateways are interfaces in `domain`, so doubles must implement them → handwritten `Fake*` classes in `commonTest`, mirroring the production package. No mocking framework.
- **Rationale**: Minimal dependencies, inspectable state, identical behavior on every target.
- **Alternatives**: MockK / Turbine (multiplatform setup cost, harder-to-read expectations).
- **Impact**: ✅ Explicit test state · ⚠️ Fakes must be updated when interfaces change.

## Decision: ViewModel tests via `Dispatchers.setMain` + shared rule

**Date**: 2026-10-29 · **Status**: Decided
- **Context / Decision**: `viewModelScope` hardcodes `Dispatchers.Main`; without replacement VM `init` runs on the Swing EDT or throws on the Android host JVM → test through `ViewModelTestRule`, which calls `Dispatchers.setMain`/`resetMain` and hands out `FakeDispatcherProvider` + `FakeCoroutineScopeProvider` on one `TestDispatcher`.
- **Rationale**: No production refactor; virtual time controls the 250 ms progress debounce; one scheduler shared with `runTest`.
- **Alternatives**: Inject a scope into every ViewModel (invasive); poll wall-clock time (flaky).
- **Impact**: ✅ All ViewModels testable unchanged · ⚠️ Tests must use `runTest(rule.dispatcher)` and pair `start()`/`stop()`.

## Decision: `ErrorHandler` as an interface

**Date**: 2026-10-29 · **Status**: Decided
- **Context / Decision**: ViewModels needed a substitutable error-mapping collaborator for tests → extract `ErrorHandler` (interface, `suspend fun proceed`) and `ErrorHandlerImpl` in `app/error`; bind the impl in Koin.
- **Rationale**: Tests inject `FakeErrorHandler`; ViewModels depend on an abstraction.
- **Alternatives**: Keep a concrete class — forces real error mapping in every VM test.
- **Impact**: ✅ Testable error paths · ⚠️ One extra binding to keep registered.

## Decision: Logger serialized through one consumer channel

**Date**: 2026-10-26 · **Status**: Decided
- **Context / Decision**: Concurrent logging could interleave sink writes and produce inconsistent timestamps → `Logger` captures one timestamp per message and enqueues the write on a single-consumer `Channel`; extensions receive `timestamp`.
- **Rationale**: Ordered, non-interleaved output without per-call semaphore locking.
- **Alternatives**: Semaphore around each extension call — replaced; allowed interleaving.
- **Impact**: ✅ Ordered logs, one timestamp · ⚠️ `Logger` must be initialized (`reset()` in tests) and assertions must wait for the queue to drain.

## Decision: `androidHostTest` for Android-only code

**Date**: 2026-10-29 · **Status**: Decided (extended 2026-11-05)
- **Context / Decision**: Android-only ViewModels and framework code cannot run in `commonTest`/`desktopTest` → `androidHostTest` on the host JVM with `isReturnDefaultValues = true`; reuse `ViewModelTestRule`; later added Robolectric for real framework/resource behavior.
- **Rationale**: Covers Android logic without an emulator while keeping `commonTest` platform-independent.
- **Alternatives**: Instrumented tests only (slow, device-bound); leave Android untested.
- **Impact**: ✅ 12 classes / 38 tests (7 Robolectric, 5 plain host JVM) · ⚠️ No `androidTest`; camera/MLKit/permissions still untested.

## Decision: Kover for coverage measurement

**Date**: 2026-10-31 · **Status**: Decided
- **Context / Decision**: No coverage signal existed and test growth needed a baseline → Kover 0.9.11, merged `desktopDebug` variant (`desktop` + `android`), initial advisory `minValue = 70` LINE (superseded 2026-11-10 by per-layer tier ratchets), generated code excluded.
- **Rationale**: First-class Kotlin coverage; merged variant covers both targets in one report.
- **Alternatives**: JaCoCo (weaker KMP support); no measurement.
- **Impact**: ✅ Last overall baseline 32.84 % line (2026-10-31) · ⚠️ Advisory tier ratchets: domain 97 %, data 93 %, app 40 %; `dev` source set stays excluded.

## Decision: Per-layer Kover tier ratchets

**Date**: 2026-11-10 · **Status**: Decided
- **Context / Decision**: A single 70 % line floor hid per-layer regressions → split verify into `domainTier` (97 % LINE), `dataTier` (93 %), `appTier` (40 %), each `copyVariant(..., "desktopDebug")` from the merged variant.
- **Rationale / Alternatives**: Each layer's budget matches its testability; a single floor was meaningless at 32.84 % overall.
- **Impact**: ✅ Layer-specific coverage signal · ⚠️ All three tiers are advisory (`warningInsteadOfFailure = true`), so no build failure yet.

## Decision: Robolectric for Android host tests

**Date**: 2026-11-05 · **Status**: Decided
- **Context / Decision**: Koin Android modules and Compose needed real framework behavior without a device → `robolectric` (currently 4.18.1) + JUnit4 + Espresso in `androidHostTest`, `isIncludeAndroidResources = true`, test JVM on Java 21, `@Config(application = Application::class)` to avoid global Koin startup.
- **Rationale**: Real `SharedPreferences`/Room round-trips and a Compose host at host-JVM speed.
- **Alternatives**: Instrumented tests (device-bound); pure fakes only (cannot prove framework wiring).
- **Impact**: ✅ Android runtime coverage in CI-friendly tests · ⚠️ ~9 s per Compose class; Java 21 test JVM required.

## Decision: Compose UI smoke tests on the desktop host

**Date**: 2026-11-06 · **Status**: Decided
- **Context / Decision**: The UI layer had zero meaningful tests, and full screen composition needs global Koin + a window host → ship 5 component-level smoke classes in `desktopTest` with `createComposeRule()` (`junit4.v2`) and the DI-free `PreviewDesktopAppTheme`; no screen-level composition.
- **Rationale**: Cheap (~2–5 s total), hermetic, and proves the UI-test infra works without faking the harness.
- **Alternatives**: Full screen tests (would prove the harness, not the UI); Robolectric mirrors (~9 s each, no extra signal).
- **Impact**: ✅ 15 UI tests · ⚠️ Screen composition and visual styling remain accepted gaps.

## Decision: No CI pipeline and no instrumented source set (for now)

**Date**: 2026-10-30 · **Status**: Decided
- **Context / Decision**: The project is a local-only reference demo and a CI runner/device workflow adds overhead → tests run locally; no `androidTest`/`androidInstrumentedTest` source set.
- **Rationale**: Keeps the demo light; host-JVM tests already cover the valuable non-device logic.
- **Alternatives**: GitHub Actions + emulator matrix.
- **Impact**: ✅ Minimal setup · ⚠️ Regressions are not enforced on change; camera/MLKit/permissions remain untested. Revisit gate: a local device workflow.

## Decision: AGP 9 new project structure

**Date**: 2026-12-03 · **Status**: Decided
- **Context / Decision**: AGP 9 no longer accepts the Android application plugin in the same subproject as Kotlin Multiplatform, and the old DSL/built-in-Kotlin opt-outs were removed → move the Android entry point (Activity, manifest, launcher resources, signing, APK packaging) into `:androidApp`; keep shared KMP code, the Android-KMP library plugin, desktop distribution and host tests in `:composeApp`; leave `:launcher` as a Kotlin/Native desktop launcher. Android app tasks (`assembleDebug`, `installDebug`) live in `:androidApp`, Android host tests stay in `:composeApp`'s `androidHostTest` source set, and desktop tasks are unchanged.
- **Rationale**: Matches the AGP 9 recommended structure while keeping `expect`/`actual` declarations with their common code in `composeApp/src/androidMain`.
- **Alternatives**: Keep the deprecated single-module layout (unsupported by AGP 9); extract a separate desktop application module (unnecessary — desktop already lives in `:composeApp`).
- **Impact**: ✅ AGP 9-compatible module boundaries · ✅ Host tests run via `:composeApp:testAndroidHostTest` (717 tests, 0 failures) · ✅ Debug/staging APKs and desktop tests verified.
- **Follow-ups applied during validation**: restored KMP-level `jvmToolchain(21)`, set shared-library namespace to `ru.rznnike.demokmp.shared`, added entry-point dependencies in `:androidApp`, enabled `publicResClass` and `withHostTest.isReturnDefaultValues`, and centralized BuildKonfig flavor detection in `:composeApp`. AGP 9's public `computeTaskName` cannot derive per-variant lint task names, so the lint task name is built from `variant.name` with an explanatory comment.

## Decision: Shared image gallery (Android-only → `commonMain`)

**Date**: 2026-12-03 · **Status**: Decided
- **Context**: The zoomable image gallery existed only on Android and used Telephoto.
- **Decision**: Move `ImageGallery` to `commonMain` using ZoomImage (`CoilZoomAsyncImage`); isolate the window host as `expect fun ImageGalleryDialog` with `Dialog` actuals in `androidMain`/`desktopMain`; drop Telephoto.
- **Rationale**: One gallery for both targets; only the platform dialog host differs.
- **Alternatives**: Keep two platform implementations (drift); full-screen Compose overlay in common (no native dialog semantics).
- **Impact**: ✅ Gallery available on desktop + Android; adds ZoomImage/Coil integration · ⚠️ UI-only, covered by smoke tests rather than gallery-specific tests.

---

## Deprecated Decisions

| Decision   | Date | Replaced By | Why |
|------------|------|-------------|-----|
| Android application entry point inside `:composeApp` | 2026-10-15 | AGP 9 new structure (2026-12-03) | AGP 9 requires a dedicated Android application module |
| Telephoto for the Android-only image gallery | — | Shared ZoomImage gallery (2026-12-03) | Gallery moved to `commonMain` |

## Onboarding Checklist

- [ ] Understand why KMP, Compose, Clean Arch, Koin, Room were chosen
- [ ] Understand the errors-as-values choice and the `ErrorHandler` interface split
- [ ] Understand the test source-set split, `ViewModelTestRule`, and the fakes-over-mocks convention
- [ ] Understand the coverage stack (Kover + Robolectric + Compose UI host) and its accepted gaps
- [ ] Understand the AGP 9 module split (`:androidApp`, `:composeApp`, `:launcher`) and where each Gradle task lives

## 📂 Codebase References

| Decision         | Code                                                                     |
|------------------|--------------------------------------------------------------------------|
| Module split     | `settings.gradle.kts`, `androidApp/build.gradle.kts`, `composeApp/build.gradle.kts` |
| Layering         | `app/`, `domain/`, `data/`                                               |
| DI               | `app/di/*.kt`                                                            |
| DB               | `data/storage/`                                                          |
| Network          | `data/network/`                                                          |
| Errors           | `domain/common/interactor/UseCaseResult.kt`, `app/error/ErrorHandler.kt` |
| Logging          | `domain/log/Logger.kt`                                                   |
| Test source sets | `commonTest/`, `desktopTest/`, `androidHostTest/`                        |
| Fakes            | `composeApp/src/commonTest/.../domain/gateway/Fake*.kt`                  |
| Coverage         | `composeApp/build.gradle.kts` (`kover`)                                  |

## Related Files

- `technical-domain.md` · `testing-strategy.md` · `code-patterns.md` · `business-tech-bridge.md` · `living-notes.md`
