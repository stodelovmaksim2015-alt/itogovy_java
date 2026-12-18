# MediaPortal

Итоговый проект по дисциплине «Программирование на Java». REST API для управления статьями, видеоматериалами, подкастами и эпизодами подкастов. Дополнительная функциональность — комментарии и вложенные ответы в MongoDB.

## Технологии

- Java 21, Spring Boot 4.0.10, Maven Wrapper.
- Spring Web MVC, Spring Data JPA, Hibernate, Jakarta Validation.
- PostgreSQL 17, Flyway.
- MongoDB 8.0, Spring Data MongoDB.
- Swagger UI / OpenAPI, Postman.
- JUnit, Mockito, Testcontainers.
- Docker, Docker Compose.

## Быстрый запуск

Для контейнерного запуска необходимы Git, Docker с поддержкой Linux-контейнеров и Docker Compose V2. Дополнительно для проверки API можно использовать Postman. Устанавливать Java, Maven и СУБД отдельно не требуется.

Клонировать репозиторий:

```bash
git clone https://github.com/stodelovmaksim2015-alt/itogovy_java.git
cd itogovy_java
```

Создать локальный файл `.env` из шаблона.

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Linux / macOS:

```bash
cp .env.example .env
```

В файле `.env` задать собственное значение `POSTGRES_PASSWORD`. Не добавлять этот файл в Git. Если база уже создана, использовать её действующий пароль: изменение переменной само по себе не меняет пароль в существующей базе.

Запустить приложение и обе базы данных:

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f mediaportal-app
```

При первом запуске скачиваются образы и зависимости Maven. Дождаться сообщения `Started MediaportalApplication`. Выйти из просмотра логов можно с помощью Ctrl+C: контейнеры продолжат работу. Flyway применяет миграции автоматически.

### Адреса сервисов

| Сервис | Адрес |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| REST API | http://localhost:8080/api |
| PostgreSQL | localhost:5433 |
| MongoDB | mongodb://localhost:27017/mediaportal_comments |

PostgreSQL: база `mediaportal`, пользователь `mediaportal_user`, пароль из `.env`.

MongoDB: база `mediaportal_comments`, коллекция `comments`.

Внутри сети Docker приложение использует адреса `mediaportal-postgres:5432` и `mediaportal-mongodb:27017`. Доступ с хоста ограничен loopback-интерфейсом. Конфигурация предназначена для локальной учебной демонстрации: MongoDB не защищена аутентификацией, REST API не содержит авторизации. Не использовать без дополнительной защиты в публичной среде.

### Остановка

```bash
docker compose down
```

Именованные тома сохраняют данные после остановки. Не использовать `docker compose down -v`, если требуется сохранить базы данных.

## Проверка REST API

### Swagger

Открыть Swagger UI. Документация содержит 24 операции, схемы входных и выходных DTO и HTTP-статусы ответов.

| Ресурс | Путь | Методы |
|---|---|---|
| Статьи | `/api/articles` | POST, GET |
| Статья | `/api/articles/{id}` | GET, PUT, DELETE |
| Видео | `/api/videos` | POST, GET |
| Видеоматериал | `/api/videos/{id}` | GET, PUT, DELETE |
| Подкасты | `/api/podcasts` | POST, GET |
| Подкаст | `/api/podcasts/{id}` | GET, PUT, DELETE |
| Эпизоды | `/api/podcasts/{id}/episodes` | POST, GET |
| Эпизод | `/api/podcasts/{id}/episodes/{episodeId}` | GET, PUT, DELETE |
| Комментарии | `/api/content/{contentType}/{contentId}/comments` | POST, GET |
| Ответ на комментарий | `/api/comments/{commentId}/replies` | POST |
| Ответ на ответ | `/api/comments/{commentId}/replies/{replyId}/replies` | POST |

Поддерживаемые типы контента: `ARTICLE`, `VIDEO`, `PODCAST`, `PODCAST_EPISODE`.

### Postman

1. Импортировать [коллекцию MediaPortal API](postman/MediaPortal.postman_collection.json).
2. Открыть Collection Runner.
3. Выбрать все 24 запроса и один прогон. Базовый URL `http://localhost:8080` уже задан в переменных коллекции.
4. Запустить коллекцию в представленном порядке: создание статьи, операции со статьёй, построение дерева комментариев, удаление статьи, CRUD видео, CRUD подкаста с вложенными операциями над эпизодом.
5. Проверить результат: ожидаются 64 успешные проверки, 0 ошибок.

Идентификаторы сохраняются автоматически. Запросы создают отдельные тестовые записи и удаляют их в конце соответствующего сценария. Если запуск прерван, часть созданных записей может остаться в базе.

## Локальный запуск без контейнера приложения

Необходимы JDK 21 и Docker. В корне проекта должен существовать файл `.env` с действующим паролем.

```powershell
docker compose stop mediaportal-app
docker compose up -d mediaportal-postgres mediaportal-mongodb
.\mvnw.cmd clean package -DskipTests
java -jar .\target\mediaportal-0.0.1-SNAPSHOT.jar
```

Linux / macOS:

```bash
docker compose stop mediaportal-app
docker compose up -d mediaportal-postgres mediaportal-mongodb
./mvnw clean package -DskipTests
java -jar target/mediaportal-0.0.1-SNAPSHOT.jar
```

Не запускать одновременно локальное Java-приложение и его Docker-контейнер: оба используют порт 8080.

## Автоматические тесты

При запущенном Docker:

```powershell
.\mvnw.cmd clean test
```

Linux / macOS:

```bash
./mvnw clean test
```

Модульные тесты проверяют сервисы на Mockito. Интеграционные тесты используют отдельные контейнеры PostgreSQL и MongoDB через Testcontainers, а также MockMvc. Проверяются CRUD, валидация, HTTP-статусы, миграция, уникальность и принадлежность эпизодов, дерево комментариев и очистка связанных данных, спецификация OpenAPI.

Ожидаемый результат текущей версии — 38 тестов без ошибок.

## Архитектура

Приложение построено по многослойной архитектуре Controller → Service → Repository. Входные и выходные DTO отделены от моделей хранения. Hibernate проверяет схему PostgreSQL, а Flyway управляет миграциями.

Контент хранится в PostgreSQL, комментарии — в MongoDB. Наличие контента проверяется сервисом. Ответы вложены в документ комментария; максимальная глубина — 10 уровней. Конкурентные обновления защищены оптимистической блокировкой. Очистка связанных комментариев выполняется после фиксации транзакции PostgreSQL. Единой атомарной транзакции между двумя СУБД нет: сбои очистки регистрируются в логах.

Документация:

- [Архитектура](docs/architecture.md)
- [Модель базы данных](docs/database.md)
- [ER-диаграмма](docs/erd.drawio)
- [Контракты API](docs/api.md)
- [Бэклог](docs/backlog.md)
