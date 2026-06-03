# CI/CD - Despliegue Continuo

## Visión General

El pipeline usa GitHub Actions con tres workflows principales y dos ambientes (DEV + PROD):

| Workflow | Trigger | Resultado |
|----------|---------|-----------|
| `build.yml` | Push/PR a `main` o `develop` | Lint + Unit Tests + APK Dev Debug |
| `deploy-dev.yml` | Push a `develop` | APK firmado → **Firebase App Distribution** |
| `release.yml` | Tag `v*` | AAB Prod → **Google Play Internal Track** |

## Ambientes (Product Flavors)

| Flavor | Package ID | API | Distribución |
|--------|-----------|-----|-------------|
| `dev` | `com.codeway.archetype.dev` | `api-dev.example.com` | Firebase App Distribution |
| `prod` | `com.codeway.archetype` | `api.example.com` | Google Play Console |

Los flavors se configuran en `app/build.gradle.kts` y cada uno tiene:
- Application ID diferente (permite instalar ambos en el mismo dispositivo)
- URL base de API diferente
- Nombre de app diferente (DEV muestra sufijo para identificar)

## Flujo Completo

```
┌──────────────────────────────────────────────────────────────────┐
│                         GIT WORKFLOW                              │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  feature/* ──PR──→ develop ──PR──→ main ──tag v*──→ release     │
│                        │                                │        │
│                        ▼                                ▼        │
│              Firebase App Distribution        Google Play        │
│              (APK Dev - testers)              (AAB Prod -        │
│                                               Internal Track)    │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

### Proceso día a día:

1. Desarrollador trabaja en `feature/mi-feature`
2. Crea PR hacia `develop` → CI ejecuta lint + tests
3. Al hacer merge a `develop` → Build + deploy a Firebase App Distribution
4. Testers reciben notificación y prueban el APK
5. Cuando está listo para release:
   - PR de `develop` → `main`
   - Crear tag: `git tag v1.0.0 && git push --tags`
   - CI genera AAB de producción y sube a Google Play Internal

## Secrets Requeridos

### Repository Secrets

| Secret | Descripción | Cómo obtenerlo |
|--------|-------------|----------------|
| `GOOGLE_SERVICES_JSON` | Firebase config (base64) | `base64 -i app/google-services.json` |
| `KEYSTORE_BASE64` | Keystore de firma (base64) | `base64 -i release-keystore.jks` |
| `KEYSTORE_PASSWORD` | Password del keystore | Al crear keystore |
| `KEY_ALIAS` | Alias de la key | Al crear keystore |
| `KEY_PASSWORD` | Password de la key | Al crear keystore |
| `FIREBASE_APP_ID_DEV` | App ID de Firebase (DEV) | Firebase Console → Project Settings |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | Service Account para Firebase Distribution | Google Cloud → IAM |
| `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` | Service Account para Play Console | Google Cloud → IAM |

### Repository Variables

| Variable | Descripción | Ejemplo |
|----------|-------------|---------|
| `PACKAGE_NAME` | Application ID de producción | `com.codeway.archetype` |

## Configuración Firebase App Distribution

### 1. Habilitar Firebase App Distribution

1. Ir a [Firebase Console](https://console.firebase.google.com)
2. Seleccionar el proyecto
3. Menú lateral → Release & Monitor → App Distribution
4. Habilitar el servicio

### 2. Crear grupo de testers

En Firebase App Distribution:
1. Click "Testers & Groups"
2. Crear grupo llamado `testers`
3. Agregar emails de los testers del equipo

### 3. Obtener App ID

1. Firebase Console → Project Settings (engranaje)
2. En "Your apps" sección, copiar el **App ID** del app Android DEV
3. Formato: `1:123456789:android:abc123def456`
4. Guardarlo como secret `FIREBASE_APP_ID_DEV`

### 4. Crear Service Account

1. Google Cloud Console → IAM & Admin → Service Accounts
2. Crear service account con rol "Firebase App Distribution Admin"
3. Crear key JSON → Copiar contenido completo
4. Guardarlo como secret `FIREBASE_SERVICE_ACCOUNT_JSON`

## Configuración Google Play Console

### 1. Crear Service Account

1. [Google Cloud Console](https://console.cloud.google.com) → IAM
2. Crear Service Account con nombre descriptivo (ej: `play-publish`)
3. Descargar JSON de credenciales

### 2. Vincular con Play Console

1. [Play Console](https://play.google.com/console) → Settings → API Access
2. Link Google Cloud project
3. Dar acceso al Service Account con permisos:
   - "View app information and download bulk reports"
   - "Release to production, exclude devices, and use Play App Signing"
   - "Manage testing tracks"

### 3. Primera Release Manual

La primera vez DEBE ser manual:
1. Play Console → Create app → Completar formulario
2. Internal testing → Create release → Upload APK/AAB manualmente
3. Completar contenido de la ficha

Después de esto, el CI/CD puede subir releases automáticamente.

## Scripts de Compilación Local

Para desarrollo sin Android Studio:

```bash
# Compilar APK de desarrollo
./scripts/build_dev.sh          # Dev Debug (default)
./scripts/build_dev.sh release  # Dev Release (firmado)

# Compilar AAB de producción
export KEYSTORE_PASSWORD="..."
export KEY_ALIAS="..."
export KEY_PASSWORD="..."
./scripts/build_prod.sh

# Verificar código (lint + tests + build)
./scripts/check_code.sh

# Solo tests
./scripts/run_tests.sh
./scripts/run_tests.sh --module feature:home
./scripts/run_tests.sh --quick      # sin lint
./scripts/run_tests.sh --lint-only  # solo lint
```

## Crear un Release

```bash
# 1. Asegurar main está actualizado
git checkout main && git pull

# 2. Actualizar versión en app/build.gradle.kts
# versionCode = 2
# versionName = "1.1.0"

# 3. Commit y tag
git add app/build.gradle.kts
git commit -m "release: v1.1.0"
git tag v1.1.0
git push origin main --tags
```

## What's New (Release Notes)

```
whatsnew/
├── es-ES/default.txt    → Notas en español
└── en-US/default.txt    → Notas en inglés
```

Actualizar antes de cada tag de release.

## Troubleshooting

### "Package name mismatch"
- Verificar que `PACKAGE_NAME` en Variables coincide con `applicationId` (sin sufijo `.dev`)

### "APK not found for Firebase Distribution"
- El path es `app/build/outputs/apk/dev/release/app-dev-release.apk`
- Verificar que el build type es `DevRelease` (no `DevDebug`)

### Tests fallan en CI pero pasan localmente
- Verificar timezone/locale differences
- CI usa `UnconfinedTestDispatcher` — asegurar `MainDispatcherRule` en los tests

### Firebase Distribution no envía notificación
- Verificar que el grupo `testers` existe y tiene emails
- Verificar permisos del Service Account

### "Invalid APK: Version code already exists"
- Incrementar `versionCode` antes de cada distribución
- Para dev, se puede usar build number del CI: `versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1`
