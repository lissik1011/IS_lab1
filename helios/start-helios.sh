#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
WILDFLY_HOME=${WILDFLY_HOME:-/home/studs/s466560/Web/Lab2/Wildfly/wildfly-38.0.0.Final}
[[ -f "$WILDFLY_HOME/bin/standalone.sh" ]] || { echo 'WildFly 38 не найден; задайте WILDFLY_HOME.' >&2; exit 1; }
command -v java >/dev/null || { echo 'Нужна Java 17.' >&2; exit 1; }
case "${1:-direct}" in
    direct)
        default_offset=10002
        address='https://se.ifmo.ru/~s466560/is/lab1/'
        ;;
    tunnel)
        default_offset=10003
        address='http://127.0.0.1:18083/book-creature/'
        ;;
    *)
        echo 'Использование: bash start-helios.sh [direct|tunnel]' >&2
        exit 1
        ;;
esac
offset=${WILDFLY_PORT_OFFSET:-$default_offset}
port=$((8080 + offset))
java PrepareHelios.java --check-port "$port"
if [[ -z "${BOOK_DB_PASSWORD:-}" ]]; then
    read -rsp 'Пароль PostgreSQL: ' BOOK_DB_PASSWORD
    echo
    export BOOK_DB_PASSWORD
fi
[[ -n "$BOOK_DB_PASSWORD" ]] || { echo 'Пароль не введён.' >&2; exit 1; }
tmpdir=$(mktemp -d "${TMPDIR:-/tmp}/book-creature.XXXXXXXX")
trap 'rm -rf -- "$tmpdir"' EXIT
java PrepareHelios.java "$WILDFLY_HOME" "$tmpdir" "$PWD/book-creature.war" --migrate-db
export JBOSS_MODULEPATH="$tmpdir/modules:$WILDFLY_HOME/modules"
echo "Откройте $address после развёртывания WAR."
echo "Внутренний порт WildFly: $port. Для остановки нажмите Ctrl+C."
bash "$WILDFLY_HOME/bin/standalone.sh" -b 127.0.0.1 -bmanagement 127.0.0.1 -Djboss.server.base.dir="$tmpdir/standalone" -Djboss.http.port=8080 -Djboss.socket.binding.port-offset="$offset"
