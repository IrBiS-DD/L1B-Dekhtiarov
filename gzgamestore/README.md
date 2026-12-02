# Магазин ігор (gz11, gz12, pz13)

Spring Boot 3.4, Java 21, Maven. Тільки backend. Проєкт росте від заняття до заняття.

Ендпоінти:
- `GET /api/games` — перелік, необов'язковий фільтри `?genre=` (gz12) і `?platform=` (pz13)
- `GET /api/games/{id}` — одна гра
- `POST /api/games` — створити, 201 (gz12)
- `PUT /api/games/{id}` — оновити, 200 / 404 (gz12)
- `DELETE /api/games/{id}` — видалити, 204 / 404 (gz12)

Запуск: клас `GamestoreApplication`. Приклади запитів у `requests.md`.
