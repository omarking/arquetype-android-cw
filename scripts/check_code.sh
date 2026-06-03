#!/bin/bash

# ============================================================
# Code Quality Check - Codeway Android Archetype
# ============================================================
# Verificación completa de calidad: compila, lint, tests.
# Ideal para ejecutar antes de un PR o release.
#
# Uso:
#   ./scripts/check_code.sh
# ============================================================

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔══════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Codeway - Full Code Quality Check          ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════╝${NC}"
echo ""

# Validate env
if [ ! -f "app/google-services.json" ]; then
    echo -e "${RED}Error: app/google-services.json no encontrado.${NC}"
    exit 1
fi

chmod +x gradlew

STEP=0
TOTAL=5
FAILED=false

# ──── Step 1: Clean ────
STEP=$((STEP + 1))
echo -e "${YELLOW}[$STEP/$TOTAL] Limpiando proyecto...${NC}"
./gradlew clean
echo -e "${GREEN}  ✓ Clean${NC}"
echo ""

# ──── Step 2: Compile ────
STEP=$((STEP + 1))
echo -e "${YELLOW}[$STEP/$TOTAL] Verificando compilación (Dev Debug)...${NC}"
if ./gradlew compileDevDebugKotlin; then
    echo -e "${GREEN}  ✓ Compilación exitosa${NC}"
else
    echo -e "${RED}  ✗ Error de compilación${NC}"
    FAILED=true
fi
echo ""

# ──── Step 3: Lint ────
STEP=$((STEP + 1))
echo -e "${YELLOW}[$STEP/$TOTAL] Ejecutando Lint...${NC}"
if ./gradlew lintDevDebug; then
    echo -e "${GREEN}  ✓ Lint pasó${NC}"
else
    echo -e "${RED}  ✗ Lint tiene errores${NC}"
    FAILED=true
fi
echo ""

# ──── Step 4: Unit Tests ────
STEP=$((STEP + 1))
echo -e "${YELLOW}[$STEP/$TOTAL] Ejecutando Unit Tests...${NC}"
if ./gradlew testDevDebugUnitTest; then
    echo -e "${GREEN}  ✓ Tests pasaron${NC}"
else
    echo -e "${RED}  ✗ Tests fallaron${NC}"
    FAILED=true
fi
echo ""

# ──── Step 5: Build APK ────
STEP=$((STEP + 1))
echo -e "${YELLOW}[$STEP/$TOTAL] Generando APK de verificación...${NC}"
if ./gradlew assembleDevDebug; then
    echo -e "${GREEN}  ✓ APK generado${NC}"
else
    echo -e "${RED}  ✗ Build falló${NC}"
    FAILED=true
fi
echo ""

# ──── Summary ────
echo -e "${BLUE}══════════════════════════════════════════════${NC}"
if [ "$FAILED" == true ]; then
    echo -e "${RED}❌ Code quality check FALLÓ${NC}"
    echo ""
    echo "Revisa los errores arriba y corrige antes de hacer PR."
    exit 1
else
    echo -e "${GREEN}✅ Code quality check PASÓ correctamente${NC}"
    echo ""
    echo "El código está listo para PR / merge."
    exit 0
fi
