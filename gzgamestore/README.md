# Магазин ігор (gz11, gz12, pz13, gz14)

Spring Boot 3.4, Java 21, Maven. Тільки backend. Проєкт росте від заняття до заняття.

Ендпоінти:
- `GET /api/games` — перелік, необов'язкові фільтри `?genre=` (gz12) і `?platform=` (pz13)
- `GET /api/games/{id}` — одна гра
- `POST /api/games` — створити, 201 (gz12)
- `PUT /api/games/{id}` — оновити, 200 / 404 (gz12)
- `DELETE /api/games/{id}` — видалити, 204 / 404 (gz12)

Помилки (gz14) повертаються в єдиному форматі `ErrorResponse` (`status`, `error`,
`message`, `details`): 404 для неіснуючого id, 400 для невалідного тіла запиту
(порожні назва чи розробник, ціна не додатна).

Запуск: клас `GamestoreApplication`. Приклади запитів у `requests.md`.

## Тести

Запуск: `mvn test` або через IntelliJ (ПКМ на `src/test` → Run).

- `GameServiceImplTest` (Mockito): пошук за id, 404 для неіснуючого id, фільтр за жанром,
  створення, оновлення і видалення неіснуючої гри.
- `GameControllerTest` (`@WebMvcTest` + `MockMvc`): перелік, 404 зі структурованим тілом,
  400 для невалідного тіла.
