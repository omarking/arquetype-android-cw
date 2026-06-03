#!/bin/bash

# ============================================================
# Build DEV APK - Sin Android Studio
# ============================================================
# Compila el APK de desarrollo para testing manual.
# Requisitos: JDK 17, google-services.json en app/
#
# Uso:
#   ./scripts/build_dev.sh [debug|release]
#
# Salida:
#   app/build/outputs/apk/dev/<buildType>/app-dev-<buildType>.apk
# ============================================================

set -e

BUILD_TYPE="${1:-debug}"
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${GREEN}╔══════════════════════════════════════╗${NC}"
echo -e "${GREEN}║   Codeway - Build DEV ($BUILD_TYPE)  ║${NC}"
echo -e "${GREEN}╚══════════════════════════════════════╝${NC}"
echo ""

# Validate JDK
if ! command -v java &> /dev/null; then
    echo -e "${RED}Error: JDK 17 no encontrado. Instala con: brew install openjdk@17${NC}"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo -e "${RED}Error: Se requiere JDK 17+. Versión actual: $JAVA_VERSION${NC}"
    exit 1
fi

# Validate google-services.json
if [ ! -f "app/google-services.json" ]; then
    echo -e "${RED}Error: app/google-services.json no encontrado.${NC}"
    echo -e "Descárgalo desde Firebase Console y colócalo en app/"
    exit 1
fi

# Set executable
chmod +x gradlew

# Clean
echo -e "${YELLOW}[1/3] Limpiando build anterior...${NC}"
./gradlew clean

# Build
echo -e "${YELLOW}[2/3] Compilando DEV $BUILD_TYPE...${NC}"
if [ "$BUILD_TYPE" == "release" ]; then
    if [ -z "$KEYSTORE_PASSWORD" ] || [ -z "$KEY_ALIAS" ] || [ -z "$KEY_PASSWORD" ]; then
        echo -e "${RED}Error: Variables de firma no definidas.${NC}"
        echo "Exporta: KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD"
        exit 1
    fi
    ./gradlew assembleDevRelease
else
    ./gradlew assembleDevDebug
fi

# Find APK
APK_PATH=$(find app/build/outputs/apk/dev -name "*.apk" -type f | head -1)

if [ -n "$APK_PATH" ]; then
    APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
    echo ""
    echo -e "${GREEN}╔══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   ✓ Build completado exitosamente   ║${NC}"
    echo -e "${GREEN}╚══════════════════════════════════════╝${NC}"
    echo ""
    echo -e "APK: ${YELLOW}$APK_PATH${NC}"
    echo -e "Tamaño: ${YELLOW}$APK_SIZE${NC}"
    echo ""
    echo -e "Para instalar en un dispositivo conectado:"
    echo -e "  ${YELLOW}adb install -r $APK_PATH${NC}"
else
    echo -e "${RED}Error: APK no generado.${NC}"
    exit 1
fi
