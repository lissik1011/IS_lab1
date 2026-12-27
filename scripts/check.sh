#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

python - <<'PY'
from urllib.request import urlopen

url = 'http://127.0.0.1:8080/book-creature/login.xhtml'
with urlopen(url, timeout=15) as response:
    page = response.read().decode('utf-8')
    if (
        response.status != 200
        or 'Войти' not in page or 'Зарегистрироваться' not in page
        or 'jakarta.faces.ViewState' not in page
    ):
        raise SystemExit('Страница входа не прошла проверку JSF')
    print('HTTP 200: страница входа отрендерена JSF. Список проверяйте после входа в браузере.')
PY

psql -X \
    -h "${BOOK_DB_HOST:-127.0.0.1}" \
    -p "${BOOK_DB_PORT:-5432}" \
    -U s466560 -d studs -v ON_ERROR_STOP=1 \
    -c "select current_user, current_database();
        select count(*) as creatures from s466560.book_creature;
        select data_type as creature_id_type
        from information_schema.columns
        where table_schema = 's466560'
          and table_name = 'book_creature'
          and column_name = 'id';
        select s466560.count_attack_level_greater(0);
        select to_regprocedure('s466560.remove_hobbit_rings()') as hobbit_operation;"
