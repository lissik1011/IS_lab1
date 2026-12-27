#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

api=data/jakarta.jakartaee-web-api-10.0.0.jar
[[ -f "$api" ]] || {
    echo "Не найден $api" >&2
    exit 1
}

mkdir -p build/classes build/libs
rm -rf build/classes build/war
mkdir -p build/classes build/war/WEB-INF/classes

mapfile -d '' sources < <(find src/main/java -name '*.java' -print0)
javac --release 17 -encoding UTF-8 -cp "$api" -d build/classes "${sources[@]}"

cp -a src/main/webapp/. build/war/
cp -a build/classes/. build/war/WEB-INF/classes/
cp -a src/main/resources/. build/war/WEB-INF/classes/
jar --create --file build/libs/book-creature.war -C build/war .

echo "Готово: build/libs/book-creature.war"

if [[ "${1:-}" == "--helios" ]]; then
    mkdir -p build/war/helios-libs helios/direct_acc helios/tunnel_acc
    cp data/eclipselink-4.0.2.jar data/postgresql-42.7.7.jar build/war/helios-libs/
    jar --create --file helios/tunnel_acc/book-creature.war -C build/war .
    echo "Готово: helios/tunnel_acc/book-creature.war"

    cp helios/jboss-web.xml build/war/WEB-INF/
    cp helios/polling/live-updates.xhtml build/war/WEB-INF/
    cp helios/polling/polling.js build/war/resources/js/
    sed '/<param-name>jakarta[.]faces[.]ENABLE_WEBSOCKET_ENDPOINT<\/param-name>/{n;s/>true</>false</;}' \
        src/main/webapp/WEB-INF/web.xml > build/war/WEB-INF/web.xml
    rm build/war/WEB-INF/classes/ru/itmo/bookcreature/web/CreatureNotifications.class
    jar --create --file helios/direct_acc/book-creature.war -C build/war .
    echo "Готово: helios/direct_acc/book-creature.war"
fi
