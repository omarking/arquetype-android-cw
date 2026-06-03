# Testing - Codeway Android Archetype

## Filosofía de Testing

Seguimos la **pirámide de tests** recomendada por Google:

```
          ┌───────────┐
          │   E2E     │  ← Pocos, lentos, alto valor
          ├───────────┤
          │Integration│  ← Moderados
          ├───────────┤
          │ Unit Tests│  ← Muchos, rápidos, baratos
          └───────────┘
```

Para MVP (1-3 semanas), priorizamos:
1. **Unit tests** en ViewModels y UseCases (obligatorio)
2. **Integration tests** en Repositories (recomendado)
3. **UI tests** solo para flujos críticos (login, checkout)

## Stack de Testing

| Herramienta | Uso |
|-------------|-----|
| JUnit 4 | Framework base |
| MockK | Mocking de dependencias |
| Turbine | Testing de Flows |
| Coroutines Test | `runTest`, `TestDispatcher` |
| Compose UI Test | Testing de composables |
| Hilt Testing | DI en tests |

## Convenciones

### Naming
```
fun `given_cuando_entonces`()
fun `should return users when repository succeeds`()
fun `should emit error state when api fails`()
```

### Estructura AAA (Arrange-Act-Assert)
```kotlin
@Test
fun `should emit loading then success`() = runTest {
    // Arrange
    val fakeUsers = listOf(User("1", "John", "john@test.com"))
    coEvery { repository.getUsers() } returns flowOf(Result.Success(fakeUsers))

    // Act
    val viewModel = HomeViewModel(GetUsersUseCase(repository))

    // Assert
    viewModel.uiState.test {
        val loading = awaitItem()
        assertThat(loading.isLoading).isTrue()
        
        val success = awaitItem()
        assertThat(success.items).hasSize(1)
        assertThat(success.isLoading).isFalse()
    }
}
```

### Ubicación de Tests
```
module/
├── src/main/java/...          → Código fuente
├── src/test/java/...          → Unit tests
└── src/androidTest/java/...   → Instrumented tests
```

## Testing por Capa

### ViewModel Tests

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getItemsUseCase: GetItemsUseCase = mockk()
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        viewModel = HomeViewModel(getItemsUseCase)
    }

    @Test
    fun `initial state should be loading`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.isLoading).isTrue()
        }
    }

    @Test
    fun `should show error when use case fails`() = runTest {
        // Arrange
        coEvery { getItemsUseCase(any()) } returns flowOf(
            Result.Error(AppException.NetworkError())
        )

        // Act
        viewModel.onEvent(HomeEvent.Retry)

        // Assert
        viewModel.uiState.test {
            skipItems(1) // skip loading
            val errorState = awaitItem()
            assertThat(errorState.error).isNotNull()
            assertThat(errorState.isLoading).isFalse()
        }
    }

    @Test
    fun `onEvent Refresh should reload items`() = runTest {
        coEvery { getItemsUseCase(any()) } returns flowOf(
            Result.Success(listOf(/* items */))
        )

        viewModel.onEvent(HomeEvent.Refresh)

        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.isRefreshing).isFalse()
            assertThat(state.items).isNotEmpty()
        }
    }
}
```

### UseCase Tests

```kotlin
class GetUsersUseCaseTest {

    private val repository: UserRepository = mockk()
    private val useCase = GetUsersUseCase(repository)

    @Test
    fun `should return users from repository`() = runTest {
        val expected = listOf(User("1", "Test", "test@mail.com"))
        every { repository.getUsers() } returns flowOf(Result.Success(expected))

        val result = useCase(NoParams)

        result.test {
            val success = awaitItem()
            assertThat(success).isInstanceOf(Result.Success::class.java)
            assertThat((success as Result.Success).data).isEqualTo(expected)
            awaitComplete()
        }
    }
}
```

### Repository Tests

```kotlin
class UserRepositoryImplTest {

    private val api: UserApi = mockk()
    private val dao: UserDao = mockk()
    private val testDispatcher = StandardTestDispatcher()
    
    private val repository = UserRepositoryImpl(api, dao, testDispatcher)

    @Test
    fun `getUsers should emit cached data from dao`() = runTest {
        val entities = listOf(UserEntity("1", "Test", "test@mail.com"))
        every { dao.getAll() } returns flowOf(entities)

        repository.getUsers().test {
            val result = awaitItem()
            assertThat(result).isInstanceOf(Result.Success::class.java)
            awaitComplete()
        }
    }

    @Test
    fun `refreshUsers should fetch from api and save to dao`() = runTest {
        val dtos = listOf(UserDto("1", "Test", "test@mail.com"))
        coEvery { api.getUsers() } returns dtos
        coEvery { dao.insertAll(any()) } just Runs

        val result = repository.refreshUsers()

        assertThat(result).isInstanceOf(Result.Success::class.java)
        coVerify { dao.insertAll(any()) }
    }
}
```

## MainDispatcherRule

Archivo de utilidad necesario para tests de ViewModels:

```kotlin
// En un módulo shared de testing o en cada módulo
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
```

## Ejecutar Tests

### Desde línea de comandos

```bash
# Todos los unit tests (flavor dev)
./gradlew testDevDebugUnitTest

# Solo un módulo
./gradlew :feature:home:testDevDebugUnitTest

# Con reporte HTML
./gradlew testDevDebugUnitTest --info
# Reporte en: <module>/build/reports/tests/

# Usando el script del proyecto
./scripts/run_tests.sh
./scripts/run_tests.sh --module feature:home
./scripts/run_tests.sh --quick  # sin lint
```

### Desde Android Studio

- Click derecho en directorio `test/` → "Run Tests"
- Click derecho en una clase → "Run <ClassName>"
- Click en el ícono verde al lado de cada `@Test`

## Cobertura de Tests

### Target por capa

| Capa | Cobertura mínima | Ideal |
|------|-------------------|-------|
| ViewModel | 80% | 90%+ |
| UseCase | 90% | 100% |
| Repository | 70% | 85%+ |
| Mappers | 100% | 100% |
| UI (Compose) | Flujos críticos | — |

### Generar reporte de cobertura

```bash
# Si se configura JaCoCo (opcional)
./gradlew jacocoDevDebugTestReport
# Reporte en: app/build/reports/jacoco/
```

## Testing Checklist por Feature

Al crear o modificar un feature, verificar:

- [ ] ViewModel: Estado inicial correcto
- [ ] ViewModel: Loading state durante fetch
- [ ] ViewModel: Success state con datos
- [ ] ViewModel: Error state con mensaje
- [ ] ViewModel: Empty state cuando no hay datos
- [ ] ViewModel: Cada Event produce el cambio esperado
- [ ] UseCase: Delega correctamente al repository
- [ ] UseCase: Transforma datos si aplica
- [ ] Repository: Lee datos del cache (DAO)
- [ ] Repository: Fetch de API actualiza cache
- [ ] Repository: Error de red es mapeado correctamente
- [ ] Mappers: Dto → Domain correcto
- [ ] Mappers: Entity → Domain correcto
- [ ] Mappers: Domain → Entity correcto

## Mocks vs Fakes

| Tipo | Cuándo usar | Ejemplo |
|------|-------------|---------|
| Mock (MockK) | Verificar interacciones | `coVerify { api.getUsers() }` |
| Fake | Simular comportamiento completo | `FakeUserRepository` |
| Stub | Retornar valor fijo | `every { x.y() } returns z` |

### Ejemplo de Fake Repository

```kotlin
class FakeUserRepository : UserRepository {
    private val users = MutableStateFlow<List<User>>(emptyList())
    var shouldFail = false

    override fun getUsers(): Flow<Result<List<User>>> = users.map {
        if (shouldFail) Result.Error(AppException.NetworkError())
        else Result.Success(it)
    }

    override suspend fun refreshUsers(): Result<Unit> {
        return if (shouldFail) Result.Error(AppException.NetworkError())
        else Result.Success(Unit)
    }

    fun emit(data: List<User>) { users.value = data }
}
```

## CI/CD y Tests

Los tests se ejecutan automáticamente en:

| Workflow | Trigger | Tests ejecutados |
|----------|---------|-----------------|
| `build.yml` | PR/Push a main/develop | `testDevDebugUnitTest` |
| `deploy-dev.yml` | Push a develop | `testDevDebugUnitTest` |
| `release.yml` | Tag `v*` | `testProdReleaseUnitTest` + Lint |

Si un test falla, el pipeline se detiene y no se despliega.
