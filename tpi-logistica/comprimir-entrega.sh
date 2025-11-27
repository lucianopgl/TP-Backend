#!/bin/bash

echo "🧹 Limpiando el proyecto (Maven Clean)..."
# Esto borra todas las carpetas 'target' de todos los microservicios
mvn clean

echo "📦 Comprimiendo archivos..."
# Crea un zip excluyendo git, targets, configuraciones de IDE y logs
zip -r tpi-logistica-entrega.zip . \
    -x "**/.git/*" \
    -x "**/.git" \
    -x "**/target/*" \
    -x "**/target" \
    -x "**/.idea/*" \
    -x "**/.vscode/*" \
    -x "**/*.log" \
    -x "**/logs/*" \
    -x "**/.DS_Store"

echo ""
echo "✅ ¡Listo! Archivo generado: tpi-logistica-entrega.zip"
du -h tpi-logistica-entrega.zip