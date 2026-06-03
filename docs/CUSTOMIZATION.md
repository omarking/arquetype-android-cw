# Personalización del Arquetipo

## Inicio Rápido

Para crear un nuevo proyecto a partir del arquetipo:

```bash
# 1. Clonar el arquetipo
git clone <repo-url> mi-nuevo-proyecto
cd mi-nuevo-proyecto

# 2. Eliminar historial git y comenzar fresco
rm -rf .git
git init

# 3. Ejecutar script de personalización
./scripts/customize_project.sh \
  --package "com.cliente.delivery" \
  --name "Mi Delivery App" \
  --module-prefix "delivery"

# 4. Agregar google-services.json
cp ~/path/to/google-services.json app/

# 5. Verificar que compila
./gradlew assembleDebug
```

## Qué Cambia el Script

| Elemento | Antes | Después (ejemplo) |
|----------|-------|-------------------|
| Application ID | `com.codeway.archetype` | `com.cliente.delivery` |
| Core namespace | `com.codeway.core.*` | `com.cliente.core.*` |
| Feature namespace | `com.codeway.feature.*` | `com.cliente.feature.*` |
| App Name | "Codeway Archetype" | "Mi Delivery App" |
| Class prefix | `Codeway*` | `Delivery*` |
| Theme | `CodewayTheme` | `DeliveryTheme` |
| Database | `CodewayDatabase` | `DeliveryDatabase` |
| NavHost | `CodewayNavHost` | `DeliveryNavHost` |

## Personalización Manual

### Cambiar Package ID sin script

1. **`app/build.gradle.kts`**: Cambiar `applicationId` y `namespace`
2. **Cada módulo `build.gradle.kts`**: Cambiar `namespace`
3. **Directorios**: Mover archivos `.kt` al nuevo path
4. **Imports**: Find & Replace en todos los `.kt`
5. **AndroidManifest.xml**: Actualizar package references

### Cambiar Colores del Tema

Editar `core/ui/src/main/java/.../theme/Color.kt`:

```kotlin
// Primary - Color principal de la marca
val Primary = Color(0xFF1E88E5)       // ← Cambiar aquí
val PrimaryDark = Color(0xFF1565C0)
val PrimaryLight = Color(0xFF42A5F5)

// Secondary - Color de acento
val Secondary = Color(0xFF26A69A)     // ← Cambiar aquí
```

### Cambiar Tipografía

Para usar una font custom (Google Fonts):

1. Descargar la font y colocarla en `core/ui/src/main/res/font/`
2. Editar `core/ui/.../theme/Type.kt`:

```kotlin
val CustomFont = FontFamily(
    Font(R.font.custom_regular, FontWeight.Normal),
    Font(R.font.custom_medium, FontWeight.Medium),
    Font(R.font.custom_bold, FontWeight.Bold),
)

// Reemplazar FontFamily.Default por CustomFont
```

### Cambiar URL Base del API

En `app/build.gradle.kts`:
```kotlin
buildTypes {
    debug {
        buildConfigField("String", "BASE_URL", "\"https://api-dev.micliente.com/v1/\"")
    }
    release {
        buildConfigField("String", "BASE_URL", "\"https://api.micliente.com/v1/\"")
    }
}
```

### Agregar Flavors (si necesitas múltiples ambientes)

```kotlin
// app/build.gradle.kts
flavorDimensions += "environment"
productFlavors {
    create("staging") {
        dimension = "environment"
        applicationIdSuffix = ".staging"
        buildConfigField("String", "BASE_URL", "\"https://staging-api.com/\"")
    }
    create("production") {
        dimension = "environment"
        buildConfigField("String", "BASE_URL", "\"https://api.com/\"")
    }
}
```

## Checklist para Nuevo Proyecto

- [ ] Ejecutar script de personalización
- [ ] Agregar `google-services.json`
- [ ] Verificar que google-services.json tiene AMBOS package names (base + `.dev`) cuando se usan flavors
- [ ] Personalizar colores en `Color.kt`
- [ ] Actualizar icono de la app (`mipmap`)
- [ ] Configurar `BASE_URL` para debug y release
- [ ] Crear keystore de firma
- [ ] Configurar secrets en GitHub
- [ ] Verificar compilación: `./gradlew assembleDebug`
- [ ] Crear primera release manual en Google Play Console
- [ ] Configurar Firebase en la consola
- [ ] Actualizar `README.md` con info del proyecto

## Configuración del TokenProvider

Cuando implementes autenticación real, crea la implementación:

```kotlin
// En feature:auth o en un módulo :data
@Singleton
class TokenProviderImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : TokenProvider {
    
    override fun getToken(): String? {
        // Leer de DataStore o de Firebase Auth currentUser.getIdToken()
        return runBlocking {
            dataStore.data.first()[TOKEN_KEY]
        }
    }
    
    override fun refreshToken(): String? = null
    override fun clearToken() { /* Clear DataStore */ }
}

// Binding en un Module
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataModule {
    @Binds
    @Singleton
    abstract fun bindTokenProvider(impl: TokenProviderImpl): TokenProvider
}
```
