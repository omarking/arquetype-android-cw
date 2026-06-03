# Arquitectura - Codeway Android Archetype

## Visión General

Este arquetipo implementa **Clean Architecture** con **MVVM** como patrón de presentación, siguiendo las guías oficiales de Android (developer.android.com/topic/architecture).

La arquitectura está diseñada para:
- Mantenibilidad a largo plazo (5-10 años)
- Testabilidad en cada capa
- Escalabilidad modular
- Reutilización entre proyectos Codeway

## Diagrama de Dependencias

```
app → feature:* → core:domain    → core:common
                → core:ui        → core:common
                → core:analytics → core:common
                → core:session   → core:common
      
app → core:network   → core:common
    → core:database  → core:common
    → core:logging   → core:common
    → core:analytics → core:common
    → core:session   → core:common
```

### Reglas de Dependencia (Dependency Rule)

1. `core:common` no depende de ningún otro módulo
2. `core:domain` solo depende de `core:common`
3. `core:ui` solo depende de `core:common`
4. `core:network` depende de `core:common`
5. `core:database` depende de `core:common`
6. `core:logging` depende de `core:common` + OkHttp
7. `core:analytics` depende de `core:common` + Firebase Analytics
8. `core:session` depende de `core:common` + Firebase Auth + DataStore
9. `feature:*` depende de `core:domain`, `core:ui`, `core:common` (+ `core:analytics`, `core:session` según necesidad)
10. `feature:devtools` depende de `core:logging`, `core:ui`, `core:common`
11. `app` depende de todos los módulos

## Flujo de Datos

```
┌────────────────────────────────────────────────────┐
│  UI (Compose)                                       │
│  observa StateFlow<UiState>                        │
│  emite Events                                       │
└─────────────┬──────────────────────────────────────┘
              │ Events ↓          ↑ UiState
┌─────────────▼──────────────────────────────────────┐
│  ViewModel                                          │
│  procesa Events → ejecuta UseCases → emite State   │
└─────────────┬──────────────────────────────────────┘
              │ invoke()
┌─────────────▼──────────────────────────────────────┐
│  UseCase (Domain Layer)                             │
│  orquesta lógica de negocio                        │
└─────────────┬──────────────────────────────────────┘
              │ repository methods
┌─────────────▼──────────────────────────────────────┐
│  Repository (Data Layer)                            │
│  coordina fuentes de datos                         │
├────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌──────────────┐  ┌──────────┐ │
│  │ Remote API  │  │ Local DB     │  │ Firebase │ │
│  │ (Retrofit)  │  │ (Room)       │  │          │ │
│  └─────────────┘  └──────────────┘  └──────────┘ │
└────────────────────────────────────────────────────┘
```

## Módulos en Detalle

### core:common

Contiene utilidades compartidas por todos los módulos:
- `Result<T>`: Sealed class para manejar Success/Error/Loading
- `AppException`: Jerarquía de excepciones del dominio
- `DispatcherModule`: Dispatchers inyectables para testing
- Extensions de Flow y Throwable

### core:domain

Capa de dominio pura (sin dependencias Android):
- **Models**: Data classes del dominio (entidades de negocio)
- **Repository Interfaces**: Contratos que implementa la capa data
- **UseCases**: Operaciones de negocio encapsuladas

### core:network

Capa de red:
- Configuración de Retrofit + OkHttp
- Interceptors (Auth, Connectivity)
- TokenProvider interface
- `safeApiCall()` utility

### core:database

Capa de persistencia local:
- Room Database configuration
- Entities (tablas)
- DAOs (queries)
- TypeConverters
- DatabaseModule (DI)

### core:ui

Design System y componentes reutilizables:
- **Theme**: Colores, tipografía, shapes (Material 3)
- **Components**: Botones, TextFields, TopBar, estados (Loading, Error, Empty)
- No contiene lógica de negocio

### core:logging

Sistema centralizado de logging:
- `AppLogger`: Interfaz unificada para logs (debug, info, warn, error)
- `LoggingInterceptor`: Interceptor OkHttp para registrar requests/responses
- `CrashTree`: Timber Tree que reporta a Crashlytics
- Depende de `core:common` + OkHttp

### core:analytics

Tracking de eventos y analíticas:
- `AnalyticsTracker`: Interfaz abstracta para tracking
- `FirebaseAnalyticsTracker`: Implementación con Firebase Analytics
- `AnalyticsEvents`: Catálogo de eventos tipados
- Depende de `core:common` + Firebase Analytics

### core:session

Gestión de sesión del usuario:
- Manejo de estado de autenticación (Firebase Auth)
- Persistencia de sesión con DataStore
- Provee el estado de login a otros módulos
- Depende de `core:common` + Firebase Auth + DataStore

### feature:*

Módulos de funcionalidad:
- Cada feature es independiente y autocontenido
- Contiene: Screen, ViewModel, Navigation, componentes locales
- Depende de core:domain para lógica y core:ui para presentación

## Convenciones de Código

### Naming

| Tipo | Convención | Ejemplo |
|------|-----------|---------|
| Screen | `<Feature>Screen` | `HomeScreen` |
| ViewModel | `<Feature>ViewModel` | `HomeViewModel` |
| UiState | `<Feature>UiState` | `HomeUiState` |
| Event | `<Feature>Event` | `HomeEvent` |
| UseCase | `<Acción><Entidad>UseCase` | `GetUsersUseCase` |
| Repository | `<Entidad>Repository` | `UserRepository` |
| Entity (Room) | `<Nombre>Entity` | `UserEntity` |
| DTO (Network) | `<Nombre>Dto` | `UserDto` |
| Mapper | Extension functions | `UserDto.toDomain()` |

### Composables

- Screens: Stateful (con ViewModel) + Stateless (preview-friendly)
- Pasar callbacks, no ViewModels, a composables internos
- Usar `collectAsStateWithLifecycle()` para observar StateFlow

### StateFlow vs SharedFlow

- `StateFlow` para estado de UI (siempre tiene valor)
- `SharedFlow` para eventos one-shot (navegación, snackbar)

## Estrategia Offline-First

```
1. UI solicita datos
2. Repository emite datos de Room (inmediato)
3. Repository hace fetch al API en background
4. Si éxito: actualiza Room → UI se actualiza automáticamente via Flow
5. Si error: UI mantiene datos cached + muestra indicador de error
```

## Migración y Evolución

### Agregar nuevo módulo feature
1. Crear directorio `feature/<name>/`
2. Copiar `build.gradle.kts` de un feature existente
3. Ajustar namespace
4. Agregar a `settings.gradle.kts`
5. Agregar dependency en `app/build.gradle.kts`

### Actualizar dependencias
1. Modificar versiones en `gradle/libs.versions.toml`
2. Verificar compatibilidad (Kotlin ↔ Compose compiler)
3. Ejecutar tests
4. Build release con ProGuard para verificar

### Escalar a multi-módulo data
Si el proyecto crece significativamente, se puede separar:
- `data:network` → DTOs + API services
- `data:local` → Entities + DAOs
- `data:repository` → Implementations + Mappers
