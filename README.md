# Boardgame Shop Backend

Власний проєкт інтернет-магазину настільних ігор (лише backend) на базі **Spring Boot 3.4.x**, **Java 21** та **Maven**.

## Предметна область та сутність

- Сутність: `BoardGame` (настільна гра).
- Поля: `id`, `name`, `publisher`, `price`, `playersRange`, `playTimeMinutes`, `thumbnailUrl`, `rulesSummary`, `category`.
- DTO:
  - `BoardGameCardDto` — поля для картки у переліку (`id`, `name`, `publisher`, `price`, `thumbnailUrl`).
  - `BoardGameDetailDto` — повний набір полів для сторінки гри.

## Ендпоінти

- `GET /api/games` — перелік карток усіх настільних ігор.
- `GET /api/games/{id}` — детальна картка однієї гри або `404 Not Found`, якщо запис відсутній.

## Запуск та перевірка

```bash
mvn spring-boot:run
```

Приклади запитів `curl` наведено у файлі [requests.md](requests.md).
