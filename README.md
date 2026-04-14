# Bank REST

Backend для управления банковскими картами на `Spring Boot`.

## Функциональность

- JWT-аутентификация и роли `ADMIN`/`USER`
- Управление пользователями (ADMIN)
- CRUD и смена статуса карт (ADMIN)
- Просмотр своих карт c пагинацией и фильтрацией (USER)
- Запрос блокировки карты (USER)
- Переводы между своими картами (USER)
- Маскирование номера карты и хранение номера в шифрованном виде

## Технологии

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Liquibase
- PostgreSQL
- OpenAPI/Swagger
- Docker Compose

## Быстрый старт

### 1) Поднять БД

```bash
docker compose up -d
```

### 2) Запустить приложение

```bash
mvn spring-boot:run
```

### 3) Документация API

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI yaml: `docs/openapi.yaml`

## Конфигурация

Основные переменные:

- `DB_URL` (по умолчанию `jdbc:postgresql://localhost:5432/bank_rest`)
- `DB_USERNAME` (по умолчанию `bank_user`)
- `DB_PASSWORD` (по умолчанию `bank_password`)
- `JWT_SECRET` (Base64 строка)
- `JWT_EXPIRATION_MINUTES` (по умолчанию `60`)
- `APP_CRYPTO_KEY` (Base64 строка для AES)

## Начальные учетные данные

- Логин: `admin`
- Пароль: `admin12345`

Пользователь `admin` создается миграцией Liquibase.
