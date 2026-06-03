# Inyección de Dependencias - Hilt

## ¿Por qué Hilt?

Hilt es la solución recomendada por Google para DI en Android. Ventajas sobre alternativas:

- **Koin**: Hilt valida dependencias en tiempo de compilación (no en runtime)
- **Dagger puro**: Hilt elimina boilerplate y se integra nativamente con Jetpack
- **Estabilidad**: Respaldado por Google, compatible con AGP, garantía de soporte a largo plazo
- **Versión actual**: 2.53.1 (compatible con KSP, reemplazó kapt)

## Estructura de Módulos Hilt

```
@HiltAndroidApp          → Application class
@AndroidEntryPoint       → Activity
@HiltViewModel           → ViewModel
@Module + @InstallIn     → Providers de dependencias
```

## Módulos Configurados

### DispatcherModule (core:common)
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {
    @Provides @IoDispatcher
    fun providesIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
    
    @Provides @MainDispatcher  
    fun providesMainDispatcher(): CoroutineDispatcher = Dispatchers.Main
}
```

### NetworkModule (core:network)
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun provideRetrofit(...): Retrofit
    
    @Provides @Singleton
    fun provideOkHttpClient(...): OkHttpClient
}
```

### DatabaseModule (core:database)
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CodewayDatabase
    
    @Provides @Singleton
    fun provideUserDao(db: CodewayDatabase): UserDao
}
```

## Cómo Agregar un Nuevo Binding

### Para un Repository
```kotlin
// En el módulo feature o en un módulo :data dedicado
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
```

### Para un API Service
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object ApiModule {
    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi =
        retrofit.create(UserApi::class.java)
}
```

## Qualifiers Personalizados

El arquetipo define qualifiers para evitar ambigüedad:

```kotlin
@IoDispatcher      // Dispatchers.IO
@MainDispatcher    // Dispatchers.Main  
@DefaultDispatcher // Dispatchers.Default
@BaseUrl           // URL base del API
```

## Testing con Hilt

```kotlin
@HiltAndroidTest
class FeatureTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)
    
    @Module
    @InstallIn(SingletonComponent::class)
    object TestModule {
        @Provides
        fun provideFakeRepository(): UserRepository = FakeUserRepository()
    }
}
```

## Reglas de Oro

1. **Nunca crear instancias manualmente** - Todo pasa por Hilt
2. **Usar @Binds sobre @Provides** para interfaces cuando sea posible
3. **Scope mínimo necesario** - No todo es @Singleton
4. **Un Module por concern** - NetworkModule, DatabaseModule, etc.
5. **Qualifiers para ambigüedad** - Cuando hay múltiples bindings del mismo tipo
