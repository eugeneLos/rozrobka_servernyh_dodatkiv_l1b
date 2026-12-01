# Boardgame Shop Backend

Власний проєкт інтернет-магазину настільних ігор (лише backend) на **Spring Boot 3.4.x**,
**Java 21** та **Maven**. Проєкт нарощується від заняття до заняття:

| Заняття | Що зроблено |
|---|---|
| 1.1 | Сутність, шари, DTO, сидер, два `GET`-ендпоінти |
| 1.2 / 1.3 | Повний CRUD (5 ендпоінтів), фільтр за категорією, вхідний DTO `BoardGameRequest` без `id` |
| 1.4 / 1.5 | Валідація, глобальна обробка помилок (`ErrorResponse`), модульні та інтеграційні тести |

## Предметна область

- Сутність: `BoardGame` (настільна гра).
- Поля: `id`, `name`, `publisher`, `price`, `playersRange`, `playTimeMinutes`, `thumbnailUrl`,
  `rulesSummary`, `category` (поле для фільтра).
- DTO (`record`):
  - `BoardGameCardDto` — картка для переліку (`id`, `name`, `publisher`, `price`, `thumbnailUrl`);
  - `BoardGameDetailDto` — повний набір полів для сторінки гри;
  - `BoardGameRequest` — вхідний DTO для `POST`/`PUT`, **без `id`**, з правилами валідації
    (`@NotBlank` для назви, видавця, кількості гравців і категорії; `@NotNull @Positive` для ціни й тривалості).

## Структура

```
com.ua.boardgameshop
├── domain/        BoardGame (без анотацій Spring)
├── repository/    BoardGameRepository ← InMemoryBoardGameRepository (ConcurrentHashMap + AtomicLong)
├── service/       BoardGameService ← BoardGameServiceImpl
│   └── mapper/    BoardGameMapper (toCard / toDetail / toDomain)
├── web/           BoardGameController
│   ├── dto/       BoardGameCardDto, BoardGameDetailDto, BoardGameRequest
│   └── error/     ErrorResponse, GlobalExceptionHandler (@RestControllerAdvice)
├── exception/     BoardGameNotFoundException
└── config/        BoardGameSeeder (5 стартових ігор)
```

## Ендпоінти

| Метод | Шлях | Відповідь |
|---|---|---|
| `GET` | `/api/games` | `200` — перелік карток |
| `GET` | `/api/games?category=...` | `200` — картки обраної категорії (без урахування регістру) |
| `GET` | `/api/games/{id}` | `200` — деталі; `404` — немає такого id |
| `POST` | `/api/games` | `201` — створена гра; `400` — невалідне тіло |
| `PUT` | `/api/games/{id}` | `200` — оновлена гра; `404` — немає; `400` — невалідне тіло |
| `DELETE` | `/api/games/{id}` | `204` — видалено; `404` — немає |

Приклади `curl` для всіх операцій — у [requests.md](requests.md).

## Обробка помилок

Усі помилки повертаються в єдиному форматі `ErrorResponse`:

```json
{ "status": 404, "error": "Not Found", "message": "Настільну гру з id=999 не знайдено", "details": [] }
```

`GlobalExceptionHandler` обробляє:

- `BoardGameNotFoundException` → `404`;
- `MethodArgumentNotValidException` (порушено `@Valid`) → `400`, у `details` — перелік полів і повідомлень;
- `HttpMessageNotReadableException` (зіпсований JSON) → `400`;
- `MethodArgumentTypeMismatchException` (напр. `/api/games/abc`) → `400`.

`@ResponseStatus` з `BoardGameNotFoundException` прибрано — статус і тіло тепер формує обробник.

## Запуск

Потрібна **Java 21** (тести Mockito не працюють під новішими JDK, напр. 25).

```bash
# Linux / macOS
./mvnw spring-boot:run
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test      # macOS

# Windows (PowerShell)
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```

## Звіт про тестування

Тести: **`./mvnw test` — зелений**.

### Модульні тести сервісу — `BoardGameServiceImplTest` (Mockito)

Репозиторій **і** маппер підмінені `mock()`, тож перевіряється лише логіка сервісу.

| Сценарій | Перевірка |
|---|---|
| `findAll(null)` | бере всі записи, `findByCategory` не викликається |
| `findAll("   ")` | порожня категорія = без фільтра |
| `findAll(category)` | викликається `findByCategory`, `findAll` — ні |
| `findById` існуючого | повертає DTO деталей |
| `findById` неіснуючого | кидає `BoardGameNotFoundException` |
| `create` | зберігає без клієнтського `id`, повертає DTO з призначеним `id` |
| `update` існуючого | зберігає з тим самим `id` |
| `update` неіснуючого | кидає виняток, `save` не викликається |
| `delete` існуючого | викликає `deleteById` |
| `delete` неіснуючого | кидає виняток |

### Інтеграційні тести контролера — `BoardGameControllerTest` (`@WebMvcTest` + `MockMvc` + `jsonPath`)

Сервіс підмінено `@MockBean`; `GlobalExceptionHandler` бере участь у тесті.

| Запит | Очікування |
|---|---|
| `GET /api/games` | `200`, `$[0].name`, розмір масиву |
| `GET /api/games?category=...` | `200`, фільтр передається в сервіс |
| `GET /api/games/2` | `200`, `$.id`, `$.name`, `$.category` |
| `GET /api/games/999` | `404`, `$.status=404`, `$.error`, `$.message`, `$.details` — порожній масив |
| `GET /api/games/abc` | `400` у форматі `ErrorResponse` |
| `POST` валідний | `201`, `$.id` |
| `POST` невалідний | `400`, `$.message`, `$.details` — масив з `name` і `price`; сервіс не викликається |
| `POST` зіпсований JSON | `400`, `$.details` — масив |
| `PUT` існуючий / неіснуючий / невалідний | `200` / `404` / `400` |
| `DELETE` існуючий / неіснуючий | `204` / `404` |

### Модульні тести сховища — `InMemoryBoardGameRepositoryTest`

Послідовні `id` при `save`, фільтр за категорією без урахування регістру, `deleteById`
повертає `true` лише для наявного запису.

### Що лишилося непокритим і чому

- **`BoardGameSeeder`** — лише наповнює сховище демо-даними під час старту; логіки, яку варто
  перевіряти, немає, а тест на конкретні 5 ігор ламався б від кожної зміни демо-даних.
- **`BoardGameMapper` окремо** — у тесті сервісу він навмисно замінений `mock`, щоб ізолювати
  сервіс; сам мапінг — пряме копіювання полів без умов. Опосередковано його поведінку видно
  під час ручної перевірки через `curl`.
- **Наскрізні тести (`@SpringBootTest` з реальним HTTP)** — не входять у межі заняття (піраміда
  тестування: багато модульних, менше інтеграційних, мінімум E2E). Повний ланцюжок
  контролер → сервіс → сховище перевірено вручну запитами з `requests.md`.
- **Конкурентний доступ до `InMemoryBoardGameRepository`** — сховище побудоване на
  `ConcurrentHashMap`/`AtomicLong`, але багатопотокові тести складні й нестабільні, а сховище
  тимчасове (до підключення БД у наступному модулі).
- **Інші HTTP-помилки** (`405`, `415`, `500`) — окремих обробників немає, Spring повертає свої
  стандартні відповіді; їх варто додати разом із загальним обробником `Exception` пізніше.
