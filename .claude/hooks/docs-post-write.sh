#!/bin/bash
# Hook PostToolUse: Se ejecuta tras Write/Edit en docs/**
# Actualiza symlinks en docs/current/ automáticamente.

set -e

INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | node -e "let d='';process.stdin.on('data',c=>d+=c);process.stdin.on('end',()=>{try{console.log(JSON.parse(d).tool_input?.file_path||'')}catch{console.log('')}})" 2>/dev/null)

# Solo procesar archivos en docs/ (ignorar docs/current/ para evitar loops)
if [[ -z "$FILE_PATH" ]] || [[ ! "$FILE_PATH" =~ /docs/ ]] || [[ "$FILE_PATH" =~ /docs/current/ ]]; then
  exit 0
fi

# Obtener directorio del proyecto desde el path del archivo
PROJECT_DIR=$(echo "$FILE_PATH" | sed 's|/docs/.*||')

# Ejecutar script de actualización de symlinks
if [[ -x "${PROJECT_DIR}/scripts/update-doc-symlinks.sh" ]]; then
  "${PROJECT_DIR}/scripts/update-doc-symlinks.sh" > /dev/null 2>&1
fi

exit 0
