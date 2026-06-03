# Guía de Jetpack Compose - Codeway

## Principios Fundamentales

1. **Composables Stateless**: Separar la UI de la lógica
2. **State Hoisting**: El estado se eleva al caller más cercano que lo necesita
3. **Unidirectional Data Flow**: Estado baja, eventos suben
4. **Recomposition-safe**: No ejecutar side effects en la composición

## Patrón Screen: Stateful + Stateless

```kotlin
// Stateful - Conecta con ViewModel (no se puede previsualizar)
@Composable
fun FeatureScreen(
    onNavigate: () -> Unit,
    viewModel: FeatureViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    FeatureContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onNavigate = onNavigate
    )
}

// Stateless - Recibe todo por parámetros (previsualizable)
@Composable
fun FeatureContent(
    uiState: FeatureUiState,
    onEvent: (FeatureEvent) -> Unit,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier
) {
    // UI pura aquí
}

// Preview
@Preview
@Composable
private fun FeatureContentPreview() {
    CodewayTheme {
        FeatureContent(
            uiState = FeatureUiState(items = sampleItems),
            onEvent = {},
            onNavigate = {}
        )
    }
}
```

## Side Effects

| Effect | Cuándo usarlo |
|--------|--------------|
| `LaunchedEffect(key)` | Ejecutar suspending function cuando key cambia |
| `DisposableEffect(key)` | Registrar/desregistrar callbacks |
| `SideEffect` | Código no-compose que corre en cada recomposición |
| `rememberCoroutineScope()` | Lanzar coroutines desde callbacks |

### Ejemplo: Navegación one-shot
```kotlin
LaunchedEffect(uiState.navigateToDetail) {
    uiState.navigateToDetail?.let { id ->
        onNavigateToDetail(id)
        viewModel.onEvent(NavigationHandled)
    }
}
```

## Manejo de Estado en ViewModel

```kotlin
// UiState inmutable
data class UiState(
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

// En ViewModel - update atómico
_uiState.update { currentState ->
    currentState.copy(isLoading = true)
}
```

## Componentes Reutilizables (core:ui)

### Reglas para crear un componente reutilizable:
1. **Stateless**: No tiene estado interno (o mínimo con `remember`)
2. **Configurable**: Acepta `Modifier` como parámetro
3. **Material 3**: Usa tokens del theme, no colores hardcoded
4. **Accesible**: Incluye `contentDescription` donde aplique

### Componentes incluidos:
- `CodewayTopBar` - AppBar con navegación y acciones
- `CodewayButton` / `CodewayOutlinedButton` - Botones del design system
- `CodewayTextField` - Campo de texto con validación
- `LoadingIndicator` - Indicador de carga fullscreen
- `ErrorScreen` - Pantalla de error con retry
- `EmptyState` - Estado vacío para listas

## Performance

### Keys en LazyColumn
```kotlin
LazyColumn {
    items(items = list, key = { it.id }) { item ->
        ItemCard(item)
    }
}
```

### Stability
- Usar `@Stable` o `@Immutable` en clases que Compose no puede inferir
- Preferir `List` inmutable sobre `MutableList`
- Evitar lambdas que capturan variables inestables

### derivedStateOf
```kotlin
val showButton by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 0 }
}
```

## Theming

### Acceder a tokens del tema
```kotlin
MaterialTheme.colorScheme.primary
MaterialTheme.typography.bodyLarge
MaterialTheme.shapes.medium
```

### Dynamic Color (Android 12+)
El tema soporta Material You automáticamente. En dispositivos < Android 12, usa la paleta definida en `Color.kt`.

## Navegación con Compose

### Definir rutas
```kotlin
@Serializable
object ListRoute

@Serializable
data class DetailRoute(val id: String)
```

### Navegar
```kotlin
navController.navigate(DetailRoute(id = "123"))
```

### Deep links
```kotlin
composable<DetailRoute>(
    deepLinks = listOf(navDeepLink { uriPattern = "codeway://detail/{id}" })
) { ... }
```
