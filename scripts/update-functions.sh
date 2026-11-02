#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

PGOPTIONS='-c search_path=s466560' psql -X \
    -h "${BOOK_DB_HOST:-127.0.0.1}" \
    -p "${BOOK_DB_PORT:-5432}" \
    -U s466560 -d studs -W -1 -v ON_ERROR_STOP=1 \
    -f db/migrate.sql -f db/functions.sql
