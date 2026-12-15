# Практика 2 — запуск

Java 17+, IntelliJ IDEA, Maven (встроенный Maven IDEA подходит). База данных не нужна. Порт 8085. Старый проект остановите перед запуском нового.

## IntelliJ IDEA (без mvn в PATH)
1. Распакуйте ZIP, откройте evolution-demo/pom.xml как проект. Дождитесь загрузки Maven.
2. Run → Edit Configurations → Application (main class demo.Application).
3. Environment variables: `USER_PASSWORD=User12345!;ADMIN_PASSWORD=Admin12345!`.
4. Run. Откройте http://localhost:8085.
5. Тесты: Maven tool window → Lifecycle → verify (или запустить классы тестов в IDEA).

## Терминал (если Maven установлен)
```powershell
$env:USER_PASSWORD = 'User12345!'
$env:ADMIN_PASSWORD = 'Admin12345!'
mvn spring-boot:run
```

## Защита
user1 / User12345!, user2 / User12345!, admin / Admin12345!.
На сайте сравните v1 и v2 по ID 1: item строка / объект. Заголовки v1: Deprecation, Sunset, Link. Создайте запись в v2 и проверьте её по ID в v1. user2 по ID 1 получает 403; анонимный запрос получает 401; пустое имя товара — 400. ADMIN может удалить запись, USER нет. Удаление ID 1 показывайте в конце.

## k6 (на Windows установите через официальный установщик или winget, если доступен)
В IDEA для первого запуска добавьте `OPTIMIZED=false` в Environment variables (помимо двух паролей), запустите сервис. Во втором терминале:
```powershell
$env:USER_PASSWORD = 'User12345!'
k6 run load-test.js
```
Сохраните вывод (p95, p99, http_reqs/s, http_req_failed). Остановите сервис, измените OPTIMIZED=true, запустите снова и повторите k6. Заполните docs/evolution.md. Оба запуска: 100 VU, 60 секунд, одинаковые данные и машина. BCrypt может стать основным ограничением; не выдавайте непрошедшие thresholds за успех.

## Файлы
- docs/evolution.md — сценарии качества и таблица измерений.
- docs/adr/0001-item-object.md — ADR.
- OrderStorage.java — индекс и два режима чтения.
- Order.java — expand/migrate.
- OrderV1Controller.java / OrderV2Controller.java — версии.
- ArchitectureTest.java — правила архитектуры.
- SecurityTest.java — исходные тесты без изменений.
- EvolutionTest.java — новые тесты API.
- load-test.js — k6.

Git: исходный удалённый репозиторий не предоставлен. В своём репозитории после объединения практики 1 с main создайте ветку `git switch -c evolution-v2`, перенесите изменения, сделайте commit, push и PR. Не заменяйте историю репозитория новым git init.
