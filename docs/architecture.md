# MediaPortal — архитектура приложения

## Назначение

Бэкенд для управления статьями, видеоматериалами, подкастами и эпизодами подкастов. Дополнительная функциональность — создание комментариев, вложенных ответов и получение дерева комментариев к любому типу контента.

Документ описывает целевую архитектуру, согласованную при проектировании. Реализация выполняется последующими задачами.

## Технологический стек

| Компонент | Технология |
|---|---|
| Язык | Java 21 |
| Фреймворк | Spring Boot 4.0.10 |
| Сборка | Maven 3.9.16, Maven Wrapper |
| REST API | Spring Web MVC, JSON |
| Основное хранилище | PostgreSQL 17 |
| Доступ к реляционным данным | Spring Data JPA, Hibernate |
| Миграции | Flyway |
| Хранилище комментариев | MongoDB, Spring Data MongoDB |
| Валидация | Jakarta Validation |
| Документация API | Springdoc OpenAPI 3.x, Swagger UI |
| Тестирование | JUnit, Mockito, Spring Boot Test, Testcontainers |
| Контейнеризация | Docker, Docker Compose |
| Ручная проверка API | Postman |
| Контроль версий | Git, GitHub |

Версия Springdoc в текущей конфигурации Maven — 3.0.3. Подключение MongoDB выполняется в Task 15.

## Архитектурная схема

```mermaid
flowchart TD
    P[Postman] --> C
    W[Swagger UI] --> C
    subgraph APP[Spring Boot]
        C[Controller] --> S[Service]
        S --> R[Repository]
        R --> J[Spring Data JPA / Hibernate]
        R --> M[Spring Data MongoDB]
        C -.-> E[GlobalExceptionHandler]
    end
    J --> PG[(PostgreSQL)]
    M --> MG[(MongoDB)]
    F[Flyway] --> PG
```

Используется монолитная многослойная архитектура. REST-контроллеры работают с сервисами, сервисы — с репозиториями. Входные и выходные данные API отделены от моделей хранения.

| Слой | Ответственность |
|---|---|
| controller | HTTP-запросы, валидация DTO, HTTP-ответы |
| service | Бизнес-логика, проверки существования и принадлежности объектов, транзакции |
| repository | Получение и сохранение данных |
| entity | JPA-сущности |
| document | Документы и вложенные ответы MongoDB |
| dto.request | Входные данные |
| dto.response | Выходные данные |
| mapper | Преобразования между DTO и моделями хранения |
| exception | Централизованная обработка ошибок |
| enums | Перечисления, в том числе ContentType |
| config | Конфигурация приложения и OpenAPI |

## Структура проекта

```text
src/
  main/
    java/com/mediaportal/
      controller/
      service/
      repository/
      entity/
      document/
      dto/request/
      dto/response/
      mapper/
      exception/
      enums/
      config/
      MediaportalApplication.java
    resources/
      application.yaml
      db/migration/
        V1__create_content_tables.sql
  test/
    java/com/mediaportal/
      service/
      integration/
docs/
postman/
pom.xml
mvnw
mvnw.cmd
Dockerfile
compose.yml
README.md
```

Классы контента: Article, Video, Podcast, PodcastEpisode. Для каждого типа предусматриваются соответствующие Controller, Service, Repository, Mapper, Request и Response. Для комментариев — Comment, CommentReply и соответствующие компоненты. DTO реализуются как Java record, JPA-сущности — обычными классами.

## Принципы реализации

- Обязательные зависимости внедряются через конструктор.
- Контроллеры не обращаются напрямую к репозиториям.
- API не возвращает Entity или Document.
- Mapper реализуется обычным Java-кодом; Lombok и MapStruct не используются.
- Имена классов и методов на английском языке; SQL-имена в snake_case.
- Самостоятельно написанный программный код не содержит комментариев.
- В PostgreSQL структура изменяется только миграциями Flyway; Hibernate проверяет схему в режиме validate.
- Ошибки обрабатываются через RestControllerAdvice в едином формате.
- Модульные тесты проверяют сервисный слой; интеграционные используют реальные СУБД в контейнерах.
- При изменении схемы добавляются новые миграции без изменения уже применённых.

## Контейнеры и адреса

| Сервис | Назначение | Порт на хосте | Внутренний порт |
|---|---|---:|---:|
| mediaportal-app | Spring Boot | 8080 | 8080 |
| mediaportal-postgres | PostgreSQL | 5433 | 5432 |
| mediaportal-mongodb | MongoDB | 27017 | 27017 |

Порт 5433 выбран, чтобы снизить вероятность конфликта с ранее установленным PostgreSQL. Доступность портов проверяется в Task 4. Подключения приложения внутри Docker-сети используют имена сервисов и внутренние порты. Учётные данные передаются через переменные окружения; реальные пароли и токены не коммитятся.

Планируемые адреса:

- REST API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Финальный запуск: `docker compose up --build -d`. Инструкция и демонстрационный сценарий будут приведены в README после реализации.

## Границы проекта

Не предусматриваются фронтенд, регистрация, авторизация, роли, модерация, загрузка медиафайлов на сервер, интеграции с внешними медиасервисами и удалённое развёртывание. Видео и аудио представлены URL. Дополнительное задание выполняется на MongoDB, Redis не используется.

