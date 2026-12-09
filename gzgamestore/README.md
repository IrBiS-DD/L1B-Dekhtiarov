# Магазин ігор (gz11, gz12)

Spring Boot 3.4, Java 21, Maven. Тільки backend. Проєкт росте від заняття до заняття.

Ендпоінти:
- `GET /api/games` — перелік, необов'язковий фільтр `?genre=`
- `GET /api/games/{id}` — одна гра
- `POST /api/games` — створити, 201
- `PUT /api/games/{id}` — оновити, 200 / 404
- `DELETE /api/games/{id}` — видалити, 204 / 404

Запуск: клас `GamestoreApplication`. Приклади запитів у `requests.md`.
