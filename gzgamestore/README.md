# Магазин ігор (gz11, gz12, pz13, gz14, pz15, gz21)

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

## База даних (gz21)

Дані зберігаються в PostgreSQL через Spring Data JPA і переживають перезапуск.

1. Підняти базу: `docker compose up -d` (образ `postgres:16-alpine`, дані в томі).
2. Запустити `GamestoreApplication` під Java 21.
3. Створити запис через `curl` (див. `requests.md`), перезапустити застосунок і перевірити,
   що запис лишився. Перевірка в базі:
   `docker exec -it gamestore-db psql -U gamestore -d gamestore -c "SELECT * FROM games;"`

Як влаштовано:
- `Game` це `@Entity` (таблиця `games`, колонка `release_year`, бо `year` схоже на зарезервоване слово).
- `GameRepository` це інтерфейс на межі шару. `JpaGameRepositoryAdapter` (`@Primary`) делегує
  Spring Data репозиторію `GameJpaRepository`. `InMemoryGameRepository` лишилась під `@Profile("inmemory")`.
- Сервіс і контролер не змінювались.
- `GameSeeder` лишився лише для профілю `inmemory`; у базу початкові дані кладе Liquibase (gz22).
- `GameRepositoryIntegrationTest` іде проти реального Postgres через Testcontainers
  (потрібен запущений Docker).


## Тести

Запуск: `mvn test` або через IntelliJ (ПКМ на `src/test` → Run). Потрібна Java 21.

### Що покрито

`GameServiceImplTest` (Mockito, репозиторій підмінено через `mock()`):

| Сценарій | Тест |
|---|---|
| `findById` існуючої гри | `findById_returnsGame` |
| `findById` неіснуючої гри кидає виняток | `findById_throwsWhenNotFound` |
| `findAll` із фільтром за жанром викликає `findByGenre` | `findAll_withGenre_usesGenreFilter` |
| `create` призначає id і зберігає | `create_assignsIdFromRepository` |
| `update` неіснуючої гри кидає виняток | `update_throwsWhenNotFound` |
| `delete` неіснуючої гри кидає виняток | `delete_throwsWhenNotFound` |

`GameControllerTest` (`@WebMvcTest` + `MockMvc`, сервіс підмінено через `@MockitoBean`):

| Операція | Сценарії |
|---|---|
| `GET /api/games` | 200 і поле `title` |
| `GET /api/games/{id}` | 200 з деталями; 404 зі структурованим тілом |
| `POST /api/games` | 201; 400 для невалідного тіла (`details` — масив) |
| `PUT /api/games/{id}` | 200; 404 |
| `DELETE /api/games/{id}` | 204; 404 |

### Що не покрито і чому

- Успішні `update` і `delete` у сервісі, а також `findAll` без фільтра й фільтр за платформою
  на рівні сервісу: не дійшли руки, логіка проста.
- `InMemoryGameRepository`, `GameMapper` і `GameSeeder` окремих тестів не мають, їх
  опосередковано перевіряють тести сервісу.
- Фільтри `?genre=` і `?platform=` на рівні контролера не перевірені.
- Валідація лише для `POST`; для `PUT` окремого тесту на 400 немає.
- Наскрізного тесту із запуском усього застосунку (`@SpringBootTest`) немає.
