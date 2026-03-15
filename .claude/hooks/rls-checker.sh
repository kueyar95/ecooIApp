#!/bin/bash
# PostToolUse Edit|Write: Verifica RLS y org_id en migraciones y queries Prisma
HOOK_DIR="$(cd "$(dirname "$0")" && pwd)"
INPUT=$(cat)
FILE_PATH=$(echo "$INPUT" | "$HOOK_DIR/json-get.sh" 'tool_input.file_path')

# No validar si el archivo no existe
if [[ ! -f "$FILE_PATH" ]]; then
  exit 0
fi

# === Caso 1: Migraciones SQL ===
if [[ "$FILE_PATH" =~ migrations/.*\.sql$ ]]; then
  # Buscar CREATE TABLE sin org_id
  # Tablas de sistema excluidas (no necesitan org_id)
  SYSTEM_TABLES="migrations|_prisma_migrations|sessions|roles|permissions"

  TABLES_CREATED=$(grep -iE "CREATE TABLE" "$FILE_PATH" 2>/dev/null | grep -viE "($SYSTEM_TABLES)" || true)

  if [[ -n "$TABLES_CREATED" ]]; then
    # Verificar que haya org_id en el archivo
    HAS_ORG_ID=$(grep -c "org_id" "$FILE_PATH" 2>/dev/null || echo "0")
    HAS_RLS=$(grep -ciE "ROW LEVEL SECURITY|CREATE POLICY" "$FILE_PATH" 2>/dev/null || echo "0")

    if [[ "$HAS_ORG_ID" -eq 0 ]]; then
      echo "ALERTA RLS: Migración crea tablas pero NO incluye columna org_id:" >&2
      echo "$TABLES_CREATED" >&2
      echo "Toda tabla con datos de tenant DEBE tener org_id + RLS policy." >&2
      exit 2
    fi

    if [[ "$HAS_RLS" -eq 0 ]]; then
      echo "ALERTA RLS: Migración incluye org_id pero NO define RLS policy." >&2
      echo "Agrega: ALTER TABLE ... ENABLE ROW LEVEL SECURITY;" >&2
      echo "Y: CREATE POLICY tenant_isolation ON ... USING (org_id = current_setting('app.current_org_id')::uuid);" >&2
      exit 2
    fi
  fi
fi

# === Caso 2: Schema Prisma ===
if [[ "$FILE_PATH" =~ schema\.prisma$ ]]; then
  # Buscar modelos nuevos sin org_id
  # Extraer modelos que no tienen org_id
  MODELS_WITHOUT_ORG=$(awk '/^model [A-Z]/{name=$2; has_org=0} /org_id/{has_org=1} /^}/ && !has_org && name{print name; name=""}' "$FILE_PATH" 2>/dev/null || true)

  # Filtrar modelos de sistema
  SYSTEM_MODELS="Session|Role|Permission|Migration"
  FILTERED=$(echo "$MODELS_WITHOUT_ORG" | grep -vE "^($SYSTEM_MODELS)$" | grep -v '^$' || true)

  if [[ -n "$FILTERED" ]]; then
    echo "ALERTA RLS: Modelos Prisma sin org_id:" >&2
    echo "$FILTERED" >&2
    echo "Todo modelo con datos de tenant necesita org_id." >&2
    # No bloquear, solo avisar (schema.prisma está protegido por protect-files.sh)
  fi
fi

exit 0
