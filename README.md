# NewsAppNow - Modern Android News Reader

A clean, modern Android news application built with Jetpack Compose, following Clean Architecture principles. Features trending headlines from user-selected English sources with in-app reading, offline article saving, and Material 3 design.

<img src="Articles%20Screen.png" width="240" alt="Headlines Screen" /> <img src="Preview%20Article.png" width="240" alt="Long Press Preview" />
## 🚀 Features

- **📰 Headlines**: Browse latest articles from selected news sources
- **👆 Long Press Preview**: Instagram-style preview with 500ms delay - hold to see full headline and description, tap to navigate
- **🔧 Sources**: Select from available English news sources  
- **💾 Saved Articles**: Bookmark articles for offline reading
- **📱 WebView Reader**: Read articles in-app with Google's Accompanist WebView (To be replaced due to deprecation)
- **🎨 Material 3 Design**: Modern UI with dynamic color theming
- **♿ Accessibility**: Full accessibility support with semantic roles
- **🏗️ Clean Architecture**: Streamlined 8-module MVVM with Hilt DI
- **🧪 Comprehensive Testing**: 80%+ test coverage with unit, UI, and integration tests

## 🏛️ Architecture

```
app/                     # Navigation, theming, main activity
├─ feature/
│  ├─ headlines/        # Headlines list + WebView reader + Long press preview
│  ├─ sources/          # Sources selection
│  └─ saved/           # Saved articles management + Long press preview
└─ core/
   ├─ model/           # Domain models + UI components + Test utilities
   ├─ network/         # NewsAPI service, DTOs, mappers
   ├─ database/        # Room database, DAOs, entities
   ├─ data/           # Repository interfaces + implementations + DataStore
   └─ domain/         # Use cases, business logic
```

**Dependency Flow**: `app` → `feature` → `core`

## 🛠️ Tech Stack

- **Language**: Kotlin with KSP (Kotlin Symbol Processing)
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM + Clean Architecture  
- **DI**: Hilt 2.48
- **Database**: Room 2.6.1 with KSP
- **Preferences**: DataStore Preferences
- **Networking**: Retrofit + kotlinx.serialization
- **Images**: Coil Compose
- **WebView**: Google Accompanist WebView 0.32.0
- **Testing**: JUnit4, MockK, Turbine, Espresso, Compose UI Testing
- **Build**: Gradle with Version Catalogs, Spotless for formatting

## 📋 Setup Instructions

### Prerequisites
- Android Studio Flamingo or newer
- JDK 17+
- Android SDK (compileSdk 34, minSdk 24)

### 1. Get NewsAPI Key
1. Register at [NewsAPI.org](https://newsapi.org/)
2. Get your free API key

### 2. Configure API Key
1. Copy `local.properties.sample` to `local.properties`
2. Add your API key:
   ```properties
   NEWSAPI_KEY=your_api_key_here
   ```
   Note that for this exercise, an API key is committed to git just to ensure the app can be reviewed easily

## 🧪 Testing

The app features comprehensive testing infrastructure with 80%+ coverage target:

### Test Architecture
- **TestFixtures**: Shared test utilities via Gradle testFixtures
- **Fake Repositories**: Deterministic testing with in-memory implementations  
- **Test Data Factory**: Consistent test data creation across modules
- **Coroutines Testing**: TestDispatcher with MainDispatcherRule for proper async testing

### Unit Tests
```bash
./gradlew test                    # All unit tests across modules
./gradlew testDebugUnitTest      # Debug unit tests only
./gradlew :feature:headlines:test # Specific module tests
```

**Coverage Includes:**
- ✅ ViewModels with StateFlow testing using Turbine
- ✅ Use Cases with MockK and coroutines testing  
- ✅ Repository implementations with fake data sources
- ✅ Database DAOs with in-memory Room database
- ✅ Network layer with MockWebServer integration

### UI Tests  
```bash
./gradlew connectedAndroidTest   # Instrumentation tests on device/emulator
./gradlew :feature:headlines:connectedAndroidTest # Module-specific UI tests
```

**UI Testing Features:**
- ✅ Compose UI Testing with semantic matchers
- ✅ MockK integration for androidTest with mockk-android
- ✅ Navigation testing with TestNavHostController
- ✅ User interaction flows and state verification
- ✅ Accessibility testing with content descriptions

### Test Commands
```bash
# Run all tests (unit + instrumentation)
./gradlew check

# Test specific layers
./gradlew :core:data:test          # Repository layer
./gradlew :core:domain:test        # Use case layer  
./gradlew :feature:headlines:test  # Feature layer
```

### Code Quality
```bash
./gradlew lint                   # Android lint
./gradlew spotlessCheck         # Code formatting check
./gradlew spotlessApply         # Auto-fix formatting
```

## 📱 Usage

1. **First Launch**: Navigate to Sources tab to select news sources
2. **Browse Headlines**: View latest articles in Headlines tab
3. **Preview Articles**: Hold any article for 500ms to see full headline and description in Instagram-style preview
4. **Read Full Articles**: Quick tap any article to open in WebView reader
5. **Save Articles**: Use bookmark icon to save for offline reading
6. **Manage Saved**: View and delete saved articles in Saved tab (also supports long press preview)

## 🔧 Configuration

### Build Variants
- **Debug**: Development build with logging enabled
- **Release**: Production build with ProGuard optimization

### API Configuration
- **Base URL**: `https://newsapi.org/`
- **Rate Limits**: 1000 requests/day (free tier)
- **Language Filter**: English sources only
- **Page Size**: 10 articles per source

## 🎯 Key Architectural Decisions

### Clean Architecture Implementation
- **Strict Layer Separation**: Feature modules only depend on core modules, never each other
- **Domain-First Design**: Business logic isolated in use cases, independent of frameworks
- **Repository Abstraction**: Interface-based repositories for testability and flexibility
- **Dependency Inversion**: High-level modules don't depend on low-level implementation details

### State Management Strategy  
- **Unidirectional Data Flow**: Actions up, state down via ViewModels
- **StateFlow**: Reactive state management with `stateIn()` for lifecycle-aware updates
- **Compose Integration**: `collectAsStateWithLifecycle` for efficient recomposition
- **State Hoisting**: Stateless Composables with state managed at ViewModel level
- **Flow Combination**: Merge saved status with articles using `combine()`

### Data Layer Architecture
- **Repository Pattern**: Single source of truth for each data type (Articles, Sources, Saved)
- **Multi-Source Strategy**: API calls for fresh data, Room for offline persistence  
- **Caching Strategy**: In-memory caching in repositories to minimize API calls
- **Data Transformation**: Network DTOs → Domain models via mapper functions
- **Error Resilience**: Graceful degradation when individual news sources fail

### Testing Philosophy  
- **Test Pyramid**: Unit tests > Integration tests > UI tests for optimal coverage/speed ratio
- **Testable Architecture**: Dependency injection enables easy mocking and testing
- **TestFixtures**: Gradle testFixtures plugin for sharing test utilities across modules
- **Deterministic Testing**: Fake implementations over mocks for behavioral testing
- **Flow Testing**: Turbine library for testing Kotlin Flow emissions and StateFlow

### Modern Android Practices
- **KSP over KAPT**: Faster build times with Kotlin Symbol Processing for Hilt and Room
- **Compose UI**: Declarative UI with Material 3 design system
- **Version Catalogs**: Centralized dependency management in libs.versions.toml
- **Spotless Integration**: Automated code formatting with ktlint integration
- **Gradle Convention Plugins**: Shared build logic for consistency across modules

## 🏗️ Development Guidelines

### Code Style
- No wildcard imports (enforced by Spotless)
- Explicit imports throughout codebase
- Consistent naming conventions
- KDoc for public interfaces

### Architecture Rules
- Unidirectional data flow
- Single source of truth
- Repository interfaces for testability  
- Dependency injection everywhere
- Stateless Composables with hoisted state

### Testing Strategy
- **Unit Tests**: ViewModels, Use Cases, Repositories with MockK and Turbine
- **Integration Tests**: Database layer with in-memory Room, Network layer with real API calls
- **UI Tests**: Critical user flows with Compose Testing and MockK-Android
- **Test Organization**: TestFixtures for shared utilities, Fake implementations for deterministic tests

## 🚧 Current State & Limitations

### ✅ **Implemented Features**
- **Complete Architecture**: All Clean Architecture layers implemented and tested
- **Full Feature Set**: Headlines browsing, source selection, article saving, in-app reading
- **Comprehensive Testing**: 80%+ coverage with unit, integration, and UI tests
- **Modern Stack**: Compose UI, Hilt DI, Room database, Retrofit networking
- **Code Quality**: Spotless formatting, lint checks, proper error handling

### ⚠️ **Known Limitations**
- **API Rate Limits**: 1000 requests/day with free NewsAPI tier
- **Source Limitation**: NewsAPI requires individual requests per source (max 5 for performance)
- **No Offline HTML**: WebView requires internet for article content (only metadata cached)
- **Error Recovery**: Some network error scenarios could have better retry mechanisms

---