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
