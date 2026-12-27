#!/usr/bin/env bash
set -euo pipefail

project='/home/lis/ITMO/ИС/labs/lab1/book-creature'
server="$project/.local/wildfly"
api="$project/data/jakarta.jakartaee-web-api-10.0.0.jar"
friend_ip=26.217.73.240
port=18081

for program in ip java javac jar python3 psql; do
    command -v "$program" >/dev/null || { echo "Не найдена программа: $program" >&2; exit 1; }
done
[[ -f "$server/bin/standalone.sh" && -f "$api" ]] || {
    echo 'Не найден локальный WildFly или Jakarta API проекта.' >&2
    exit 1
}

vpn_ip=${VPN_IP:-}
if [[ -z "$vpn_ip" ]]; then
    vpn_ip=$(ip -4 route get "$friend_ip" 2>/dev/null | awk '{for (i=1; i<=NF; i++) if ($i=="src") {print $(i+1); exit}}' || true)
fi
if [[ ! "$vpn_ip" =~ ^26\.[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo 'Не удалось определить VPN-адрес этого ноутбука автоматически.'
    read -r -p 'Введи свой IPv4-адрес Radmin VPN (не адрес друга): ' vpn_ip
fi
if [[ ! "$vpn_ip" =~ ^26\.[0-9]+\.[0-9]+\.[0-9]+$ ]] || ! ip -o -4 addr show | awk '{print $4}' | cut -d/ -f1 | grep -Fxq "$vpn_ip"; then
    echo 'Этот адрес не найден среди IPv4-адресов ноутбука. Проверь подключение к Radmin VPN.' >&2
    exit 1
fi

export BOOK_DB_HOST="${BOOK_DB_HOST:-127.0.0.1}"
export BOOK_DB_PORT="${BOOK_DB_PORT:-5432}"
if [[ -z "${BOOK_DB_PASSWORD:-}" ]]; then
    read -rsp 'Пароль PostgreSQL: ' BOOK_DB_PASSWORD
    echo
    export BOOK_DB_PASSWORD
fi
if ! PGPASSWORD="$BOOK_DB_PASSWORD" PGCONNECT_TIMEOUT=5 psql -X -w -q -t -A \
    -h "$BOOK_DB_HOST" -p "$BOOK_DB_PORT" -U s466560 -d studs -c 'select 1' >/dev/null; then
    echo 'Нет подключения к БД. Проверь SSH-туннель на порт 5432 и пароль PostgreSQL.' >&2
    exit 1
fi

tmpdir=$(mktemp -d "${TMPDIR:-/tmp}/book-creature-vpn.XXXXXXXX")
trap 'rm -rf -- "$tmpdir"' EXIT
mkdir -p "$tmpdir/standalone" "$tmpdir/standalone/deployments" "$tmpdir/classes" "$tmpdir/war/WEB-INF/classes"
cp -a "$server/standalone/configuration" "$tmpdir/standalone/configuration"
python3 - "$tmpdir/standalone/configuration/standalone.xml" <<'PY'
import re
import sys
from pathlib import Path
path = Path(sys.argv[1])
config = path.read_text()
config = re.sub(r'<deployments>.*?</deployments>', '', config, flags=re.DOTALL)
path.write_text(config)
PY
mapfile -d '' sources < <(find "$project/src/main/java" -name '*.java' -print0)
javac --release 17 -encoding UTF-8 -cp "$api" -d "$tmpdir/classes" "${sources[@]}"
cp -a "$project/src/main/webapp/." "$tmpdir/war/"
cp -a "$tmpdir/classes/." "$tmpdir/war/WEB-INF/classes/"
cp -a "$project/src/main/resources/." "$tmpdir/war/WEB-INF/classes/"
jar --create --file "$tmpdir/standalone/deployments/book-creature.war" -C "$tmpdir/war" .
touch "$tmpdir/standalone/deployments/book-creature.war.dodeploy"

echo "Адрес для друга: http://$vpn_ip:$port/book-creature/login.xhtml"
echo 'Оставь этот терминал открытым; остановка — Ctrl+C.'
bash "$server/bin/standalone.sh" -b "$vpn_ip" -bmanagement 127.0.0.1 \
    -Djboss.server.base.dir="$tmpdir/standalone" \
    -Djboss.http.port=8081 -Djboss.socket.binding.port-offset=10000
