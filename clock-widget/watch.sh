#!/bin/bash

# Script de watch para macOS - recompila e instala automáticamente

echo "🔍 Vigilando cambios en los archivos..."
echo "Presiona Ctrl+C para detener"
echo ""

while true; do
    # Buscar archivos modificados en los últimos 2 segundos
    CHANGED=$(find app/src -type f \( -name "*.kt" -o -name "*.xml" \) -newermt "2 seconds ago" 2>/dev/null | wc -l)
    
    if [ "$CHANGED" -gt 0 ]; then
        clear
        echo "📝 Cambios detectados..."
        echo ""
        
        # Compilar
        echo "🔨 Compilando..."
        ./gradlew clean assembleDebug 2>&1 | tail -10
        
        if [ $? -eq 0 ]; then
            echo "✅ Compilación exitosa"
            echo ""
            echo "📱 Instalando en emulador..."
            ./gradlew installDebug 2>&1 | tail -5
            
            if [ $? -eq 0 ]; then
                echo "✅ ¡Widget actualizado en el emulador!"
            else
                echo "❌ Error instalando"
            fi
        else
            echo "❌ Error compilando"
        fi
        
        echo ""
        echo "🔍 Vigilando cambios..."
        sleep 3
    fi
    
    sleep 1
done
