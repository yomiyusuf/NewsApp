# NewsAppNow - Modern Android News Reader

A clean, modern Android news application built with Jetpack Compose, following Clean Architecture principles. Features trending headlines from user-selected English sources with in-app reading, offline article saving, and Material 3 design.

## 🚀 Features

- **📰 Headlines**: Browse latest articles from selected news sources
- **🔧 Sources**: Select from available English news sources  
- **💾 Saved Articles**: Bookmark articles for offline reading
- **📱 WebView Reader**: Read articles in-app with KevinnZou Compose WebView
- **🎨 Material 3 Design**: Modern UI with dynamic color theming
- **♿ Accessibility**: Full accessibility support with semantic roles
- **🏗️ Clean Architecture**: Multi-module MVVM with Hilt DI

## 🏛️ Architecture

```
app/                     # Navigation, theming, main activity
├─ feature/
│  ├─ headlines/        # Headlines list + WebView reader
│  ├─ sources/          # Sources selection
│  └─ saved/           # Saved articles management
└─ core/
   ├─ model/           # Domain models (Article, Source)  
   ├─ common/          # Result types, dispatchers, utilities
   ├─ network/         # NewsAPI service, DTOs, mappers
   ├─ database/        # Room database, DAOs, entities
   ├─ datastore/       # DataStore preferences
   ├─ data/           # Repository interfaces + implementations
   └─ ui/             # Reusable Compose components
```

**Dependency Flow**: `app` → `feature` → `core`

## 🛠️ Tech Stack

- **Language**: Kotlin 2.0.x
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM + Clean Architecture  
- **DI**: Hilt 2.51
- **Database**: Room 2.6.1
- **Preferences**: DataStore
- **Networking**: Retrofit + kotlinx.serialization
- **Images**: Coil Compose
- **WebView**: KevinnZou Compose WebView 0.33.3
- **Testing**: JUnit4, MockK, Turbine, Paparazzi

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

### 3. Build & Run
```bash
# Clone repository
git clone <repository-url>
cd NewsAppNow

# Build debug APK
./gradlew assembleDebug

# Run tests
./gradlew test

# Install debug APK
./gradlew installDebug
```

## 🧪 Testing

### Unit Tests
```bash
./gradlew test                    # All unit tests
./gradlew testDebugUnitTest      # Debug unit tests only
```

### UI Tests  
```bash
./gradlew connectedAndroidTest   # Instrumentation tests
```

### Screenshot Tests
```bash
./gradlew recordPaparazziDebug   # Record screenshots
./gradlew verifyPaparazziDebug   # Verify screenshots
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
3. **Read Articles**: Tap any article to open in WebView reader
4. **Save Articles**: Use bookmark icon to save for offline reading
5. **Manage Saved**: View and delete saved articles in Saved tab

## 🔧 Configuration

### Build Variants
- **Debug**: Development build with logging enabled
- **Release**: Production build with ProGuard optimization

### API Configuration
- **Base URL**: `https://newsapi.org/`
- **Rate Limits**: 1000 requests/day (free tier)
- **Language Filter**: English sources only
- **Page Size**: 10 articles per source

## 🎯 Key Features Implementation

### State Management
- **StateFlow**: Reactive state with `stateIn()` 
- **collectAsStateWithLifecycle**: Compose integration
- **Flow Combination**: Merge saved status with articles

### Data Flow
- **Repository Pattern**: Interface-based for testability
- **Client-side Merging**: Combine articles from multiple sources
- **Caching Strategy**: In-memory caching to reduce API calls
- **Offline Support**: Room database for saved articles

### Error Handling
- **Result Wrapper**: Consistent success/error/loading states
- **Graceful Degradation**: Fallbacks for network errors
- **User-Friendly Messages**: Clear error descriptions with retry options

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
- **Unit Tests**: ViewModels, Repositories, utilities
- **Integration Tests**: API layer with MockWebServer  
- **UI Tests**: Critical user flows with Compose Test
- **Screenshot Tests**: Visual regression with Paparazzi

## 🚧 Known Limitations

- **API Rate Limits**: 1000 requests/day with free NewsAPI tier
- **Source Limitation**: NewsAPI requires individual requests per source
- **No Offline HTML**: WebView requires internet for article content
- **Image Caching**: Basic caching, no advanced image optimization

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)  
5. Open Pull Request

### Development Setup
1. Follow setup instructions above
2. Run `./gradlew spotlessApply` before commits
3. Ensure all tests pass: `./gradlew test connectedAndroidTest`
4. Add tests for new features

## 📄 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [NewsAPI](https://newsapi.org/) for providing news data
- [KevinnZou](https://github.com/KevinnZou/compose-webview) for Compose WebView
- [Coil](https://coil-kt.github.io/coil/) for image loading
- [Material Design](https://m3.material.io/) for design system

---

Built with ❤️ using modern Android development practices