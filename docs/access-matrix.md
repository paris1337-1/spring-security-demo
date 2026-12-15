# Қолжетімділік матрицасы
| Әдіс | Жол | Анонимді | USER | ADMIN | Иесі |
|---|---|---|---|---|---|
| POST | /api/auth/register | Иә | Иә | Иә | Жоқ |
| GET | /api/orders | Жоқ | Өз жазбалары | Барлығы | Иә |
| GET | /api/orders/{id} | Жоқ | Өз жазбасы | Барлығы | Иә |
| POST | /api/orders | Жоқ | Иә | Иә | Аутентификациядан |
| DELETE | /api/orders/{id} | Жоқ | Жоқ | Иә | ADMIN |
| GET | /actuator/health, /actuator/info | Иә | Иә | Иә | Жоқ |
| GET | /actuator/env | Жоқ | Жоқ | Жоқ | Жоқ |
| GET | /, /index.html | Иә | Иә | Иә | Жоқ |
HTTP Basic таңдалды; /api/auth/login қажет емес. Жауапта пароль, хеш және ішкі құпия өрістер жоқ.

Практика 2: `/api/v1/orders` және `/api/v2/orders` үшін `/api/orders` жолындағы ережелер бірдей. v1 және v2 GET by ID — иесі немесе ADMIN; POST — USER/ADMIN (иесі authentication арқылы); DELETE — ADMIN.
