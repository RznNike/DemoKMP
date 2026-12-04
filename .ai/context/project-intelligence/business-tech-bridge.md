<!-- Context: project-intelligence/bridge | Priority: high | Version: 1.5 | Updated: 2026-12-04 -->

# Business ↔ Tech Bridge

> Maps DemoKMP's goal (demonstrate KMP solutions) to concrete technical implementations.

## Quick Reference

- **Purpose**: connect the demo goal to what is actually built
- **Update When**: features added or removed

## Core Mapping

| Goal                                | Technical Solution                                                                                  | Why                                                            | Value                            |
|-------------------------------------|-----------------------------------------------------------------------------------------------------|----------------------------------------------------------------|----------------------------------|
| Cross-platform code sharing         | Kotlin Multiplatform `commonMain` + `expect/actual` in `:composeApp`; `:androidApp` is the Android entry point; `:launcher` is the Kotlin/Native PC launcher | Single source of truth with AGP 9 module boundaries             | Learn once, run on PC + Android  |
| Maintainable architecture           | Clean Architecture (app/domain/data)                                                                | Testable, decoupled                                            | Patterns learners can copy       |
| Modern declarative UI               | Compose MP + Material 3 + MVVM                                                                      | Shared UI across targets                                       | One UI skill set                 |
| Realistic backend usage             | Ktor + Ktorfit HTTP & WebSocket demos                                                               | Real network integration                                       | Ready-made reference             |
| Persistence demos                   | Room (SQL) + Multiplatform Settings                                                                 | Show DB + prefs patterns                                       | Copy-paste persistence           |
| Platform-specific power             | COM objects (Win), PDF, camera/barcode (Android)                                                    | Show native interop                                            | Beyond common code               |
| Verified, regression-safe solutions | `commonTest` + `desktopTest` + `androidHostTest` with fakes; Kover + Robolectric + Compose UI smoke | Every layer/ViewModel exercised automatically; UI infra proven | Learners can trust the reference |

## Feature Mapping Examples

### Feature: HTTP example screen

**Business Context**:
- User need: a working network-call example
- Business goal: demonstrate HTTP integration

**Technical Implementation**:
- Solution: `AppApi` (Ktorfit) → `HTTPExampleGatewayImpl` → `GetRandomImageLinksUseCase` → `HTTPExampleViewModel`
- Architecture: full `app → domain ← data` flow

**Connection**: shows the complete layered flow end to end, so learners can copy it wholesale. Tapping a result opens the shared `ImageGallery` (`commonMain` + `expect/actual` dialog host), so the gallery works on both targets.

### Feature: Custom logger

**Business Context**:
- User need: structured logging example
- Business goal: demonstrate a modular, pluggable design

**Technical Implementation**:
- Solution: `Logger` + extensions (Console/File/DB/Memory), `LogGatewayImpl`, Room DAOs
- Architecture: abstractions in domain, implementations in data

**Connection**: showcases the modular, layered design the project teaches.

### Feature: Automated test suite

**Business Context**:
- User need: confidence that the reference actually works
- Business goal: make the demo trustworthy and regression-safe

**Technical Implementation**:
- Solution: `commonTest` (130 files / 111 classes / 679 tests) with `kotlin.test` + `kotlinx-coroutines-test` + `ktor-mock` + Compose UI test; `desktopTest` (30 / 176) for platform-bound + UI smoke tests; `androidHostTest` (12 / 38) for Android host-JVM tests — **893 source-level `@Test` cases**. Executed (verified 2026-12-04): `desktopTest` 141 suites / 855 tests; `:composeApp:testAndroidHostTest` 123 suites / 717 tests.
- Architecture: handwritten `Fake*` gateways in `domain/gateway`, `FakeShellManager`, `FakeDispatcherProvider`, `FakeCoroutineScopeProvider`, `FakeErrorHandler`, `StubResponseInterceptor`; `ViewModelTestRule` for `Dispatchers.setMain`; Robolectric for Android framework; Kover for coverage.
- Coverage: all UseCases, all ViewModels except `BarcodeScannerViewModel`, all 10 gateway impls, Koin graph (`verify()` + runtime resolution on both platforms), screen registration, network interceptors, DAOs, logger sinks, navigation, domain utils/models, desktop platform helpers, 5 Compose UI smoke classes. Kover overall baseline 32.84 % line (2026-10-31) plus advisory per-layer ratchets (domain 97 / data 93 / app 40).

**Connection**: turns the demo from "code that looks right" into "code that is verified" — the strongest teaching signal the project can send.

## Trade-off Decisions

| Situation                       | Business Priority     | Technical Priority         | Decision                                                             | Rationale                                         |
|---------------------------------|-----------------------|----------------------------|----------------------------------------------------------------------|---------------------------------------------------|
| Demo clarity vs completeness    | Show many features    | Keep codebase small        | Many small isolated demo screens                                     | Each solution stays standalone and copyable       |
| Demo simplicity vs test tooling | Minimize deps & setup | Maximize regression safety | `kotlin.test` + fakes + `ktor-mock`, no mocking framework            | Both goals met; no heavy multiplatform test setup |
| Android coverage vs demo scope  | Keep demo light       | Cover platform code        | Host-JVM `androidHostTest` (12 classes, 7 Robolectric), no emulator | Real framework coverage without device overhead   |
| UI coverage vs harness cost     | Show working UI       | Avoid fake harnesses       | 5 component-level Compose smoke tests, no screen composition         | Proves the infra; screens need global Koin        |

## Common Misalignments

| Misalignment              | Warning Signs                           | Resolution                                       |
|---------------------------|-----------------------------------------|--------------------------------------------------|
| Over-engineering the demo | Production-grade abstractions appear    | Keep demos minimal and illustrative              |
| Untested "done"           | A feature is merged without a test file | Add a `Fake` + test alongside the feature        |
| "UI is covered"           | Only component smoke tests exist        | State that screen composition is an accepted gap |

## Onboarding Checklist

- [ ] See how each demo maps to a learning goal
- [ ] Understand the key trade-off (breadth vs simplicity)
- [ ] Know how to add a test for a new feature

## 📂 Codebase References

| Context    | Code                                                                                                                                                                                   |
|------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Modules    | `settings.gradle.kts` (`:androidApp`, `:composeApp`, `:launcher`)                                                                                                                     |
| HTTP flow  | `data/network/AppApi.kt`, `data/gateway/HTTPExampleGatewayImpl.kt`, `domain/interactor/httpexample/GetRandomImageLinksUseCase.kt`, `app/viewmodel/httpexample/HTTPExampleViewModel.kt` |
| Logger     | `domain/log/**`                                                                                                                                                                        |
| Screens    | `app/viewmodel/**`, `app/ui/**`                                                                                                                                                        |
| Gallery    | `app/ui/view/ImageGallery.kt`, `ImageGallery.android.kt`, `ImageGallery.desktop.kt`                                                                                                    |
| Test suite | `composeApp/src/commonTest/`, `desktopTest/`, `androidHostTest/`                                                                                                                       |
| Coverage   | `composeApp/build.gradle.kts` (`kover`)                                                                                                                                                |

## Related Files

- `business-domain.md` · `technical-domain.md` · `testing-strategy.md` · `code-patterns.md` · `decisions-log.md` · `living-notes.md`
