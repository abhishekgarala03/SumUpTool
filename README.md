# SumUpTool - AI-Powered Content Summarizer

Production-ready Kotlin Multiplatform Mobile (KMP) application that runs natively on Android and iOS.

## Features
- Summarize any publicly accessible content (URLs, videos, audio, documents, text)
- Multiple AI providers via OpenAI-compatible API (OpenAI, OpenRouter, Groq, Gemini, DeepSeek, Mistral, Together, Fireworks, Ollama, LM Studio)
- Encrypted storage for API keys
- Streaming responses, retry, stop generation
- Smart chunking for large documents
- Multiple summary templates (Short, Detailed, Executive, ELI5, Technical, etc.)
- History, Favorites, Collections, Search
- Markdown rendering, Reader Mode
- Export to PDF, Markdown, TXT, JSON, DOCX
- Offline-first design
- Material 3 + Dynamic Colors + Dark/Light + Tablet + Landscape

## Project Structure
```
SumUpTool/
├── androidApp/          # Android entry point
├── iosApp/              # iOS entry point
└── shared/              # KMP shared module
    ├── core/            # core/common, network, database, datastore, security, analytics, ui, designsystem, util
    ├── domain/          # Use cases, models, business logic
    ├── data/            # Repositories, data sources
    ├── navigation/      # Type-safe navigation
    └── feature/         # onboarding, home, summarize, history, search, favorites, collections, settings, providers, profile
```

## Architecture
Clean Architecture + MVVM + Repository Pattern + Koin DI + SQLDelight + Ktor + Compose Multiplatform.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for full architectural decisions.

## Build
```bash
# Android
./gradlew :androidApp:assembleDebug

# iOS (run on macOS with Xcode)
cd iosApp && pod install && open SumUpTool.xcworkspace
```

## Testing
```bash
./gradlew test
./gradlew :androidApp:connectedAndroidTest
```

## CI/CD
GitHub Actions in `.github/workflows/`.