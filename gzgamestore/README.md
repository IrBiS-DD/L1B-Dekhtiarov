# Магазин ігор (gz11, gz12, pz13, gz14, pz15, gz21, gz22, pz23, gz24, pz25, pz26, gz31)

Spring Boot 3.4, Java 21, Maven. Тільки backend. Проєкт росте від заняття до заняття.

Ендпоінти:
- `GET /api/games` — перелік, необов'язкові фільтри `?genre=` (gz12) і `?platform=` (pz13)
- `GET /api/games/page` — сторінка з сортуванням: `?page=0&size=5&sort=price,desc` (gz22);
  необов'язковий фільтр `?developer=` (pz23)
- `GET /api/games/search?q=` — повнотекстовий пошук за назвою й описом (gz24)
- `GET /api/games/{id}/comments` — коментарі до гри, найновіші спершу (gz24, MongoDB)
- `POST /api/games/{id}/comments` — додати коментар, 201 / 400 / 404 (gz24, MongoDB)
- `GET /api/games/cheap` — ігри з SQL-view `cheap_games` (pz23)
- `GET /api/games/count?developer=` — кількість ігор розробника через збережену функцію (pz23)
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

## Liquibase і пагінація (gz22)

Схему та початкові дані тепер створюють міграції Liquibase, а Hibernate лише перевіряє
відповідність (`ddl-auto: validate`).

Файли в `src/main/resources/db/changelog/`:
- `db.changelog-master.yaml` підключає зміни;
- `changes/001-create-games.yaml` створює таблицю `games`;
- `changes/002-seed-games.yaml` додає 20 ігор і зсуває лічильник id (`RESTART WITH 21`);
- `changes/003-add-more-games.yaml` окремим changeSet додає ще 3 гри (`RESTART WITH 24`).

Перевірка на чистій базі:
```bash
docker compose down -v
docker compose up -d
```
Запустити застосунок і подивитися журнал виконаних змін:
`docker exec -it gamestore-db psql -U gamestore -d gamestore -c "SELECT id, author, filename FROM databasechangelog ORDER BY orderexecuted;"`

Що станеться, якщо змінити вже застосований changeSet: Liquibase зберігає контрольну суму
(md5) кожного виконаного changeSet у таблиці `DATABASECHANGELOG`. Після правки суми не збігаються,
і застосунок не стартує з помилкою про невідповідність контрольної суми (checksum). Застосовані зміни
редагувати не можна, треба додавати новий changeSet. Другий замок, `DATABASECHANGELOGLOCK`, не дає
двом екземплярам застосунку мігрувати базу одночасно.

Пагінація: `GET /api/games/page?page=0&size=5&sort=price,desc`. Spring збирає `Pageable` із
параметрів `page` (з 0), `size` (типово 20) і `sort=поле,asc|desc`. Репозиторій повертає `Page<Game>`,
а назовні віддається вузький `PageDto` (`content`, `page`, `size`, `totalElements`, `totalPages`).

## Практична 2.3: фільтр, VIEW і збережена функція

- Фільтр за розробником на пагінованому ендпоінті: похідний метод
  `findByDeveloperContainingIgnoreCase(String, Pageable)` повертає `Page<Game>`.
- `changes/004-create-view-cheap-games.yaml` створює view `cheap_games` (ігри дешевші за 250).
  Читається нативним `@Query` з проєкцією `CheapGameView`.
- `changes/005-create-function-count-by-developer.yaml` створює функцію
  `count_games_by_developer(varchar)`. Викликається нативним `@Query("SELECT count_games_by_developer(:developer)")`.
- Інтеграційні тести з Testcontainers чистять базу перед кожним тестом (`@BeforeEach`),
  перевіряють сторінки на 25 записах (`size=10` дає 10 елементів, `totalElements=25`, `totalPages=3`),
  сортування, фільтр, view і функцію.

Page і Slice: `Page` знає загальну кількість записів і сторінок (робить додатковий count-запит),
`Slice` знає лише, чи є наступний зріз, тому легший для великих наборів.

## FTS і MongoDB (gz24)

Запуск баз: `docker compose up -d` піднімає PostgreSQL і MongoDB (`mongo:7`).

### Повнотекстовий пошук (FTS)

- `changes/006-add-fts-search-vector.yaml` додає в `games` колонку `search_vector` типу `tsvector`,
  заповнює її з `title` і `description`, створює GIN-індекс і тригер, що оновлює вектор при
  `INSERT` і `UPDATE`. У сутність `Game` ця колонка не додана: вона суто в БД.
- Конфігурація `'simple'`: без мовного стемінгу (для української вбудованої конфігурації немає).
- Запит: `search_vector @@ plainto_tsquery('simple', :q)`, сортування за `ts_rank` (релевантність).
  Проходить через усі шари: `GameRepository.searchFullText` → `GameService.search` → `GET /api/games/search`.
- Чому не `LIKE`: `LIKE '%слово%'` не використовує індекс, не знає про слова й форми та не ранжує.
  FTS розбиває текст на лексеми, шукає за індексом і сортує за релевантністю.

### Коментарі в MongoDB

- `Comment` (`@Document("comments")`): `id`, `gameId`, `author`, `rating` (1..5), `text`, `createdAt`.
  `CommentRepository extends MongoRepository<Comment, String>` із похідним методом
  `findByGameIdOrderByCreatedAtDesc`.
- Сервіс перед додаванням і читанням перевіряє, що гра існує в PostgreSQL (інакше 404).
  Це узгодженість між двома сховищами на боці застосунку: зовнішнього ключа між ними немає.
  Обмеження: якщо гру видалити, її коментарі в Mongo залишаться, бо автоматичного каскаду немає.
- Чому коментарі в Mongo, а не в Postgres: це окремі самодостатні документи без складних зв'язків
  і JOIN, їх багато, вони постійно додаються і читаються списком за `gameId`. Схема гнучка
  (можна додати лайки, відповіді, теги без міграцій). Каталог ігор залишається в PostgreSQL,
  бо потрібні таблиці, транзакції, типи й пошук. Це приклад polyglot persistence: кожне сховище
  для того, для чого воно краще.

## Практична 2.5: тести репозиторію на @DataJpaTest

`GameJpaRepositoryDataJpaTest` перевіряє запити на рівні бази, не піднімаючи весь застосунок:
- `@DataJpaTest` обмежує контекст JPA-компонентами й репозиторіями;
- за замовчуванням він підставляє вбудовану БД у пам'яті, тому `@AutoConfigureTestDatabase(replace = NONE)`
  вимикає її, і тести йдуть проти реального PostgreSQL (`postgres:16-alpine` через Testcontainers
  і `@ServiceConnection`);
- кожен тест виконується в транзакції, яка відкочується після нього, а `@BeforeEach` очищає таблицю,
  тож тести автономні й не залежать від стартових даних Liquibase.

Що перевіряється: пошук знаходить за словом, а не за підрядком (`space` не знаходить `Spaceship`);
кілька слів у запиті звужують результат; релевантніший запис іде першим (`ts_rank`); сторінка має
потрібний розмір і метадані (25 записів, `size=10`: 10 елементів, `totalElements=25`);
сортування за ціною; фільтр за розробником із пагінацією.

### N+1

У нашої сутності немає зв'язків між таблицями (розробник це поле-рядок, а не окрема сутність),
тому проблема N+1 тут не виникає. Якби `Game` мав `@ManyToOne` на окрему сутність `Developer`, то
перелік із лінивим завантаженням давав би 1 запит на список і ще N запитів на розробників. Це
виправляють завантаженням зв'язку разом зі списком: `@EntityGraph(attributePaths = {"developer"})`
на методі репозиторію або `JOIN FETCH` у `@Query`. Тоді Hibernate робить один запит із `JOIN`.

## Практична 2.6: CRUD коментарів і вкладені документи

- `PUT /api/comments/{commentId}` змінює коментар, `DELETE /api/comments/{commentId}` видаляє
  (404, якщо такого немає). Разом зі створенням і читанням це повний CRUD.
- `POST /api/comments/{commentId}/replies` додає відповідь. Відповіді лежать масивом `replies`
  всередині документа коментаря, тому не потрібні окрема таблиця й `JOIN`.
- `GET /api/comments?replyAuthor=` шукає за вкладеним полем похідним методом `findByRepliesAuthor`.
- `CommentApiIntegrationTest` іде проти реального MongoDB у Testcontainers, чистить колекцію перед
  кожним тестом і запускає методи у випадковому порядку.

## Пошук через OpenSearch (gz31)

`docker compose up -d` тепер піднімає ще й OpenSearch (порт 9200). Застосунок стартує після того,
як рушій готовий (приблизно хвилина). Без нього можна запустити з `GAMESTORE_OPENSEARCH_ENABLED=false`,
тоді пошук `mode=opensearch` повертає порожній список.

- `GameSearchIndex` це інтерфейс, `OpenSearchGameIndex` його реалізація на клієнті `opensearch-java`,
  `NoOpGameSearchIndex` заглушка. Сервіс залежить лише від інтерфейсу.
- Індекс `games` заповнюється при старті, а далі оновлюється при створенні, зміні й видаленні гри.
- `GET /api/games/search?q=&mode=opensearch` робить `multi_match` по назві й опису (назва важить
  удвічі більше). Рушій віддає id у порядку релевантності, а картки беруться з PostgreSQL у тому ж порядку.
- Обмеження: якщо запис в індекс не вдався, а гра вже збережена в базі, сховища розійдуться
  до наступного запуску.

### Postgres FTS vs OpenSearch: коли що

| | Postgres FTS | OpenSearch |
|---|---|---|
| Де живе пошук | у самій БД | окремий сервіс |
| Релевантність і масштаб | достатньо на помірних обсягах | краща, розрахований на великі обсяги |
| Підсвітка, фасети, автодоповнення | обмежено, вручну | з коробки |
| Узгодженість даних | завжди, бо одне сховище | дані треба синхронізувати |
| Інфраструктура | вже є Postgres | ще один сервіс і пам'ять під нього |

Для цього магазину з кількома десятками ігор достатньо Postgres FTS. OpenSearch знадобився б,
якби каталог сильно виріс і були потрібні фільтри з лічильниками, підсвітка чи пошук під час набору.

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
