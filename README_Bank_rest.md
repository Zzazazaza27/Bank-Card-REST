# Система управления банковскими картами

## Требования

- Java 17+
- PostgreSQL (удобнее через Docker Compose)

## Запуск (dev)

1) Поднять БД:

```bash
docker compose up -d
```

2) Запустить Spring Boot приложение из IDE.

## Переменные окружения

- `DB_URL` (по умолчанию `jdbc:postgresql://localhost:5432/bankcards`)
- `DB_USERNAME` (по умолчанию `bankcards`)
- `DB_PASSWORD` (по умолчанию `bankcards`)
- `JWT_SECRET` (HMAC secret)
- `JWT_EXPIRATION_MINUTES` (по умолчанию `60`)
- `CRYPTO_SECRET` (секрет для шифрования номера карты)
- `ADMIN_USERNAME` / `ADMIN_PASSWORD` (сид администратора при старте)

## API

OpenAPI описание: `docs/openapi.yaml`.

Swagger UI (если запускаешь приложение):
- `http://localhost:8080/swagger-ui.html`
