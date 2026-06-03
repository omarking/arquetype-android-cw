# Codeway Android Archetype

Arquetipo Android modular de Codeway, diseñado para crear proyectos escalables, mantenibles y con una vida útil de 5 a 10 años. Basado en las mejores prácticas recomendadas por Google y la comunidad Android.

## Stack Tecnológico

| Categoría | Tecnología | Versión |
|-----------|-----------|---------|
| Lenguaje | Kotlin | 2.1.0 |
| UI | Jetpack Compose + Material 3 | BOM 2024.12 |
| DI | Hilt (Dagger) | 2.53.1 |
| Base de datos local | Room | 2.6.1 |
| Networking | Retrofit + OkHttp + Moshi | 2.11 / 4.12 |
| Firebase | Firebase BoM | 33.7.0 |
| Async | Kotlin Coroutines + Flow | 1.9.0 |
| Navegación | Navigation Compose (Type-Safe) | 2.8.5 |
| Imágenes | Coil | 2.7.0 |
| Serialización | Kotlinx Serialization | 1.7.3 |
| Build System | Gradle KTS + Version Catalog | 8.9 |
| Min SDK | 26 (Android 8.0) | - |
| Target SDK | 35 (Android 15) | - |

## Arquitectura

```
┌─────────────────────────────────────────────────┐
│                    app                           │
│  (MainActivity, Navigation, Application)        │
├─────────────────────────────────────────────────┤
│              feature modules                     │
│  ┌──────┐ ┌──────┐ ┌────────────┐ ┌──────────┐ ┌──────────┐ │
│  │:auth │ │:home │ │:onboarding │ │:settings │ │:devtools │ │
│  └──────┘ └──────┘ └────────────┘ └──────────┘ └──────────┘ │
├─────────────────────────────────────────────────┤
│                core modules                      │
│  ┌─────────┐ ┌─────────┐ ┌──────┐ ┌────────┐ │
│  │:network │ │:database│ │ :ui  │ │:domain │ │
│  └─────────┘ └─────────┘ └──────┘ └────────┘ │
│  ┌──────────┐ ┌───────────┐ ┌─────────┐ ┌──────────┐ │
│  │ :logging │ │:analytics │ │:session │ │ :common  │ │
│  └──────────┘ └───────────┘ └─────────┘ └──────────┘ │
└─────────────────────────────────────────────────┘
```

### Capas de la Arquitectura (Clean Architecture)

1. **Presentation (feature modules)**: Compose UI + ViewModel + UiState
2. **Domain (core:domain)**: Use Cases + Models + Repository Interfaces
3. **Data (core:network + core:database)**: Repository Implementations + Data Sources

### Patrón por Feature

Cada feature module sigue esta estructura:
```
feature/<name>/
├── navigation/     → Rutas y graph de navegación
├── <Name>Screen.kt → Composable de la pantalla
├── <Name>ViewModel.kt → ViewModel con UiState y Events
└── components/     → Composables internos del feature (opcional)
```

## Patrones de Diseño

### MVVM + Unidirectional Data Flow (UDF)

```kotlin
// UiState: Inmutable, representa el estado de la UI
data class FeatureUiState(
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

// Events: Acciones del usuario
sealed interface FeatureEvent {
    data object Refresh : FeatureEvent
    data class ItemClicked(val id: String) : FeatureEvent
}

// ViewModel: Procesa eventos y emite estado
@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val useCase: GetItemsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeatureUiState())
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()
    
    fun onEvent(event: FeatureEvent) { ... }
}

// Screen: Observa estado y emite eventos
@Composable
fun FeatureScreen(viewModel: FeatureViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FeatureContent(uiState = uiState, onEvent = viewModel::onEvent)
}
```

### Repository Pattern

```kotlin
// Interfaz en domain
interface ItemRepository {
    fun getItems(): Flow<Result<List<Item>>>
    suspend fun refreshItems(): Result<Unit>
}

// Implementación en data - Single Source of Truth (Base de datos)
class ItemRepositoryImpl @Inject constructor(
    private val api: ItemApi,
    private val dao: ItemDao,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) : ItemRepository {
    
    override fun getItems(): Flow<Result<List<Item>>> = 
        dao.getAll()
            .map { entities -> entities.map { it.toDomain() } }
            .asResult()
}
```

### Use Cases

```kotlin
class GetItemsUseCase @Inject constructor(
    private val repository: ItemRepository
) : FlowUseCase<NoParams, List<Item>>() {
    
    override fun execute(params: NoParams): Flow<Result<List<Item>>> =
        repository.getItems()
}
```

## Inyección de Dependencias (Hilt)

Hilt se configura por capas con módulos específicos:

- **`DispatcherModule`**: Provee coroutine dispatchers inyectables
- **`NetworkModule`**: Provee Retrofit, OkHttp, Moshi
- **`DatabaseModule`**: Provee Room database y DAOs
- **Feature modules**: Proveen sus propios bindings (Repository implementations)

### Scopes

| Scope | Uso |
|-------|-----|
| `@Singleton` | Database, Retrofit, OkHttp |
| `@ViewModelScoped` | UseCases que viven con el ViewModel |
| `@ActivityScoped` | Raro, solo si es necesario |

## Navegación Type-Safe

Se usa Navigation Compose con rutas serializables:

```kotlin
@Serializable
object HomeRoute

@Serializable
data class DetailRoute(val id: String)

// En el NavGraphBuilder
composable<HomeRoute> { HomeScreen(...) }
composable<DetailRoute> { backStackEntry ->
    val route = backStackEntry.toRoute<DetailRoute>()
    DetailScreen(id = route.id)
}
```

## Firebase Integration

El proyecto incluye soporte para:
- **Firebase Auth**: Autenticación de usuarios
- **Firebase Firestore**: Base de datos en la nube
- **Firebase Messaging**: Push notifications
- **Firebase Crashlytics**: Reporte de crashes
- **Firebase Remote Config**: Configuración remota
- **Firebase Analytics**: Analíticas

> ⚠️ Requiere agregar `google-services.json` en `/app/` (no se commitea al repo).

## Base de Datos Local (Room)

- TypeConverters para tipos complejos
- Migrations strategy con `fallbackToDestructiveMigration()` para desarrollo
- DAOs con Flow para observar cambios reactivamente
- Export schema para versionamiento

## Manejo de Errores

El sistema unificado `Result<T>` + `AppException` garantiza:
- Errores tipados y predecibles
- Mapping automático de excepciones HTTP
- Propagación limpia desde data → domain → presentation

## Cómo Crear un Nuevo Feature

1. Crear módulo `feature:<name>` con su `build.gradle.kts`
2. Agregar al `settings.gradle.kts`
3. Crear:
   - `navigation/<Name>Navigation.kt`
   - `<Name>UiState` + `<Name>Event`
   - `<Name>ViewModel`
   - `<Name>Screen`
4. Registrar en `CodewayNavHost`
5. Conectar UseCases del domain layer

## Cómo Agregar una Nueva Entidad (End-to-End)

1. **Domain**: Crear modelo + interfaz del repository
2. **Database**: Crear Entity + Dao
3. **Network**: Crear DTO + ApiService endpoint
4. **Data**: Implementar Repository con mappers
5. **Domain**: Crear UseCase
6. **Feature**: Crear ViewModel + Screen

## Testing

| Capa | Framework | Qué testear |
|------|-----------|-------------|
| ViewModel | JUnit + MockK + Turbine | Lógica de estado |
| UseCase | JUnit + MockK | Transformaciones |
| Repository | JUnit + MockK | Coordinación sources |
| Compose UI | Compose Test | Interacciones |

```bash
# Ejecutar todos los tests
./scripts/run_tests.sh

# Solo un módulo
./scripts/run_tests.sh --module feature:home

# Solo lint
./scripts/run_tests.sh --lint-only

# Check completo (lint + tests + build)
./scripts/check_code.sh
```

Ver [docs/TESTING.md](docs/TESTING.md) para guía completa de testing.

## Ambientes

| Flavor | Package ID | API | Distribución |
|--------|-----------|-----|-------------|
| `dev` | `*.dev` | api-dev.example.com | Firebase App Distribution |
| `prod` | (sin sufijo) | api.example.com | Google Play Internal |

## CI/CD

| Acción | Trigger | Destino |
|--------|---------|---------|
| Build + Test | PR/Push a develop/main | Validación |
| Deploy DEV | Push a `develop` | Firebase App Distribution (APK) |
| Release PROD | Tag `v*` | Google Play Internal Track (AAB) |

Ver [docs/CI_CD.md](docs/CI_CD.md) para configuración completa.

## Scripts (Sin Android Studio)

```bash
./scripts/build_dev.sh          # APK Dev Debug
./scripts/build_dev.sh release  # APK Dev Release (firmado)
./scripts/build_prod.sh         # AAB Prod Release (requiere keystore)
./scripts/run_tests.sh          # Unit tests
./scripts/check_code.sh         # Verificación completa
./scripts/customize_project.sh  # Personalizar para nuevo proyecto
```

## Requisitos para Empezar

1. Android Studio Ladybug (2024.2.x) o superior
2. JDK 17
3. Agregar `google-services.json` de Firebase en `app/`
4. Crear `local.properties` con SDK path

## Estructura de Archivos

```
arquitype-android/
├── .github/workflows/            → CI/CD pipelines
│   ├── build.yml                 → Lint + Tests en PR
│   ├── deploy-dev.yml            → Deploy DEV → Firebase Distribution
│   └── release.yml               → Release PROD → Google Play
├── .kiro/agents/                 → Agentes Kiro customizados
│   └── mvp-builder.md           → Agente para generar features desde HU
├── app/                          → Módulo principal
│   ├── src/main/java/.../
│   │   ├── CodewayApp.kt        → Application class
│   │   ├── MainActivity.kt      → Single Activity
│   │   └── navigation/          → NavHost central
│   └── src/main/res/            → Recursos
├── core/
│   ├── common/                   → Result, Exceptions, Extensions, TestRules
│   ├── logging/                  → AppLogger, Interceptors, CrashTree
│   ├── analytics/                → AnalyticsTracker, FirebaseAnalyticsTracker
│   ├── session/                  → SessionManager, Firebase Auth + DataStore
│   ├── network/                  → Retrofit, Interceptors, DI
│   ├── database/                 → Room, Entities, DAOs, DI
│   ├── domain/                   → UseCases, Models, Repositories
│   └── ui/                       → Theme, Components, Strings (ES/EN)
├── feature/
│   ├── auth/                     → Login/Register + Tests
│   ├── home/                     → Pantalla principal + Tests
│   ├── onboarding/               → Flujo de bienvenida / primer uso
│   ├── settings/                 → Configuración + Idioma + DevMode access
│   └── devtools/                 → Modo Desarrollador (API/Crash/Notif logs)
├── scripts/
│   ├── build_dev.sh              → Compilar APK dev
│   ├── build_prod.sh            → Compilar AAB prod
│   ├── run_tests.sh             → Ejecutar tests
│   ├── check_code.sh            → Verificación completa
│   └── customize_project.sh    → Personalizar para nuevo proyecto
├── docs/
│   ├── ARCHITECTURE.md          → Arquitectura detallada
│   ├── CI_CD.md                 → Guía de CI/CD y deploy
│   ├── COMPOSE_GUIDELINES.md   → Guía de Compose
│   ├── CUSTOMIZATION.md        → Personalización del arquetipo
│   ├── DEPENDENCY_INJECTION.md → Guía de Hilt/DI
│   ├── INTERNATIONALIZATION.md → Multilingüe (ES/EN)
│   ├── LOGGING_DEVTOOLS.md     → Sistema de logging y DevTools
│   ├── MVP_WORKFLOW.md          → Flujo para entregar MVPs rápido
│   └── TESTING.md              → Estrategia y guía de testing
├── whatsnew/                     → Release notes para Google Play
├── gradle/
│   └── libs.versions.toml       → Version Catalog centralizado
├── build.gradle.kts             → Build raíz
└── settings.gradle.kts          → Módulos del proyecto
```

## Principios de Diseño

- **Single Source of Truth**: La base de datos local es la fuente de verdad
- **Separation of Concerns**: Cada capa tiene una responsabilidad clara
- **Dependency Inversion**: Las capas superiores no conocen las inferiores
- **Offline-First**: Los datos se cachean localmente
- **Reactive Streams**: Flow para observar cambios en tiempo real
- **Immutable State**: UiState es inmutable, se crea uno nuevo en cada cambio
- **Composition over Inheritance**: Composables y funciones de extensión

## Licencia

Propiedad de Codeway. Uso interno exclusivo.
