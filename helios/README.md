# Два варианта запуска на Helios

| Комплект | Каталог на Helios | Адрес в браузере | Обновление |
| --- | --- | --- | --- |
| `direct_acc` | `~/IS/Lab1/direct_acc` | [Публичный сайт](https://se.ifmo.ru/~s466560/is/lab1/) | Запрос JSF Ajax раз в 1,5 секунды на открытой вкладке списка или карточки |
| `tunnel_acc` | `~/IS/Lab1/tunnel_acc` | [Адрес через туннель](http://127.0.0.1:18083/book-creature/) | Уведомления WebSocket от WildFly |

Для пересборки обоих WAR выполните `bash scripts/build.sh --helios` из каталога
`book-creature`. Комплекты используют WildFly 38, Java 17 и общую базу `studs`
со схемой `s466560`. При запуске скрипт запросит пароль PostgreSQL и добавит
столбец `revision`, если его ещё нет. Для входа используйте аккаунт приложения.

## Публичный вариант

На ноутбуке:

```bash
cd /home/lis/ITMO/IS/labs/lab1/book-creature
ssh -p 2222 s466560@helios.cs.ifmo.ru 'mkdir -p ~/IS/Lab1/direct_acc'
scp -P 2222 helios/direct_acc/book-creature.war helios/start-helios.sh \
  helios/PrepareHelios.java s466560@helios.cs.ifmo.ru:IS/Lab1/direct_acc/
```

Остановите текущий WildFly лабораторной, который занимает порт 18082, в его
терминале через Ctrl+C. На Helios:

```bash
bash ~/IS/Lab1/direct_acc/start-helios.sh
```

Публичный PHP-маршрут уже обращается к `127.0.0.1:18082`. После развёртывания
WAR откройте [публичный сайт](https://se.ifmo.ru/~s466560/is/lab1/). Чтобы проверить
опрос, откройте одну карточку в двух вкладках, измените объект из одной вкладки
и вернитесь к карточке. На видимой вкладке JSF обновит данные по следующему запросу.

Если PHP-маршрут нужно восстановить, его файлы лежат в `helios/public_html/is/lab1`.
Обе PHP-страницы используют порт 18082. Команда копирования с ноутбука:

```bash
scp -P 2222 -r helios/public_html/is/lab1 s466560@helios.cs.ifmo.ru:public_html/is/
```

## Вариант через SSH-туннель

На ноутбуке:

```bash
cd /home/lis/ITMO/IS/labs/lab1/book-creature
ssh -p 2222 s466560@helios.cs.ifmo.ru 'mkdir -p ~/IS/Lab1/tunnel_acc'
scp -P 2222 helios/tunnel_acc/book-creature.war helios/start-helios.sh \
  helios/PrepareHelios.java s466560@helios.cs.ifmo.ru:IS/Lab1/tunnel_acc/
```

В отдельном терминале Helios запустите WildFly на порту 18083:

```bash
bash ~/IS/Lab1/tunnel_acc/start-helios.sh tunnel
```

В другом терминале ноутбука откройте туннель:

```bash
ssh -p 2222 -N -o ExitOnForwardFailure=yes \
  -L 127.0.0.1:18083:127.0.0.1:18083 s466560@helios.cs.ifmo.ru
```

Откройте [адрес через туннель](http://127.0.0.1:18083/book-creature/).
После входа в приложении проверьте соединение со статусом `101` в Network → WS.
Оставьте список или карточку открытыми и измените существо из второго сеанса,
который также открыт по адресу через туннель.

У двух экземпляров WildFly разные порты, поэтому они могут работать одновременно.
Данные и аккаунты общие. Уведомления WebSocket отправляет тот экземпляр WildFly,
через который сделано изменение. Для демонстрации WebSocket открывайте оба
сеанса через туннель. Публичный опрос увидит и изменения, сделанные через туннель.

Каждый стартовый скрипт создаёт временную конфигурацию WildFly и удаляет её при
штатной остановке. Для остановки каждого экземпляра нажмите Ctrl+C в его
терминале. Если WildFly установлен в другом месте, задайте `WILDFLY_HOME`
при запуске скрипта.
