#!/bin/bash

# ============================================================
# Codeway Android Archetype - Project Customization Script
# ============================================================
# Este script personaliza el arquetipo para un nuevo proyecto.
# Cambia el packageId, nombre de la app, directorios y namespaces.
#
# Uso:
#   ./scripts/customize_project.sh \
#     --package "com.cliente.miapp" \
#     --name "Mi App" \
#     --module-prefix "miapp"
#
# Ejemplo:
#   ./scripts/customize_project.sh \
#     --package "com.acme.delivery" \
#     --name "Acme Delivery" \
#     --module-prefix "delivery"
# ============================================================

set -e

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Defaults
OLD_PACKAGE="com.codeway.archetype"
OLD_CORE_PACKAGE="com.codeway.core"
OLD_FEATURE_PACKAGE="com.codeway.feature"
OLD_APP_NAME="Codeway Archetype"
OLD_MODULE_PREFIX="codeway"

NEW_PACKAGE=""
NEW_NAME=""
NEW_MODULE_PREFIX=""

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --package)
            NEW_PACKAGE="$2"
            shift 2
            ;;
        --name)
            NEW_NAME="$2"
            shift 2
            ;;
        --module-prefix)
            NEW_MODULE_PREFIX="$2"
            shift 2
            ;;
        -h|--help)
            echo "Uso: $0 --package <com.example.app> --name <App Name> --module-prefix <prefix>"
            echo ""
            echo "Opciones:"
            echo "  --package       Nuevo package ID (ej: com.cliente.miapp)"
            echo "  --name          Nombre de la aplicación"
            echo "  --module-prefix Prefijo para clases base (ej: miapp → MiappTheme)"
            exit 0
            ;;
        *)
            echo -e "${RED}Argumento desconocido: $1${NC}"
            exit 1
            ;;
    esac
done

# Validate
if [ -z "$NEW_PACKAGE" ] || [ -z "$NEW_NAME" ] || [ -z "$NEW_MODULE_PREFIX" ]; then
    echo -e "${RED}Error: Todos los argumentos son requeridos.${NC}"
    echo "Uso: $0 --package <package> --name <name> --module-prefix <prefix>"
    exit 1
fi

# Derive paths from package
NEW_PACKAGE_PATH=$(echo "$NEW_PACKAGE" | tr '.' '/')
OLD_PACKAGE_PATH=$(echo "$OLD_PACKAGE" | tr '.' '/')

# Derive core and feature packages
# com.cliente.miapp → core = com.cliente.core, feature = com.cliente.feature
PACKAGE_BASE=$(echo "$NEW_PACKAGE" | rev | cut -d'.' -f2- | rev)
NEW_CORE_PACKAGE="${PACKAGE_BASE}.core"
NEW_FEATURE_PACKAGE="${PACKAGE_BASE}.feature"

echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN} Codeway Archetype - Customization${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "Package:        ${YELLOW}$OLD_PACKAGE${NC} → ${GREEN}$NEW_PACKAGE${NC}"
echo -e "Core Package:   ${YELLOW}$OLD_CORE_PACKAGE${NC} → ${GREEN}$NEW_CORE_PACKAGE${NC}"
echo -e "Feature Package: ${YELLOW}$OLD_FEATURE_PACKAGE${NC} → ${GREEN}$NEW_FEATURE_PACKAGE${NC}"
echo -e "App Name:       ${YELLOW}$OLD_APP_NAME${NC} → ${GREEN}$NEW_NAME${NC}"
echo -e "Module Prefix:  ${YELLOW}$OLD_MODULE_PREFIX${NC} → ${GREEN}$NEW_MODULE_PREFIX${NC}"
echo ""
read -p "¿Continuar? (y/N): " confirm
if [[ "$confirm" != "y" && "$confirm" != "Y" ]]; then
    echo "Cancelado."
    exit 0
fi

echo ""
echo -e "${YELLOW}[1/5] Renombrando directorios de paquetes...${NC}"

# Function to move package directories
move_package_dir() {
    local base_dir="$1"
    local old_path="$2"
    local new_path="$3"
    
    if [ -d "$base_dir/$old_path" ]; then
        mkdir -p "$base_dir/$new_path"
        cp -R "$base_dir/$old_path/"* "$base_dir/$new_path/" 2>/dev/null || true
        rm -rf "$base_dir/$(echo $old_path | cut -d'/' -f1)"
    fi
}

# Move app source directories
find . -type d -path "*/src/main/java/$OLD_PACKAGE_PATH" | while read dir; do
    new_dir=$(echo "$dir" | sed "s|$OLD_PACKAGE_PATH|$NEW_PACKAGE_PATH|g")
    mkdir -p "$new_dir"
    cp -R "$dir/"* "$new_dir/" 2>/dev/null || true
done

# Move core source directories
OLD_CORE_PATH=$(echo "$OLD_CORE_PACKAGE" | tr '.' '/')
NEW_CORE_PATH=$(echo "$NEW_CORE_PACKAGE" | tr '.' '/')
find . -type d -path "*/src/main/java/$OLD_CORE_PATH" | while read dir; do
    new_dir=$(echo "$dir" | sed "s|$OLD_CORE_PATH|$NEW_CORE_PATH|g")
    mkdir -p "$new_dir"
    cp -R "$dir/"* "$new_dir/" 2>/dev/null || true
done

# Move feature source directories
OLD_FEATURE_PATH=$(echo "$OLD_FEATURE_PACKAGE" | tr '.' '/')
NEW_FEATURE_PATH=$(echo "$NEW_FEATURE_PACKAGE" | tr '.' '/')
find . -type d -path "*/src/main/java/$OLD_FEATURE_PATH" | while read dir; do
    new_dir=$(echo "$dir" | sed "s|$OLD_FEATURE_PATH|$NEW_FEATURE_PATH|g")
    mkdir -p "$new_dir"
    cp -R "$dir/"* "$new_dir/" 2>/dev/null || true
done

echo -e "${YELLOW}[2/5] Actualizando package declarations e imports...${NC}"

# Replace in all Kotlin files
find . -name "*.kt" -type f | while read file; do
    sed -i '' "s|$OLD_PACKAGE|$NEW_PACKAGE|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_PACKAGE|$NEW_PACKAGE|g" "$file"
    
    sed -i '' "s|$OLD_CORE_PACKAGE|$NEW_CORE_PACKAGE|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_CORE_PACKAGE|$NEW_CORE_PACKAGE|g" "$file"
    
    sed -i '' "s|$OLD_FEATURE_PACKAGE|$NEW_FEATURE_PACKAGE|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_FEATURE_PACKAGE|$NEW_FEATURE_PACKAGE|g" "$file"
done

echo -e "${YELLOW}[3/5] Actualizando build.gradle.kts y configuraciones...${NC}"

# Replace in Gradle files
find . -name "*.gradle.kts" -type f | while read file; do
    sed -i '' "s|$OLD_PACKAGE|$NEW_PACKAGE|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_PACKAGE|$NEW_PACKAGE|g" "$file"
    
    sed -i '' "s|$OLD_CORE_PACKAGE|$NEW_CORE_PACKAGE|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_CORE_PACKAGE|$NEW_CORE_PACKAGE|g" "$file"
    
    sed -i '' "s|$OLD_FEATURE_PACKAGE|$NEW_FEATURE_PACKAGE|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_FEATURE_PACKAGE|$NEW_FEATURE_PACKAGE|g" "$file"
done

# Replace in XML files
find . -name "*.xml" -type f | while read file; do
    sed -i '' "s|$OLD_PACKAGE|$NEW_PACKAGE|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_PACKAGE|$NEW_PACKAGE|g" "$file"
done

echo -e "${YELLOW}[4/5] Actualizando nombre de la aplicación...${NC}"

# Update app name in strings.xml
find . -name "strings.xml" -type f | while read file; do
    sed -i '' "s|$OLD_APP_NAME|$NEW_NAME|g" "$file" 2>/dev/null || \
    sed -i "s|$OLD_APP_NAME|$NEW_NAME|g" "$file"
done

echo -e "${YELLOW}[5/5] Renombrando clases con prefijo...${NC}"

# Rename Codeway-prefixed classes
CAPITALIZED_PREFIX=$(echo "$NEW_MODULE_PREFIX" | sed 's/./\U&/' )

find . -name "*.kt" -type f | while read file; do
    sed -i '' "s|Codeway|$CAPITALIZED_PREFIX|g" "$file" 2>/dev/null || \
    sed -i "s|Codeway|$CAPITALIZED_PREFIX|g" "$file"
done

# Rename files with Codeway prefix
find . -name "Codeway*" -type f | while read file; do
    new_file=$(echo "$file" | sed "s|Codeway|$CAPITALIZED_PREFIX|g")
    mv "$file" "$new_file"
done

# Clean old package directories
find . -type d -path "*/src/main/java/com/codeway" -exec rm -rf {} + 2>/dev/null || true

echo ""
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN} ¡Personalización completada!${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "Próximos pasos:"
echo -e "  1. Agregar ${YELLOW}google-services.json${NC} en app/"
echo -e "  2. Sincronizar Gradle en Android Studio"
echo -e "  3. Verificar que compila: ${YELLOW}./gradlew assembleDebug${NC}"
echo -e "  4. Personalizar colores en core/ui/theme/Color.kt"
echo -e "  5. Actualizar el icono de la app"
echo ""
