# Единый аккаунт и кабинет

Backend-репозиторий продукта «Единый аккаунт и кабинет» 

> **Важно:** frontend находится в отдельном репозитории. Страница `/` в этом репозитории - техническая стартовая страница backend, а не пользовательский интерфейс продукта.

## 1. Что делает сервис

По требованиям практикума, отвечаем за единый аккаунт для четырёх продуктов: вход, профиль, роли и права, API уведомлений, общий календарь, сводку кабинета и общую шапку экосистемы. 

На текущем стартовом этапе используются:

- Spring Boot 3.5.x и Java 21;
- REST endpoint-заглушка `GET /api/v1/info`;
- техническая HTML-страница;
- PostgreSQL и миграция Liquibase для таблицы профилей;
- Swagger UI и черновой OpenAPI-контракт;
- Spring Security с опциональной проверкой JWT от Keycloak;
- Docker Compose для локального запуска;
- GitHub Actions CI, JUnit 5, Testcontainers и проверка покрытия сервисного слоя.

## 2. Технологии

- Java 21 
- Maven.
- Spring Boot Web, Security, OAuth2 Resource Server, Data JPA, Validation, Actuator.
- PostgreSQL 16 для локальной разработки (требование проекта — PostgreSQL 14+).
- Liquibase.
- springdoc-openapi 2.10.1 / Swagger UI.
- JaCoCo 0.8.16 (поддерживает Java 27; подходит и для Java 21–25).
- JUnit 5, AssertJ, Mockito через `spring-boot-starter-test`, Testcontainers.
- Keycloak 26.6.4 для локального эксперимента с OIDC.

## 3. Быстрый запуск через Docker Compose

Требуется установленный Docker с Docker Compose v2.

```bash
cp .env .env
```

Открыть `.env` и заменить локальные значения паролей. 
Запустить весь локальный backend-стенд:

```bash
docker compose up --build
```

Остановить:

```bash
docker compose down
```

Остановить и удалить локальную БД вместе с volume (данные будут потеряны):

```bash
docker compose down -v
```

После запуска:

| Что | URL |
|---|---|
| Стартовая страница backend | http://localhost:8080/ |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON, генерируемый springdoc | http://localhost:8080/v3/api-docs |
| Тестовый endpoint | http://localhost:8080/api/v1/info |
| Health | http://localhost:8080/actuator/health |
| Keycloak Admin Console | http://localhost:8180/ |

Realm `education` импортируется автоматически. Клиент `account-frontend` — локальный public OIDC client для frontend-разработки; настроен Authorization Code Flow с PKCE. Пользователя для тестирования создать в Keycloak Admin Console вручную. Не включать Direct Access Grants / Resource Owner Password Credentials для обычного frontend login.

## 4. Запуск без Docker для backend

Нужны Java 21 и Maven 3.6.3+; PostgreSQL должен быть доступен локально.

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/account_db
export SPRING_DATASOURCE_USERNAME=...
export SPRING_DATASOURCE_PASSWORD=...
mvn spring-boot:run
```

Для Windows PowerShell использовать `$env:SPRING_DATASOURCE_URL=...` и аналогично для остальных переменных.

## 5. Keycloak и Spring Security

### Почему здесь нет `keycloak-spring-boot-starter`

Старый Keycloak Spring Boot Adapter устарел: Keycloak рекомендовал перейти на встроенную поддержку OAuth 2.0 / OpenID Connect в Spring Security, а в более новых релизах прекратил развивать старые Spring Boot/Security adapters. Поэтому в `pom.xml` используется:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

Это не Keycloak-specific starter, а официальный Spring Boot starter для проверки Bearer JWT. Keycloak выдаёт токены по OIDC, Spring Security проверяет подпись, `iss` и срок действия токена.

### Включение проверки JWT

По умолчанию `APP_SECURITY_JWT_ENABLED=false`, чтобы сервис и Swagger можно было поднять до завершения настройки общего аккаунта. После создания клиента включить проверку:

```bash
export APP_SECURITY_JWT_ENABLED=true
export KEYCLOAK_ISSUER_URI=http://localhost:8180/realms/education
export KEYCLOAK_JWK_SET_URI=http://localhost:8180/realms/education/protocol/openid-connect/certs
mvn spring-boot:run
```

При включённом JWT endpoint-ы `/api/**` требуют `Authorization: Bearer <access_token>`. Стартовая страница, health и Swagger остаются публичными.

В Docker-сети адрес issuer и адрес JWKS иногда должны различаться: `iss` внутри токена должен совпадать с публичным issuer, а `jwk-set-uri` должен быть доступен из сети контейнера. В таком случае можно оставить `KEYCLOAK_ISSUER_URI=http://localhost:8180/realms/education`, а для `KEYCLOAK_JWK_SET_URI` указать `http://keycloak:8080/realms/education/protocol/openid-connect/certs`.

**Архитектура:** backend - Resource Server, он принимает и проверяет access token. Сам пользовательский login redirect выполняется OIDC-клиентом frontend-приложения (Authorization Code + PKCE), а не самописным `/login` endpoint в API. Client ID, redirect URI, audience и роли будут согласованы с фронтендерами и общим системным аналитиком.

## 6. OpenAPI и договорённости с другими командами

Черновик контракта находится в [`docs/openapi.yaml`](docs/openapi.yaml). Он покрывает предполагаемые группы:

- профиль текущего пользователя и чтение профиля по ID;
- роли пользователя и административное назначение ролей;
- создание и чтение уведомлений;
- публикацию событий и чтение календаря;
- сводку кабинета.


1. формат `userId`: Keycloak `sub` — строковый subject, не следует автоматически считать его UUID; нужен ли отдельный стабильный UUID экосистемы;
2. `issuer`, `audience`, scopes/roles и тип токена для user-to-service и service-to-service вызовов;
3. названия ролей и где хранятся глобальные роли и продуктовые роли;
4. единый формат ошибок и версионирование URL;
5. идемпотентность создания уведомлений/событий, пагинацию и часовые пояса;
6. контракт сводки кабинета и поведение, если один из трёх продуктов временно недоступен.

По правилам практикума контракты между командами описываются в OpenAPI и вносятся в общий реестр контрактов; пока другой сервис не готов, допустима заглушка по согласованному контракту. При недоступности чужого сервиса продукт не должен падать целиком.

## 7. CI и тесты

GitHub Actions запускает `mvn clean verify` на Pull Request и push в основные ветки. Проверяется компиляция, unit-тесты, интеграционный тест миграции на PostgreSQL через Testcontainers и порог покрытия строками **80% для пакета `service`**. Покрытие всего приложения сейчас не ограничивается искусственным порогом: по мере появления бизнес-логики добавляйте тесты и расширяйте правило.

Локально:

```bash
mvn clean verify
```

HTML-отчёт JaCoCo после сборки:

```text
target/site/jacoco/index.html
```

Интеграционные тесты Testcontainers требуют работающий Docker. Если Docker не установлен, интеграционный тест помечен как пропускаемый

## 8. Переменные окружения

| Переменная | По умолчанию | Назначение |
|---|---|---|
| `SERVER_PORT` | `8080` | Порт backend |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/account_db` | JDBC URL PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `account` | Пользователь БД |
| `SPRING_DATASOURCE_PASSWORD` | `account_local` | Пароль БД для локального запуска |
| `APP_SECURITY_JWT_ENABLED` | `false` | Включить проверку JWT |
| `KEYCLOAK_ISSUER_URI` | `http://localhost:8180/realms/education` | Ожидаемый `iss` в токене |
| `KEYCLOAK_JWK_SET_URI` | `http://localhost:8180/realms/education/protocol/openid-connect/certs` | Публичные ключи Keycloak |
| `POSTGRES_USER` | `account` в Compose | Пользователь PostgreSQL |
| `POSTGRES_PASSWORD` | задаётся в `.env` | Пароль PostgreSQL в Compose |
| `KEYCLOAK_ADMIN` | `admin` в Compose | Локальный администратор Keycloak |
| `KEYCLOAK_ADMIN_PASSWORD` | задаётся в `.env` | Пароль локального администратора Keycloak |

Не коммить `.env`, токены, client secrets или реальные пользовательские данные. В репозитории хранится только `.env` с тестовыми значениями.

## 9. Структура проекта

```text
.github/workflows/ci.yml             # GitHub Actions

docs/openapi.yaml                    # Черновой межкомандный контракт
infra/keycloak/realm-export.json     # Локальный тестовый realm
infra/postgres/init/                 # Инициализация второй БД Keycloak
src/main/java/...                    # Java-код
src/main/resources/application.yml   # Конфигурация приложения
src/main/resources/db/changelog/    # Liquibase миграции
src/main/resources/static/           # Временная техническая страница
src/test/java/...                    # Unit и integration tests
Dockerfile
docker-compose.yml
pom.xml
README.md
```

