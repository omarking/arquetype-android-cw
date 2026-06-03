# Internacionalización (i18n) - Codeway

## Idiomas Soportados

| Idioma | Código | Archivo | Estado |
|--------|--------|---------|--------|
| Español | `es` | `values/strings.xml` | Base (default) |
| Inglés | `en` | `values-en/strings.xml` | Traducido |

## Estructura de Archivos

```
core/ui/src/main/res/
├── values/
│   └── strings.xml          → Español (idioma por defecto)
├── values-en/
│   └── strings.xml          → English
├── values-pt/               → (futuro) Português
│   └── strings.xml
└── values-fr/               → (futuro) Français
    └── strings.xml
```

## Convenciones de Naming

```
<feature>_<contexto>_<descripción>
```

### Ejemplos:
```xml
<!-- Común -->
<string name="common_retry">Reintentar</string>
<string name="common_error_network">Sin conexión a internet</string>

<!-- Feature específico -->
<string name="orders_list_title">Mis Pedidos</string>
<string name="orders_empty_description">No tienes pedidos aún</string>
<string name="orders_detail_status_pending">Pendiente</string>

<!-- Con parámetros -->
<string name="orders_count">%1$d pedidos</string>
<string name="profile_greeting">Hola, %1$s</string>
```

## Uso en Compose

```kotlin
// String simple
Text(text = stringResource(R.string.common_retry))

// String con parámetros
Text(text = stringResource(R.string.orders_count, ordersList.size))

// En contentDescription
Icon(
    imageVector = Icons.Default.Settings,
    contentDescription = stringResource(R.string.settings_title)
)
```

## Agregar un Nuevo Idioma

1. Crear directorio `core/ui/src/main/res/values-<code>/`
2. Copiar `strings.xml` del idioma base (español)
3. Traducir todos los valores
4. El sistema Android selecciona automáticamente según el idioma del dispositivo

## Cambio de Idioma In-App

El arquetipo incluye un selector de idioma en Settings que permite al usuario elegir:
- **Sistema**: Usa el idioma del dispositivo
- **Español**: Fuerza español
- **English**: Fuerza inglés

### Implementación

Para aplicar el cambio programáticamente, usar `AppCompatDelegate`:

```kotlin
fun setAppLocale(context: Context, languageCode: String?) {
    val localeList = if (languageCode != null) {
        LocaleListCompat.forLanguageTags(languageCode)
    } else {
        LocaleListCompat.getEmptyLocaleList() // System default
    }
    AppCompatDelegate.setApplicationLocales(localeList)
}
```

> Nota: Requiere `android:localeConfig` en el manifest para Android 13+ (per-app language preferences).

## Reglas para Desarrolladores

1. **NUNCA** usar strings hardcoded en composables o ViewModels
2. **SIEMPRE** crear la entrada en ambos archivos (ES + EN)
3. Los textos de error del dominio (`AppException`) se mapean a string resources en la capa de presentación
4. Los nombres de secciones, botones, labels, placeholders, mensajes de error → todos van en strings.xml
5. Los textos de BuildConfig (como environment names) son la excepción (no se traducen)

## Plurales

Para cantidades variables, usar `plurals`:

```xml
<plurals name="orders_items_count">
    <item quantity="one">%1$d artículo</item>
    <item quantity="other">%1$d artículos</item>
</plurals>
```

```kotlin
val text = pluralStringResource(R.plurals.orders_items_count, count, count)
```

## Checklist al Agregar Feature

- [ ] Identificar todos los textos visibles al usuario
- [ ] Crear entries en `values/strings.xml` (español)
- [ ] Crear entries en `values-en/strings.xml` (inglés)
- [ ] Usar `stringResource()` en todos los composables
- [ ] Verificar con ambos idiomas en el emulador
