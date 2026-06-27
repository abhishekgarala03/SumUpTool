# SumUpTool — Architecture

This document explains the architectural decisions, trade-offs, and module structure of the
SumUpTool KMP application. It's intentionally prescriptive so future contributors don't
accidentally drift away from the constraints that keep the codebase maintainable.

## High-level

SumUpTool is built on the **Clean Architecture / MVVM / Repository Pattern** triad, with
**Kotlin Multiplatform** providing shared business logic across Android and iOS. There is
exactly one source of truth for domain logic and one database; the UI layers are thin and
swappable.

```
androidApp / iosApp
        │
        ▼
   navigation (SumUpNavHost)
        │
        ▼
   feature/*  (Compose UI + ViewModels)
        │
        ▼
   domain/   (Use cases, models)
        │
        ▼
   data/     (Repository implementations)
        │
        ▼
   core/     (network, database, security, datastore, ui, designsystem, util, analytics, common)
```

## Module rules

- `core/*` modules have **no** dependency on `domain` or `data`. They are framework utilities
  that any layer can use.
- `domain` has **no** dependency on `data`, `feature`, `navigation`, or `androidApp`.
- `data` depends only on `core/*` and `domain`. It does **not** know about Compose or UI.
- `feature/*` depends on `domain`, `navigation`, and `core/*`. They never import another
  feature module directly.
- `androidApp` and the iOS bridge (`ios-bridge`) are the only modules that depend on
  every feature module. They wire up DI and entry points.

This tree structure is what makes features truly modular: you can remove `feature/summarize`
and the rest still compiles, runs, and routes elsewhere.

## Why Kotlin Multiplatform?

- Single Kotlin codebase for **business logic, persistence, networking, and use cases**.
- UI is shared via **Compose Multiplatform** for both Android and iOS. Where platform
  idioms are required (Activity APIs, Keychain), we use `expect`/`actual`.
- **No** shared binary dependency on Compose for iOS UI itself (we use the Multiplatform
  Compose UI runtime); the data + domain code is shared through a KMP framework.

## Dependency Injection

We use **Koin** because:
- Pure Kotlin (works on iOS without reflection)
- Small footprint (~250KB)
- Compile-time-safe DSL
- ViewModel integration via `koin-viewmodel`

Modules:
- `sharedDomainModule(...)` wires the shared layer.
- Platform modules in `androidApp` (Koin Android) and `ios-bridge` (pure Koin) add
  platform-specific bindings.

## Persistence

**SQLDelight** is preferred because it generates type-safe Kotlin from `.sq` files, works
identically on Android and iOS, and has first-class Flow support.

Encryption for API keys is done with:
- Android: `EncryptedSharedPreferences` (Jetpack Security) backed by Android Keystore.
- iOS: `Keychain Services` (kSecClassGenericPassword).

## Networking

We use **Ktor Client** with:
- `OkHttp` engine on Android.
- `Darwin` engine on iOS.
- Streaming via `client.preparePost(...).execute()` + a hand-rolled `SseLineParser`.
- Single `OpenAiCompatibleClient` class that targets every supported provider.

## Concurrency

- `kotlinx.coroutines` for asynchronous work.
- `StateFlow` for UI state.
- Suspend functions for one-shot work.
- ViewModels scope work to `viewModelScope`.

## Security posture

- API keys are never logged.
- Secrets stored encrypted (Keystore / Keychain).
- `expectSuccess = false` on the HTTP client so we never leak exception details to logs.
- Network requests run with HTTPS-only (configurable per provider).
- LLM prompts are sanitized of trailing control characters; we never include user-supplied
  HTML in any system prompt.

## Build & CI

- Single **version catalog** at `gradle/libs.versions.toml`.
- 100% Kotlin DSL (no Groovy).
- GitHub Actions build matrix covers `macos-14` (Android + iOS).
- Encrypted keystore support for release AABs.

## Verification checklist

The following must be true at the end of every phase:

1. `./gradlew :shared:core:common:jvmTest` — passes
2. `./gradlew :shared:core:util:jvmTest` — passes
3. `./gradlew :shared:core:network:jvmTest` — passes
4. `./gradlew :shared:domain:test` — passes
5. `./gradlew :androidApp:assembleDebug` — succeeds
6. `./gradlew :androidApp:lintDebug` — clean
7. iOS framework builds: `./gradlew :shared:ios-bridge:assembleSharedDebugXCFramework`
8. UI smoke test: app launches, Home → Summarize → Provider edit → Settings flow works
9. Encrypted key round-trip: add provider, kill app, relaunch — key still works
10. Streaming: enable streaming → summarize → confirm token-by-token rendering