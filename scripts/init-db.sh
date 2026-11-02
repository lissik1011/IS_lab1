#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

export PGHOST="${BOOK_DB_HOST:-127.0.0.1}"
export PGPORT="${BOOK_DB_PORT:-5432}"
export PGDATABASE=studs PGUSER=s466560
export PGOPTIONS='-c search_path=s466560'

if [[ -z "${PGPASSWORD:-}" ]]; then
    read -rsp 'Пароль PostgreSQL (не сохраняется в файле): ' PGPASSWORD
    echo
    export PGPASSWORD
fi

export PGCONNECT_TIMEOUT=5

psql -X -w -v ON_ERROR_STOP=1 \
    -c 'select current_user,current_database(),current_schema(),inet_server_addr();'

psql -X -w -1 -v ON_ERROR_STOP=1 \
    -c "DO \$\$
        BEGIN
            IF current_schema() IS DISTINCT FROM 's466560'
               OR NOT has_schema_privilege(current_user, 's466560', 'CREATE') THEN
                RAISE EXCEPTION 'Нет доступа к созданию таблиц в схеме s466560';
            END IF;

            IF EXISTS (
                SELECT 1
                FROM pg_class c
                JOIN pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 's466560'
                  AND c.relname IN ('book_creature', 'magic_city', 'ring', 'coordinates')
            ) OR EXISTS (
                SELECT 1
                FROM pg_proc p
                JOIN pg_namespace n ON n.oid = p.pronamespace
                WHERE n.nspname = 's466560'
                  AND p.proname IN (
                      'count_attack_level_greater',
                      'creatures_with_ring_weight_less',
                      'remove_hobbit_rings',
                      'destroy_elf_cities'
                  )
            ) THEN
                RAISE EXCEPTION 'В схеме уже есть объекты с именами этой лабораторной; остановлено без изменений';
            END IF;
        END;
        \$\$;" \
    -f db/schema.sql -f db/functions.sql \
    -c 'select count(*) as creatures from book_creature;'

echo 'Таблицы и функции созданы в схеме s466560.'
