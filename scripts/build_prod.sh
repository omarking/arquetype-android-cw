#!/bin/bash

# ============================================================
# Build PROD AAB - Sin Android Studio
# ============================================================
# Compila el Android App Bundle de producción para subir a Google Play.
# Requisitos: JDK 17, google-services.json, keystore + variables de firma
#
# Uso:
#   export KEYSTORE_PASSWORD="your-password"
#   export KEY_ALIAS="your-alias"
#   export KEY_PASSWORD="your-key-password"
#   ./scripts/build_prod.sh
#
# Salida:
#   app/build/outputs/bundle/prodRelease/app-prod-release.aab
# ============================================================

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${GREEN}╔══════════════════════════════════════╗${NC}"
echo -e "${GREEN}║   Codeway - Build PROD Release       ║${NC}"
echo -e "${GREEN}╚══════════════════════════════════════╝${NC}"
echo ""

# Validate JDK
if ! command -v java &> /dev/null; then
    echo -e "${RED}Error: JDK 17 no encontrado. Instala con: brew install openjdk@17${NC}"
    exit 1
fi

# Validate google-services.json
if [ ! -f "app/google-services.json" ]; then
    echo -e "${RED}Error: app/google-services.json no encontrado.${NC}"
    exit 1
fi

# Validate signing variables
if [ -z "$KEYSTORE_PASSWORD" ] || [ -z "$KEY_ALIAS" ] || [ -z "$KEY_PASSWORD" ]; then
    echo -e "${RED}Error: Variables de firma no definidas.${NC}"
    echo ""
    echo "Configura las siguientes variables de entorno:"
    echo "  export KEYSTORE_PASSWORD=\"...\""
    echo "  export KEY_ALIAS=\"...\""
    echo "  export KEY_PASSWORD=\"...\""
    echo ""
    echo "Opcionalmente:"
    echo "  export KEYSTORE_PATH=\"path/to/keystore.jks\"  (default: release-keystore.jks)"
    exit 1
fi

# Validate keystore file
KEYSTORE_FILE="${KEYSTORE_PATH:-app/release-keystore.jks}"
if [ ! -f "$KEYSTORE_FILE" ]; then
    echo -e "${RED}Error: Keystore no encontrado en: $KEYSTORE_FILE${NC}"
    exit 1
fi

chmod +x gradlew

# Run tests first
echo -e "${YELLOW}[1/4] Ejecutando unit tests...${NC}"
./gradlew testProdReleaseUnitTest
echo -e "${GREEN}  ✓ Tests pasaron${NC}"

# Lint
echo -e "${YELLOW}[2/4] Ejecutando lint...${NC}"
./gradlew lintProdRelease
echo -e "${GREEN}  ✓ Lint pasó${NC}"

# Clean
echo -e "${YELLOW}[3/4] Limpiando y compilando...${NC}"
./gradlew clean

# Build AAB
echo -e "${YELLOW}[4/4] Generando AAB de producción...${NC}"
./gradlew bundleProdRelease

# Find AAB
AAB_PATH=$(find app/build/outputs/bundle/prodRelease -name "*.aab" -type f | head -1)

if [ -n "$AAB_PATH" ]; then
    AAB_SIZE=$(du -h "$AAB_PATH" | cut -f1)
    echo ""
    echo -e "${GREEN}╔══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   ✓ Build PROD completado            ║${NC}"
    echo -e "${GREEN}╚══════════════════════════════════════╝${NC}"
    echo ""
    echo -e "AAB: ${YELLOW}$AAB_PATH${NC}"
    echo -e "Tamaño: ${YELLOW}$AAB_SIZE${NC}"
    echo ""
    echo -e "Para subir a Google Play Console:"
    echo -e "  1. Ir a https://play.google.com/console"
    echo -e "  2. Seleccionar la app"
    echo -e "  3. Internal Testing → Create new release"
    echo -e "  4. Upload: $AAB_PATH"
    echo ""
    echo -e "O usar el CI/CD: ${YELLOW}git tag v<version> && git push --tags${NC}"
else
    echo -e "${RED}Error: AAB no generado.${NC}"
    exit 1
fi
