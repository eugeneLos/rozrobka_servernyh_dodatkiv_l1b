# Boardgame Shop Backend

Власний проєкт інтернет-магазину настільних ігор (лише backend) на **Spring Boot 3.4.x**,
**Java 21**, **Maven** і **PostgreSQL 16**. Проєкт нарощується від заняття до заняття:

| Заняття | Що зроблено |
|---|---|
| 1.1 | Сутність, шари, DTO, сидер, два `GET`-ендпоінти |
| 1.2 / 1.3 | Повний CRUD (5 ендпоінтів), фільтр за категорією, вхідний DTO `BoardGameRequest` без `id` |
| 1.4 / 1.5 | Валідація, глобальна обробка помилок (`ErrorResponse`), модульні та інтеграційні тести |
| 2.1 | Сутність як `@Entity`, PostgreSQL у Docker, JPA-адаптер репозиторію (DIP), Testcontainers |
| 2.2 | Схема й дані через Liquibase, `ddl-auto: validate`, пагінація і сортування |
| 2.3 | `/page` з фільтрами, SQL-view і збережена функція, міграція даних |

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
├── domain/        BoardGame (@Entity → таблиця board_games)
├── repository/    BoardGameRepository (контракт)
│                  ├─ JpaBoardGameRepositoryAdapter (@Primary) → BoardGameJpaRepository (Spring Data)
│                  └─ InMemoryBoardGameRepository (@Profile("inmemory"), з Модуля 1)
├── service/       BoardGameService ← BoardGameServiceImpl (@Transactional)
│   └── mapper/    BoardGameMapper (toCard / toDetail / toDomain)
├── web/           BoardGameController
│   ├── dto/       BoardGameCardDto, BoardGameDetailDto, BoardGameRequest, PageDto, CategoryCountDto
│   └── error/     ErrorResponse, GlobalExceptionHandler (@RestControllerAdvice)
├── exception/     BoardGameNotFoundException, UnsupportedSortException
└── config/        BoardGameSeeder (лише для профілю inmemory)

src/main/resources/db/changelog/
├── db.changelog-master.yaml
└── changes/
    ├── 001-create-board-games.yaml          createTable + індекс за категорією
    ├── 002-seed-board-games.yaml            20 ігор + RESTART WITH 21
    ├── 003-seed-more-board-games.yaml       ще 3 гри + RESTART WITH 24
    ├── 004-create-view-and-function.yaml    VIEW quick_board_games + FUNCTION count_games_by_category
    └── 005-fill-missing-thumbnails.yaml     міграція даних (UPDATE)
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
| `GET` | `/api/games/page?page=&size=&sort=&category=&publisher=` | `200` — сторінка карток із метаданими (`PageDto`) |
| `GET` | `/api/games/quick?page=&size=&sort=` | `200` — сторінка з SQL-view «швидкі ігри» (до 45 хв) |
| `GET` | `/api/games/stats/count?category=` | `200` — кількість ігор у категорії (збережена функція) |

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

Потрібні **Java 21** (тести Mockito не працюють під новішими JDK, напр. 25) і **Docker**.

```bash
docker compose up -d                 # PostgreSQL 16 (alpine): БД boardgames, користувач/пароль boardgame
./mvnw spring-boot:run               # Windows: .\mvnw.cmd spring-boot:run
./mvnw test                          # інтеграційні тести самі піднімають Postgres через Testcontainers
```

Повний перезапуск на чистій базі (схему й дані створить Liquibase):

```bash
docker compose down -v               # видалити контейнер і том із даними
docker compose up -d
./mvnw spring-boot:run               # у логах: "ChangeSet ... ran successfully"
docker exec -it boardgame-shop-db psql -U boardgame -d boardgames \
  -c "SELECT id, author, filename FROM databasechangelog ORDER BY orderexecuted;"
```

Без бази даних можна підняти лише профіль `inmemory` для сховища, але JPA/Liquibase однаково
очікують PostgreSQL — профіль лишено як демонстрацію DIP (дві реалізації одного контракту).

## PostgreSQL і JPA (заняття 2.1)

- `BoardGame` позначено `@Entity` / `@Table(name = "board_games")`, `@Id` +
  `@GeneratedValue(strategy = IDENTITY)`; імена колонок у `snake_case` задано через `@Column`.
- `BoardGameJpaRepository extends JpaRepository<BoardGame, Long>` — Spring Data генерує реалізацію.
- `JpaBoardGameRepositoryAdapter implements BoardGameRepository` (`@Primary`) делегує в нього.
  **Сервіс і контролер залежать лише від інтерфейсу `BoardGameRepository`**, тому заміна
  сховища in-memory → PostgreSQL їх не торкнулася (DIP). In-memory реалізація лишилась під
  `@Profile("inmemory")`.
- `open-in-view: false`; сервіс позначено `@Transactional(readOnly = true)`, змінювальні
  методи — `@Transactional`. Колекцій (`@ElementCollection`) у сутності немає, тож
  `LazyInitializationException` не виникає: усі дані читаються всередині транзакції сервісу.
- Персистентність: створіть гру `POST`-ом, перезапустіть застосунок — вона лишається
  (див. `requests.md`, розділ «Перевірка персистентності»).

## Liquibase (заняття 2.2)

- `ddl-auto: validate` — Hibernate більше не змінює схему, а лише звіряє її із сутністю;
  якщо тип чи ім'я колонки не збігаються, застосунок не стартує.
- Схему й дані створюють версіоновані changeSet'и (див. структуру вище). Liquibase веде таблиці
  `DATABASECHANGELOG` (які changeSet'и вже застосовано, з контрольними сумами) і
  `DATABASECHANGELOGLOCK` (блокування, щоб два екземпляри не мігрували одночасно).
- Повторний старт нічого не застосовує вдруге: changeSet'и з `DATABASECHANGELOG` пропускаються.
- `id` у seed задано явно, тому наприкінці кожного seed-changeSet'а лічильник зсувається
  (`ALTER TABLE board_games ALTER COLUMN id RESTART WITH ...`), щоб `POST` не отримав зайнятий `id`.

### Що буде, якщо змінити вже застосований changeSet

Для кожного застосованого changeSet'а Liquibase зберігає в `DATABASECHANGELOG.MD5SUM`
контрольну суму його вмісту. На старті він перераховує суми з файлів і порівнює. Якщо,
наприклад, поправити назву гри в `002-seed-board-games.yaml` після того, як 002 уже
застосовано, застосунок не стартує з помилкою на кшталт:

```
liquibase.exception.ValidationFailedException: Validation Failed:
     1 changesets check sum
          db/changelog/changes/002-seed-board-games.yaml::002-seed-board-games::yevhen.loskutov
          was: 9:<стара сума> but is now: 9:<нова сума>
```

Чому так: Liquibase не знає, як «переграти» зміну, яка вже є в базі, і не може гарантувати,
що всі середовища (у колег, на тестовому сервері, у проді) мають однакову схему. Тому
**застосовані changeSet'и не редагують — лише додають нові** (як `003-seed-more-board-games`
для нових даних чи `005-fill-missing-thumbnails` для виправлення наявних рядків). На локальній
базі під час навчання можна обійтися `docker compose down -v` (усе з нуля), але в реальному
проєкті це не варіант.

## Пагінація і сортування (2.2 / 2.3)

- Контролер приймає `Pageable`; Spring збирає його з параметрів `page` (з 0), `size` і
  `sort=поле,asc|desc` (кілька `sort` — кілька полів). Для `/page` типові значення задано
  `@PageableDefault(size = 10, sort = "id")`, максимум `size` — 100 (`max-page-size`).
- Репозиторій повертає `Page<BoardGame>`: він робить додатковий `count`-запит і знає
  `totalElements`/`totalPages`. (`Slice` такого запиту не робить і знає лише, чи є наступна
  частина, — легший для дуже великих таблиць.)
- Назовні віддається власний вузький `PageDto<BoardGameCardDto>` (`content`, `page`, `size`,
  `totalElements`, `totalPages`), а не весь Spring-тип `Page`.
- Фільтри — похідні методи Spring Data: `findByCategoryIgnoreCase`,
  `findByPublisherContainingIgnoreCase` та їх комбінація.
- Невідоме поле в `sort` (напр. `sort=foo`) дає `400` у форматі `ErrorResponse`, а не `500`.

## SQL-view і збережена функція (2.3)

- **VIEW `quick_board_games`** — ігри з `play_time_minutes <= 45`. Читається нативним
  `@Query(... nativeQuery = true)` з окремим `countQuery`, тож теж повертає `Page`
  (пагінація поверх view). Поля для `sort` перекладаються в назви колонок в адаптері.
- **FUNCTION `count_games_by_category(VARCHAR) RETURNS BIGINT`** — кількість ігор у категорії
  без урахування регістру; викликається `SELECT count_games_by_category(:category)`.
- **Міграція даних** `005-fill-missing-thumbnails` — `UPDATE`, що ставить заглушку обкладинки
  іграм без неї: міграціями змінюють не лише схему, а й дані.

## Звіт про тестування

Тести: **`./mvnw test` — зелений** (потрібен запущений Docker для Testcontainers).

### Інтеграційні тести з реальним PostgreSQL (Testcontainers, заняття 2.1 / 2.3)

`TestcontainersConfiguration` піднімає `postgres:16-alpine` і через `@ServiceConnection`
підключає його до контексту. Усі тести наслідують `AbstractPostgresIntegrationTest`
(`@SpringBootTest` + `@AutoConfigureMockMvc` + `@Import`), тому контекст і контейнер — один на
весь прогін. Тести **автономні**: `@BeforeEach` очищає таблицю, кожен тест сам створює свої записи.

| Клас | Що перевіряє |
|---|---|
| `LiquibaseMigrationIntegrationTest` | на чистій базі застосовано всі 6 changeSet'ів у правильному порядку; VIEW і функція існують; лічильник `id` зсунуто; `validate` пройшов (контекст піднявся) |
| `BoardGameRepositoryIntegrationTest` | JPA-адаптер: збереження, пошук без урахування регістру, видалення; **25 записів, `size=10` → 10 елементів, `totalElements=25`, 3 сторінки**; сортування за ціною; фільтри; читання з VIEW; виклик функції |
| `BoardGameApiIntegrationTest` | HTTP → PostgreSQL: `POST`/`PUT`/`DELETE` змінюють рядки в БД; `/page` повертає вміст і метадані; фільтр; `sort=foo` → `400`; `/quick` і `/stats/count` |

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
| `findPage` | `Page<BoardGame>` → `PageDto` з правильними `page/size/totalElements/totalPages` |
| `findQuickGames`, `countByCategory` | делегують у репозиторій (view / функція) |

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
| `GET /page?page=1&size=2&sort=price,desc` | `Pageable` зібрано з параметрів; метадані сторінки в JSON |
| `GET /page` без параметрів | типові `page=0`, `size=10`, `sort=id` |
| `GET /page` з `category`/`publisher` | фільтри передаються в сервіс |
| `GET /page?sort=foo` | `400` у форматі `ErrorResponse` |
| `GET /quick`, `GET /stats/count` | `200`; без `category` → `400` |

### Модульні тести сховища — `InMemoryBoardGameRepositoryTest`

Послідовні `id` при `save`, фільтр за категорією без урахування регістру, `deleteById`
повертає `true` лише для наявного запису, пагінація й сортування, «швидкі» ігри, невідоме поле
сортування.

### Що лишилося непокритим і чому

- **`BoardGameSeeder`** — тепер працює лише з профілем `inmemory` і лише наповнює сховище
  демо-даними; у PostgreSQL дані створює Liquibase, а сам seed перевіряє
  `LiquibaseMigrationIntegrationTest` (changeSet'и застосовано).
- **`BoardGameMapper` окремо** — у модульному тесті сервісу він навмисно замінений `mock`;
  сам мапінг — пряме копіювання полів, а його реальну роботу видно в `BoardGameApiIntegrationTest`.
- **Помилка контрольної суми Liquibase** — описана вище й перевірена вручну; автотест для неї
  потребував би окремої бази зі «зламаним» changelog'ом, що для навчального проєкту зайве.
- **Конкурентний доступ** (два одночасні `PUT` одного запису) — без оптимістичного блокування
  (`@Version`) поведінка «останній переміг»; варто додати разом із версіонуванням сутності.
- **Профіль `inmemory` як цілий застосунок** — його сховище покрите модульним тестом, але
  контекст із цим профілем не піднімається в тестах, бо JPA/Liquibase однаково чекають PostgreSQL.
- **Інші HTTP-помилки** (`405`, `415`, `500`) — окремих обробників немає, Spring повертає свої
  стандартні відповіді.
