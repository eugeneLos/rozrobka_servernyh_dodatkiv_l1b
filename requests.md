# Приклади HTTP-запитів (`curl`) до API магазину настільних ігор

Базова адреса локального сервера: `http://localhost:8080`

> На Windows (PowerShell) використовуйте `curl.exe` замість `curl`, а JSON у `-d` беріть
> у подвійні лапки з екрануванням або передавайте з файлу: `-d "@game.json"`.

## 1. Перелік усіх ігор (картки) → `200`

```bash
curl -i http://localhost:8080/api/games
```

## 2. Фільтр за категорією → `200`

```bash
curl -i "http://localhost:8080/api/games?category=Класична%20гра"
```

## 3. Одна гра з деталями → `200`

```bash
curl -i http://localhost:8080/api/games/1
```

## 4. Неіснуюча гра → `404` (єдиний формат помилки)

```bash
curl -i http://localhost:8080/api/games/999
```

Очікуване тіло:

```json
{ "status": 404, "error": "Not Found", "message": "Настільну гру з id=999 не знайдено", "details": [] }
```

## 5. Створити гру → `201`

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"name":"Мисливці за привидами","publisher":"Ігромаг","price":990.00,"playersRange":"2–6","playTimeMinutes":40,"thumbnailUrl":"/images/games/ghosts.jpg","rulesSummary":"Кооперативне полювання на привидів у старому маєтку.","category":"Кооперативна"}'
```

## 6. Оновити гру → `200` / `404`

```bash
# існуюча
curl -i -X PUT http://localhost:8080/api/games/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Колонізатори (нове видання)","publisher":"Geekach Games","price":1590.00,"playersRange":"3–4","playTimeMinutes":90,"thumbnailUrl":"/images/games/catan.jpg","rulesSummary":"Оновлене видання класики.","category":"Сімейна стратегія"}'

# неіснуюча → 404
curl -i -X PUT http://localhost:8080/api/games/999 \
  -H "Content-Type: application/json" \
  -d '{"name":"Будь-яка","publisher":"X","price":100,"playersRange":"2","playTimeMinutes":10,"category":"Тест"}'
```

## 7. Видалити гру → `204` / `404`

```bash
curl -i -X DELETE http://localhost:8080/api/games/2
curl -i -X DELETE http://localhost:8080/api/games/999   # 404
```

## 8. Невалідне тіло → `400` з переліком проблем

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"name":"","publisher":"X","price":-5,"playersRange":"2–4","playTimeMinutes":30,"category":"Тест"}'
```

Очікуване тіло:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Помилка валідації",
  "details": ["name: назва обов'язкова", "price: ціна має бути додатною"]
}
```

## 9. Некоректний id у шляху → `400`

```bash
curl -i http://localhost:8080/api/games/abc
```

---

# Модуль 2: PostgreSQL, пагінація, VIEW і функція

Перед запитами: `docker compose up -d` і `./mvnw spring-boot:run`.
Після міграцій у базі 23 гри (20 з `002-seed`, 3 з `003-seed-more`).

## 10. Сторінка 0 (перші 5 карток за ціною, від найдорожчої) → `200`

```bash
curl -s "http://localhost:8080/api/games/page?page=0&size=5&sort=price,desc"
```

Очікувано (скорочено):

```json
{
  "content": [
    { "id": 20, "name": "Ґлумгейвен: Щелепи Лева", "price": 2690.00, ... },
    { "id": 14, "name": "Острів духів", "price": 2490.00, ... },
    { "id": 10, "name": "Тераформування Марса", "price": 2350.00, ... },
    { "id": 16, "name": "Агрікола", "price": 2290.00, ... },
    { "id": 11, "name": "Крила", "price": 2190.00, ... }
  ],
  "page": 0, "size": 5, "totalElements": 23, "totalPages": 5
}
```

## 11. Сторінка 1 (наступні 5) → `200`

```bash
curl -s "http://localhost:8080/api/games/page?page=1&size=5&sort=price,desc"
```

Очікувано: інші 5 ігор (`Квиток на потяг: Європа` 1850.00, `Рейдери Північного моря` 1690.00,
`Колонізатори (Catan)` 1490.00, `Пандемія` 1390.00, `Таємний Гітлер` 1380.00), `"page": 1`,
ті самі `totalElements: 23` і `totalPages: 5`.

## 12. Кілька полів сортування та типові значення

```bash
# спочатку за категорією, всередині — за назвою
curl -s "http://localhost:8080/api/games/page?sort=category,asc&sort=name,asc"

# без параметрів: page=0, size=10, sort=id
curl -s "http://localhost:8080/api/games/page"
```

## 13. Фільтри + пагінація → `200`

```bash
# категорія (без урахування регістру)
curl -s "http://localhost:8080/api/games/page?category=Кооперативна&sort=price,asc"

# частина назви видавця
curl -s "http://localhost:8080/api/games/page?publisher=lookout"

# обидва фільтри разом
curl -s "http://localhost:8080/api/games/page?category=Економічна%20стратегія&publisher=lookout"
```

## 14. Некоректне поле сортування → `400`

```bash
curl -i "http://localhost:8080/api/games/page?sort=foo"
```

```json
{ "status": 400, "error": "Bad Request", "message": "Некоректне поле сортування 'foo'", "details": [] }
```

## 15. SQL-view `quick_board_games` (ігри до 45 хв) → `200`

```bash
curl -s "http://localhost:8080/api/games/quick?size=5&sort=playTimeMinutes,asc"
```

## 16. Збережена функція `count_games_by_category` → `200`

```bash
curl -s "http://localhost:8080/api/games/stats/count?category=Кооперативна"
```

```json
{ "category": "Кооперативна", "count": 4 }
```

## 17. Перевірка персистентності

```bash
# 1) створити гру
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"name":"Тест персистентності","publisher":"X","price":100,"playersRange":"2","playTimeMinutes":10,"category":"Тест"}'

# 2) зупинити застосунок (Ctrl+C) і запустити знову: ./mvnw spring-boot:run

# 3) гра лишилась (id 24 — перший вільний після seed)
curl -s http://localhost:8080/api/games/24

# 4) рядок у самій БД
docker exec -it boardgame-shop-db psql -U boardgame -d boardgames \
  -c "SELECT id, name, price FROM board_games ORDER BY id DESC LIMIT 3;"
```

## 18. Що застосував Liquibase

```bash
docker exec -it boardgame-shop-db psql -U boardgame -d boardgames \
  -c "SELECT id, author, filename FROM databasechangelog ORDER BY orderexecuted;"

# view і функція прямо в psql
docker exec -it boardgame-shop-db psql -U boardgame -d boardgames \
  -c "SELECT name, play_time_minutes FROM quick_board_games ORDER BY play_time_minutes;" \
  -c "SELECT count_games_by_category('Кооперативна');"
```
