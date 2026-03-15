#!/bin/bash
# Utilidad: extrae un campo de JSON recibido por stdin
# Uso: echo '{"a":{"b":"c"}}' | json-get.sh 'tool_input.file_path'
node -e "
const o=JSON.parse(require('fs').readFileSync(0,'utf8'));
const v=process.argv[1].split('.').reduce((a,k)=>a?.[k],o);
console.log(v??'');
" "$1"
