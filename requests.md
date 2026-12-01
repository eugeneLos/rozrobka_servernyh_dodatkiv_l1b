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
