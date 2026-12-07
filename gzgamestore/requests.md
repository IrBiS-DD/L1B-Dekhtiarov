# Запити

Перелік ігор:

```bash
curl http://localhost:8080/api/games
```

Фільтр за жанром:

```bash
curl "http://localhost:8080/api/games?genre=RPG"
```

Фільтр за платформою:

```bash
curl "http://localhost:8080/api/games?platform=PC"
```

Перша сторінка (по 5 ігор, за назвою; нумерація сторінок з 0):

```bash
curl "http://localhost:8080/api/games/page?page=0&size=5&sort=title,asc"
```

Друга сторінка:

```bash
curl "http://localhost:8080/api/games/page?page=1&size=5&sort=title,asc"
```

Сортування за ціною за спаданням:

```bash
curl "http://localhost:8080/api/games/page?size=5&sort=price,desc"
```

Сторінка з фільтром за розробником:

```bash
curl "http://localhost:8080/api/games/page?developer=valve&size=5"
```

Повнотекстовий пошук (FTS) за назвою й описом, найрелевантніші першими:

```bash
curl "http://localhost:8080/api/games/search?q=portal"
```

Пошук за кількома словами (результат звужується, бо слова з'єднані логічним «І»):

```bash
curl "http://localhost:8080/api/games/search?q=space%20adventure"
```

Пошук через OpenSearch (без `mode` працює Postgres FTS):

```bash
curl "http://localhost:8080/api/games/search?q=portal&mode=opensearch"
```

Перевірка самого рушія й кількості документів в індексі:

```bash
curl http://localhost:9200/_cluster/health
```

```bash
curl http://localhost:9200/games/_count
```

Додати коментар до гри (MongoDB, 201):

```bash
curl -i -X POST http://localhost:8080/api/games/1/comments \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":5,"text":"Чудова гра"}'
```

Коментарі до гри, найновіші спершу:

```bash
curl http://localhost:8080/api/games/1/comments
```

Коментар до неіснуючої гри (404):

```bash
curl -i -X POST http://localhost:8080/api/games/999/comments \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":5,"text":"Гри немає"}'
```

Коментар із неправильним рейтингом (400):

```bash
curl -i -X POST http://localhost:8080/api/games/1/comments \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":9,"text":"Забагато зірок"}'
```

Порожній текст коментаря (400):

```bash
curl -i -X POST http://localhost:8080/api/games/1/comments \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":4,"text":""}'
```

Відповісти на коментар (замість `COMMENT_ID` підставити id із переліку):

```bash
curl -i -X POST http://localhost:8080/api/comments/COMMENT_ID/replies \
  -H "Content-Type: application/json" \
  -d '{"author":"Модератор","text":"Дякуємо за відгук"}'
```

Коментарі, де є відповідь певного автора:

```bash
curl -G http://localhost:8080/api/comments --data-urlencode "replyAuthor=Модератор"
```

Змінити коментар (200, або 404):

```bash
curl -i -X PUT http://localhost:8080/api/comments/COMMENT_ID \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":4,"text":"Передумав, чотири"}'
```

Видалити коментар (204, або 404):

```bash
curl -i -X DELETE http://localhost:8080/api/comments/COMMENT_ID
```

Дешеві ігри з SQL-view `cheap_games` (ціна до 250):

```bash
curl http://localhost:8080/api/games/cheap
```

Кількість ігор розробника через збережену функцію `count_games_by_developer`:

```bash
curl "http://localhost:8080/api/games/count?developer=Valve"
```

Одна гра:

```bash
curl http://localhost:8080/api/games/1
```

Створити гру (201):

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"title":"Celeste","developer":"Maddy Makes Games","price":199.00,"year":2018,"genre":"Платформер","coverUrl":"/covers/celeste.jpg","description":"Платформер про підйом на гору.","platform":"PC"}'
```

Оновити гру (200, або 404 якщо немає):

```bash
curl -i -X PUT http://localhost:8080/api/games/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"The Witcher 3","developer":"CD Projekt Red","price":399.00,"year":2015,"genre":"RPG","coverUrl":"/covers/witcher3.jpg","description":"Оновлений опис.","platform":"PC"}'
```

Видалити гру (204, або 404 якщо немає):

```bash
curl -i -X DELETE http://localhost:8080/api/games/2
```

Неіснуюча гра (404, тіло у форматі ErrorResponse):

```bash
curl -i http://localhost:8080/api/games/999
```

Невалідне тіло: порожня назва й від'ємна ціна (400, у `details` список помилок):

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"title":"","developer":"Valve","price":-5,"year":2011,"genre":"Головоломка","coverUrl":"/x.jpg","description":"d","platform":"PC"}'
```
