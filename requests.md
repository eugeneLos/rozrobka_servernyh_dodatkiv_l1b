# Приклади HTTP-запитів (`curl`) до API магазину настільних ігор

Базова адреса локального сервера: `http://localhost:8080`

## 1. Отримати перелік усіх настільних ігор (картки товарів)

```bash
curl -s http://localhost:8080/api/games
```

З форматуванням через `jq` або статусом HTTP:

```bash
curl -i -s http://localhost:8080/api/games
```

## 2. Отримати детальну інформацію про одну гру за `id`

```bash
curl -i -s http://localhost:8080/api/games/1
```

Приклад запиту до іншого елемента з початкового наповнення (наприклад, `id=4`):

```bash
curl -i -s http://localhost:8080/api/games/4
```

## 3. Перевірка обробки неіснуючого `id` (очікується HTTP 404 Not Found)

```bash
curl -i -s http://localhost:8080/api/games/999
```
