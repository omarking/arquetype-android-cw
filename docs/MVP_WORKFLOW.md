# Flujo de Trabajo MVP - Codeway

## Objetivo

Producir un MVP funcional en **1 a 3 semanas** desde que se reciben los requerimientos del cliente.

## Timeline Estándar

```
Semana 1 (Días 1-5):
├── Día 1:   Personalizar arquetipo + Setup Firebase + CI/CD
├── Día 2-3: Implementar pantallas principales (datos demo)
├── Día 4:   Conectar API real / Firebase backend
└── Día 5:   Testing + primer APK interno

Semana 2 (Días 6-10):
├── Día 6-7: Pulir UI, animaciones, edge cases
├── Día 8:   Integración completa + tests
├── Día 9:   QA interno + fixes
└── Día 10:  Release a Internal Track (Google Play)

Semana 3 (Si es necesario):
├── Feedback del cliente
├── Ajustes y mejoras
└── Promoción a Production
```

## Proceso Detallado

### Fase 1: Setup (Día 1)

1. Clonar arquetipo y personalizar:
```bash
./scripts/customize_project.sh \
  --package "com.cliente.app" \
  --name "App del Cliente" \
  --module-prefix "cliente"
```

2. Configurar Firebase:
   - Crear proyecto en Firebase Console
   - Descargar `google-services.json`
   - Habilitar Auth, Firestore, Crashlytics

3. Configurar CI/CD:
   - Crear keystore
   - Configurar GitHub Secrets
   - Verificar que el build pasa

4. Personalizar tema:
   - Colores de la marca del cliente
   - Logo/icono temporal

### Fase 2: Pantallas (Días 2-5)

Para cada pantalla del cliente:

1. Crear feature module (si no existe uno adecuado)
2. Definir `UiState` + `Event` basado en la HU
3. Crear `Screen` composable con datos demo/mock
4. Registrar en navegación
5. Conectar con datos reales cuando el API esté disponible

### Fase 3: Integración (Días 6-8)

1. Implementar API services (Retrofit)
2. Implementar Room entities y DAOs
3. Crear Repositories que coordinan ambas fuentes
4. Conectar UseCases con ViewModels
5. Manejar estados de error y loading

### Fase 4: QA y Release (Días 9-10)

1. Smoke testing en dispositivos reales
2. Verificar crash-free con Crashlytics
3. Build release con ProGuard
4. Upload a Google Play Internal Track
5. Compartir link de testing con cliente

## Plantilla de Historia de Usuario → Código

Dado un requerimiento como:

> **HU-001**: Como usuario quiero ver un listado de productos para elegir qué comprar.

Se mapea a:

```
feature/products/
├── navigation/ProductsNavigation.kt
├── ProductsScreen.kt
├── ProductsViewModel.kt
└── components/
    └── ProductCard.kt

core/domain/
├── model/Product.kt
├── repository/ProductRepository.kt
└── usecase/GetProductsUseCase.kt

core/network/
└── api/ProductApi.kt

core/database/
├── entity/ProductEntity.kt
└── dao/ProductDao.kt
```

## Recetas Comunes

### Lista con Pull-to-Refresh + Paginación
```
UiState: items, isLoading, isRefreshing, error, hasMore
Events: Refresh, LoadMore, Retry, ItemClicked
```

### Formulario con Validación
```
UiState: fields, errors, isSubmitting, isSuccess
Events: FieldChanged(field, value), Submit, ErrorDismissed
```

### Detalle con datos de API
```
UiState: item?, isLoading, error
Events: Retry, ActionClicked
```

### Autenticación
```
UiState: email, password, isLoading, error, isSuccess
Events: EmailChanged, PasswordChanged, Login, Register
```

## Métricas de Éxito

| Métrica | Target |
|---------|--------|
| Tiempo a primer APK | ≤ 3 días |
| Tiempo a Internal Release | ≤ 10 días |
| Crash-free rate | > 99.5% |
| Tiempo de entrega total | ≤ 3 semanas |
| Cobertura de tests (core) | > 70% |
