#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

[[ -f .local/wildfly/bin/standalone.sh ]] || {
    echo 'Сначала: python scripts/setup-server.py'
    exit 1
}
[[ -f build/libs/book-creature.war ]] || {
    echo 'Сначала: bash scripts/build.sh'
    exit 1
}

export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk}"
export BOOK_DB_HOST="${BOOK_DB_HOST:-127.0.0.1}"
export BOOK_DB_PORT="${BOOK_DB_PORT:-5432}"

if [[ -z "${BOOK_DB_PASSWORD:-}" ]]; then
    read -rsp 'Пароль PostgreSQL для WildFly: ' BOOK_DB_PASSWORD
    echo
    export BOOK_DB_PASSWORD
fi

if ! PGPASSWORD="$BOOK_DB_PASSWORD" PGCONNECT_TIMEOUT=5 psql -X -w -q -t -A \
    -h "$BOOK_DB_HOST" -p "$BOOK_DB_PORT" -U s466560 -d studs \
    -c 'select 1' >/dev/null; then
    echo 'Не удалось подключиться к PostgreSQL. Проверьте SSH-туннель и пароль БД пользователя s466560.' >&2
    echo 'Это пароль из ~/.pgpass на Helios, а не пароль входа в приложение.' >&2
    exit 1
fi

deployment_dir=.local/wildfly/standalone/deployments
# A failed marker asks the scanner to retry; keep only one request for this WAR.
rm -f "$deployment_dir/book-creature.war.failed" "$deployment_dir/book-creature.war.dodeploy"
cp build/libs/book-creature.war "$deployment_dir/book-creature.war"
touch "$deployment_dir/book-creature.war.dodeploy"

echo 'Приложение: http://localhost:8080/book-creature/index.xhtml'
exec bash .local/wildfly/bin/standalone.sh -b 127.0.0.1 -bmanagement 127.0.0.1
