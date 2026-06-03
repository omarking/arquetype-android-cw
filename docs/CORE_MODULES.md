# Módulos Core Adicionales

## core:analytics — Tracking de Eventos

### ¿Por qué?
Toda startup necesita medir engagement, conversiones y retención desde el día 1.
La abstracción permite empezar con Firebase Analytics (gratis) y migrar a Mixpanel/Amplitude cuando escale.

### Uso

```kotlin
@HiltViewModel
class OrderViewModel @Inject constructor(
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    fun onOrderPlaced(orderId: String, total: Double) {
        analyticsTracker.trackConversion(
            AnalyticsEvents.BUSINESS_ORDER_PLACED,
            value = total,
            currency = "USD"
        )
    }

    fun onScreenViewed() {
        analyticsTracker.trackScreen("OrderList")
    }
}
```

### Eventos predefinidos

Se encuentran en `AnalyticsEvents.kt`. Agregar nuevos siguiendo la convención:
```
<category>_<action>_<target>
```

### Cambiar provider

Para migrar a otro analytics (ej: Mixpanel):
1. Crear `MixpanelAnalyticsTracker` implementando `AnalyticsTracker`
2. Cambiar el `@Binds` en `AnalyticsBindingModule`
3. Cero cambios en features

---

## core:session — Manejo de Sesión y Conectividad

### SessionManager

Fuente única de verdad para el estado de autenticación:

```kotlin
@Composable
fun AppRoot(sessionManager: SessionManager) {
    val sessionState by sessionManager.sessionState.collectAsStateWithLifecycle()
    
    when (sessionState) {
        is SessionState.Loading -> SplashScreen()
        is SessionState.Unauthenticated -> LoginScreen()
        is SessionState.Authenticated -> HomeScreen()
    }
}
```

### ConnectivityMonitor

Observa el estado de red reactivamente:

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    val isOnline = connectivityMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
}
```

En el composable:
```kotlin
Column {
    OfflineBanner(isOffline = !uiState.isOnline)
    // ... content
}
```

### First Launch / Onboarding

```kotlin
// En MainActivity o AppRoot
val isFirstLaunch by sessionManager.isFirstLaunch.collectAsStateWithLifecycle(true)

val startDestination = if (isFirstLaunch) OnboardingRoute else HomeRoute
CodewayNavHost(startDestination = startDestination)
```

---

## feature:onboarding — Pantalla de Bienvenida

Pantalla tipo walkthrough con pager horizontal:
- 3 páginas configurables (título + descripción + ilustración)
- Indicadores de página animados
- Botones "Siguiente" y "Saltar"
- Tracking automático de analytics (started, page_viewed, completed, skipped)
- Una vez completado, no vuelve a mostrarse (persistido en DataStore)

Para personalizar las páginas, editar los strings:
- `onboarding_page1_title`, `onboarding_page1_description`
- `onboarding_page2_title`, `onboarding_page2_description`
- `onboarding_page3_title`, `onboarding_page3_description`

---

## Componentes UI Adicionales

### OfflineBanner
Banner rojo animado que aparece cuando no hay internet. Se oculta automáticamente al reconectar.

### ShimmerLoading
Efecto shimmer para placeholders durante carga:
- `ShimmerListItem()` — Item de lista con avatar + texto
- `ShimmerLoadingList(itemCount = 6)` — Lista completa de placeholders
- `ShimmerBlock(height = 200.dp)` — Bloque para imágenes/cards
- `Modifier.shimmerEffect()` — Modifier reutilizable

### CodewayDialog
Diálogos estandarizados:
- `CodewayConfirmDialog()` — Para acciones destructivas (con isDestructive para color rojo)
- `CodewayInfoDialog()` — Para mostrar información

---

## Push Notifications (FCM)

Servicio base configurado en `CodewayMessagingService`:
- Recibe y muestra notificaciones automáticamente
- Soporta **deep linking** via payload `"route"` (se pasa a la Activity)
- Loguea todas las notificaciones en AppLogger (visible en DevTools)
- Token refresh se loguea automáticamente
- Canal de notificaciones creado para Android 8+

### Payload esperado para deep link:
```json
{
  "notification": {
    "title": "¡Tu pedido fue enviado!",
    "body": "Track #12345"
  },
  "data": {
    "route": "order_detail/12345"
  }
}
```

### Registrar el servicio (ya está en el manifest implícitamente via Hilt):
Agregar al `AndroidManifest.xml`:
```xml
<service
    android:name=".notification.CodewayMessagingService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>
```
