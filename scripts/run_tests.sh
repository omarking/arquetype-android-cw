#!/bin/bash

# ============================================================
# Run Tests - Codeway Android Archetype
# ============================================================
# Ejecuta lint y unit tests para verificar la calidad del código.
#
# Uso:
#   ./scripts/run_tests.sh              # Tests de todos los módulos
#   ./scripts/run_tests.sh --module app # Solo un módulo
#   ./scripts/run_tests.sh --coverage   # Con reporte de cobertura
#   ./scripts/run_tests.sh --lint-only  # Solo lint
#   ./scripts/run_tests.sh --quick      # Solo tests sin lint
# ============================================================

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

MODULE=""
COVERAGE=false
LINT_ONLY=false
QUICK=false
FLAVOR="dev"

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --module)
            MODULE="$2"
            shift 2
            ;;
        --coverage)
            COVERAGE=true
            shift
            ;;
        --lint-only)
            LINT_ONLY=true
            shift
            ;;
        --quick)
            QUICK=true
            shift
            ;;
        --flavor)
            FLAVOR="$2"
            shift 2
            ;;
        -h|--help)
            echo "Uso: $0 [opciones]"
            echo ""
            echo "Opciones:"
            echo "  --module <name>  Ejecutar tests solo para un módulo (ej: app, core:domain)"
            echo "  --coverage       Generar reporte de cobertura (JaCoCo)"
            echo "  --lint-only      Solo ejecutar lint, sin tests"
            echo "  --quick          Solo tests, sin lint"
            echo "  --flavor <name>  Flavor a testear (dev|prod, default: dev)"
            echo "  -h, --help       Mostrar esta ayuda"
            exit 0
            ;;
        *)
            echo -e "${RED}Argumento desconocido: $1${NC}"
            exit 1
            ;;
    esac
done

echo -e "${BLUE}╔══════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Codeway - Test Runner                  ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════╝${NC}"
echo ""

# Validate google-services.json
if [ ! -f "app/google-services.json" ]; then
    echo -e "${RED}Error: app/google-services.json no encontrado.${NC}"
    exit 1
fi

chmod +x gradlew

FLAVOR_CAP="$(tr '[:lower:]' '[:upper:]' <<< ${FLAVOR:0:1})${FLAVOR:1}"
FAILED=false
RESULTS=""

# ──── LINT ────
if [ "$QUICK" != true ]; then
    echo -e "${YELLOW}━━━ Lint Check ━━━${NC}"
    if [ -n "$MODULE" ]; then
        echo "  Módulo: $MODULE"
        if ./gradlew ":${MODULE}:lint${FLAVOR_CAP}Debug" 2>&1; then
            RESULTS="${RESULTS}  ✓ Lint ($MODULE)\n"
        else
            RESULTS="${RESULTS}  ✗ Lint ($MODULE) FALLÓ\n"
            FAILED=true
        fi
    else
        if ./gradlew "lint${FLAVOR_CAP}Debug" 2>&1; then
            RESULTS="${RESULTS}  ✓ Lint (todos los módulos)\n"
        else
            RESULTS="${RESULTS}  ✗ Lint FALLÓ\n"
            FAILED=true
        fi
    fi
    echo ""
fi

if [ "$LINT_ONLY" == true ]; then
    echo -e "\n${BLUE}━━━ Resultados ━━━${NC}"
    echo -e "$RESULTS"
    if [ "$FAILED" == true ]; then
        echo -e "${RED}Lint tiene errores. Revisa el reporte en app/build/reports/lint*${NC}"
        exit 1
    fi
    echo -e "${GREEN}¡Lint pasó correctamente!${NC}"
    exit 0
fi

# ──── UNIT TESTS ────
echo -e "${YELLOW}━━━ Unit Tests ━━━${NC}"
if [ -n "$MODULE" ]; then
    echo "  Módulo: $MODULE | Flavor: $FLAVOR"
    TASK=":${MODULE}:test${FLAVOR_CAP}DebugUnitTest"
    if ./gradlew "$TASK" 2>&1; then
        RESULTS="${RESULTS}  ✓ Unit Tests ($MODULE)\n"
    else
        RESULTS="${RESULTS}  ✗ Unit Tests ($MODULE) FALLARON\n"
        FAILED=true
    fi
else
    echo "  Todos los módulos | Flavor: $FLAVOR"
    if ./gradlew "test${FLAVOR_CAP}DebugUnitTest" 2>&1; then
        RESULTS="${RESULTS}  ✓ Unit Tests (todos)\n"
    else
        RESULTS="${RESULTS}  ✗ Unit Tests FALLARON\n"
        FAILED=true
    fi
fi
echo ""

# ──── COVERAGE (opcional) ────
if [ "$COVERAGE" == true ]; then
    echo -e "${YELLOW}━━━ Coverage Report ━━━${NC}"
    if ./gradlew "jacoco${FLAVOR_CAP}DebugTestReport" 2>&1; then
        RESULTS="${RESULTS}  ✓ Coverage generado\n"
        echo -e "  Reporte: app/build/reports/jacoco/"
    else
        echo -e "${YELLOW}  ⚠ JaCoCo no configurado. Agrega el plugin si necesitas cobertura.${NC}"
        RESULTS="${RESULTS}  ⚠ Coverage no disponible\n"
    fi
    echo ""
fi

# ──── RESUMEN ────
echo -e "${BLUE}╔══════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Resumen                                ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════╝${NC}"
echo -e "$RESULTS"

if [ "$FAILED" == true ]; then
    echo -e "${RED}❌ Algunos checks fallaron. Revisa los reportes arriba.${NC}"
    echo ""
    echo "Reportes de tests:"
    find . -path "*/build/reports/tests" -type d 2>/dev/null | head -5
    exit 1
else
    echo -e "${GREEN}✅ Todos los checks pasaron correctamente.${NC}"
    exit 0
fi
