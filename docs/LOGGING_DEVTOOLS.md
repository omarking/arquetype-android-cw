# Logging & DevTools - Codeway

## Visión General

El sistema de logging tiene dos funciones:
1. **Logging estándar** vía Timber (consola/Logcat)
2. **Logging in-app** vía `AppLogger` (visible en el Modo Desarrollador)

Esto permite que testers y desarrolladores vean logs de API, notificaciones y crashes directamente desde la app instalada, sin necesidad de conectar un computador.

## Arquitectura

```
┌─────────────────────────────────────────────────┐
│  feature:devtools (UI)                           │
│  Pantalla con tabs: API | Notif | Crashes | Gen │
└────────────────────┬────────────────────────────┘
                     │ observa Flow<List<LogEntry>>
┌────────────────────▼────────────────────────────┐
│  core:logging                                    │
│  AppLogger (Singleton)                           │
│  - Almacena hasta 500 entries en memoria        │
│  - Expone Flow para observación reactiva        │
│  - Métodos tipados por categoría                │
├─────────────────────────────────────────────────┤
│  LoggingNetworkInterceptor                       │
│  - Intercepta TODOS los requests HTTP           │
│  - Log automático: método, URL, status, tiempo  │
├─────────────────────────────────────────────────┤
│  CrashReportingTree                              │
│  - Timber Tree custom                           │
│  - Captura warnings y errors automáticamente    │
└─────────────────────────────────────────────────┘
```

## core:logging - API

### AppLogger

```kotlin
@Singleton
class AppLogger @Inject constructor() {
    // API calls
    fun api(tag: String, message: String, details: String? = null)
    fun apiError(tag: String, message: String, details: String? = null)
    
    // Push notifications
    fun notification(tag: String, message: String, details: String? = null)
    
    // Crashes/Errors
    fun crash(tag: String, message: String, throwable: Throwable? = null)
    
    // Database
    fun database(tag: String, message: String, details: String? = null)
    
    // Auth events
    fun auth(tag: String, message: String, details: String? = null)
    
    // Navigation
    fun navigation(tag: String, message: String)
    
    // General purpose
    fun d(tag: String, message: String, details: String? = null) // debug
    fun i(tag: String, message: String, details: String? = null) // info
    fun w(tag: String, message: String, details: String? = null) // warning
    fun e(tag: String, message: String, throwable: Throwable? = null) // error
    
    // Query
    fun getLogsByCategory(category: LogCategory): Flow<List<LogEntry>>
    fun getApiLogs(): Flow<List<LogEntry>>
    fun getNotificationLogs(): Flow<List<LogEntry>>
    fun getCrashLogs(): Flow<List<LogEntry>>
    
    // Management
    fun clearLogs()
    fun clearLogsByCategory(category: LogCategory)
    fun exportLogs(): String
}
```

### LogEntry

```kotlin
data class LogEntry(
    val id: Long,
    val timestamp: Long,
    val category: LogCategory,  // API, NOTIFICATION, CRASH, GENERAL, DATABASE, AUTH, NAVIGATION
    val level: LogLevel,        // DEBUG, INFO, WARNING, ERROR
    val tag: String,
    val message: String,
    val details: String?        // Body, stack trace, etc.
)
```

## Integración Automática

### HTTP Requests (automático)

El `LoggingNetworkInterceptor` está conectado al OkHttpClient. Todas las llamadas HTTP se loguean automáticamente:

```
→ GET https://api.example.com/users
← 200 GET /users (145ms)
  Status: 200
  Duration: 145ms
  Body: [{"id":"1","name":"John"}...]
```

### Crashes/Warnings (automático)

El `CrashReportingTree` se planta en el Application. Cualquier `Timber.e()` o `Timber.w()` aparece automáticamente en la pestaña de Crashes.

### Logs manuales (por feature)

Inyectar `AppLogger` donde se necesite:

```kotlin
class OrderRepositoryImpl @Inject constructor(
    private val appLogger: AppLogger
) {
    fun fetchOrders() {
        appLogger.api("OrderRepo", "Fetching orders...")
        // ...
        appLogger.api("OrderRepo", "Loaded ${orders.size} orders")
    }
}
```

## Modo Desarrollador (DevTools)

### Cómo activar

1. Ir a **Configuración**
2. Tocar la **versión de la app** 7 veces
3. Aparece la opción "Modo Desarrollador"
4. Tocar para entrar

### Tabs disponibles

| Tab | Contenido | Fuente |
|-----|-----------|--------|
| API | Requests HTTP (método, URL, status, tiempo, body) | `LoggingNetworkInterceptor` |
| Notif. | Push notifications recibidas | Manual vía `appLogger.notification()` |
| Crashes | Errores y warnings capturados | `CrashReportingTree` + manual |
| General | DB, Auth, Navigation, y otros | Manual vía `appLogger.d/i/w/e()` |

### Funcionalidades

- **Ver logs en tiempo real** (LiveData/Flow reactivo)
- **Limpiar logs** por categoría o todos
- **Exportar logs** como texto plano (compartir por email, etc.)
- **Info del ambiente**: Environment, Base URL, versión, info del dispositivo
- Los logs más recientes aparecen primero
- Máximo 500 entries (los antiguos se descartan)

## Dónde Agregar Logging en Nuevos Features

| Dónde | Qué loguear | Método |
|-------|------------|--------|
| Repository (API call) | Request iniciado, respuesta, error | `appLogger.api()` / `apiError()` |
| Repository (DB) | Inserción, lectura, borrado | `appLogger.database()` |
| Auth flow | Login, logout, token refresh | `appLogger.auth()` |
| FCM Service | Notificación recibida | `appLogger.notification()` |
| Error handlers | Excepciones no esperadas | `appLogger.crash()` |

## Seguridad

- Los logs **solo se almacenan en memoria** (no en disco)
- Al cerrar la app, los logs se pierden
- El modo desarrollador requiere 7 toques para activarse
- En producción, el `LoggingNetworkInterceptor` sigue activo pero solo es visible para testers/devs que activen DevTools
- **NUNCA** loguear tokens, passwords, o datos sensibles del usuario
- El body de respuestas se trunca a 500 caracteres

## Consideraciones para Producción

En builds de producción:
- El `DebugTree` de Timber NO se planta (no hay logs en Logcat)
- El `CrashReportingTree` SÍ se planta (captura crashes en memoria)
- El `LoggingNetworkInterceptor` SÍ se ejecuta (para debugging vía DevTools)
- Firebase Crashlytics maneja el reporte externo de crashes
- DevTools es accesible solo si el usuario activa el modo desarrollador
