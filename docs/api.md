# MediaPortal — контракты REST API

Целевая спецификация: 24 операции, включая 20 обязательных CRUD-операций и 4 операции MongoDB.

Базовый адрес: `http://localhost:8080`. Префикс: `/api`. Формат запросов и ответов с телом: `application/json`.

## Эндпоинты

В обозначениях ниже id подкаста используется как идентификатор родительского ресурса, episodeId — идентификатор эпизода. Все идентификаторы контента — UUID. Корневой commentId — ObjectId в строковом представлении, replyId — UUID.

### Статьи

| Метод | Путь | Входные данные | Ответ | Статус |
|---|---|---|---|---|
| POST | /api/articles | ArticleRequest | ArticleResponse | 201 |
| GET | /api/articles | — | ArticleResponse[] | 200 |
| GET | /api/articles/{id} | — | ArticleResponse | 200 |
| PUT | /api/articles/{id} | ArticleRequest | ArticleResponse | 200 |
| DELETE | /api/articles/{id} | — | — | 204 |

### Видео

| Метод | Путь | Входные данные | Ответ | Статус |
|---|---|---|---|---|
| POST | /api/videos | VideoRequest | VideoResponse | 201 |
| GET | /api/videos | — | VideoResponse[] | 200 |
| GET | /api/videos/{id} | — | VideoResponse | 200 |
| PUT | /api/videos/{id} | VideoRequest | VideoResponse | 200 |
| DELETE | /api/videos/{id} | — | — | 204 |

### Подкасты

| Метод | Путь | Входные данные | Ответ | Статус |
|---|---|---|---|---|
| POST | /api/podcasts | PodcastRequest | PodcastResponse | 201 |
| GET | /api/podcasts | — | PodcastResponse[] | 200 |
| GET | /api/podcasts/{id} | — | PodcastResponse | 200 |
| PUT | /api/podcasts/{id} | PodcastRequest | PodcastResponse | 200 |
| DELETE | /api/podcasts/{id} | — | — | 204 |

Подкаст создаётся без эпизодов; его ответ содержит массив episodes. PUT изменяет заголовок, не заменяя список эпизодов.

### Эпизоды подкастов

| Метод | Путь | Входные данные | Ответ | Статус |
|---|---|---|---|---|
| POST | /api/podcasts/{id}/episodes | PodcastEpisodeRequest | PodcastEpisodeResponse | 201 |
| GET | /api/podcasts/{id}/episodes | — | PodcastEpisodeResponse[] | 200 |
| GET | /api/podcasts/{id}/episodes/{episodeId} | — | PodcastEpisodeResponse | 200 |
| PUT | /api/podcasts/{id}/episodes/{episodeId} | PodcastEpisodeRequest | PodcastEpisodeResponse | 200 |
| DELETE | /api/podcasts/{id}/episodes/{episodeId} | — | — | 204 |

Для всех операций проверяется существование родительского подкаста. При обращении к отдельному эпизоду проверяется принадлежность этому подкасту. Непринадлежность — 404. Повторный номер эпизода внутри подкаста — 409; при обновлении проверка исключает сам обновляемый эпизод.

### Комментарии (MongoDB)

| Метод | Путь | Входные данные | Ответ | Статус |
|---|---|---|---|---|
| POST | /api/content/{contentType}/{contentId}/comments | CommentRequest | CommentResponse | 201 |
| GET | /api/content/{contentType}/{contentId}/comments | — | CommentResponse[] | 200 |
| POST | /api/comments/{commentId}/replies | CommentReplyRequest | CommentReplyResponse | 201 |
| POST | /api/comments/{commentId}/replies/{replyId}/replies | CommentReplyRequest | CommentReplyResponse | 201 |

Значения contentType: ARTICLE, VIDEO, PODCAST, PODCAST_EPISODE. Проверяются существование контента, корневого комментария и принадлежность replyId дереву этого комментария. Редактирование и самостоятельное удаление комментариев не предусмотрены.

## Входные DTO

Все поля обязательны. Строки не могут быть пустыми или состоять только из пробельных символов. Числа передаются в JSON как целые положительные значения, дата — в ISO-формате YYYY-MM-DD. URL должны быть корректными абсолютными HTTP/HTTPS-ссылками длиной до 2048 символов.

| DTO | Поле | Тип Java | Правило |
|---|---|---|---|
| ArticleRequest | title | String | 1–255 символов |
| ArticleRequest | text | String | Не пустое |
| ArticleRequest | author | String | 1–255 символов |
| ArticleRequest | publicationDate | LocalDate | Обязательно; будущая дата допустима |
| VideoRequest | title | String | 1–255 символов |
| VideoRequest | url | String | HTTP/HTTPS, до 2048 символов |
| VideoRequest | duration | Integer | Больше 0, секунды |
| PodcastRequest | title | String | 1–255 символов |
| PodcastEpisodeRequest | episodeNumber | Integer | Больше 0 |
| PodcastEpisodeRequest | title | String | 1–255 символов |
| PodcastEpisodeRequest | audioUrl | String | HTTP/HTTPS, до 2048 символов |
| PodcastEpisodeRequest | duration | Integer | Больше 0, секунды |
| CommentRequest | author | String | 1–255 символов |
| CommentRequest | text | String | 1–5000 символов |
| CommentReplyRequest | author | String | 1–255 символов |
| CommentReplyRequest | text | String | 1–5000 символов |

Валидация: NotNull, NotBlank, Size, Positive, URL (с проверкой протокола HTTP/HTTPS), Valid. Проверки существования объектов и уникальности номера эпизода выполняет сервис; целостность сохраняется ограничениями PostgreSQL.

## Выходные DTO

| DTO | Поля |
|---|---|
| ArticleResponse | id, title, text, author, publicationDate |
| VideoResponse | id, title, url, duration |
| PodcastResponse | id, title, episodes (PodcastEpisodeResponse[]) |
| PodcastEpisodeResponse | id, podcastId, episodeNumber, title, audioUrl, duration |
| CommentResponse | id, contentId, contentType, author, text, createdAt, replies (CommentReplyResponse[]) |
| CommentReplyResponse | id, author, text, createdAt, replies (CommentReplyResponse[]) |

Идентификаторы передаются в JSON строками, createdAt — дата и время в UTC (ISO 8601). Списки при отсутствии элементов представлены массивом []. Список эпизодов упорядочивается по episodeNumber. Пагинация не предусмотрена. Идентификаторы формируются приложением; PUT не изменяет идентификатор объекта.

## Примеры запросов

### ArticleRequest

```json
{
  "title": "Современные технологии",
  "text": "Перспективы развития информационных технологий.",
  "author": "Максим",
  "publicationDate": "2026-12-18"
}
```

### VideoRequest

```json
{
  "title": "Основы программирования на Java",
  "url": "https://example.com/video.mp4",
  "duration": 1200
}
```

### PodcastRequest

```json
{
  "title": "Мир информационных технологий"
}
```

### PodcastEpisodeRequest

```json
{
  "episodeNumber": 1,
  "title": "Введение в Java",
  "audioUrl": "https://example.com/episode1.mp3",
  "duration": 1800
}
```

### CommentRequest / CommentReplyRequest

```json
{
  "author": "Максим",
  "text": "Интересный материал!"
}
```

### Пример ответа на получение дерева комментариев

```json
[
  {
    "id": "675b8a120cf129382a123456",
    "contentId": "550e8400-e29b-41d4-a716-446655440000",
    "contentType": "ARTICLE",
    "author": "Максим",
    "text": "Интересный материал!",
    "createdAt": "2026-12-18T10:00:00Z",
    "replies": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440001",
        "author": "Александр",
        "text": "Согласен",
        "createdAt": "2026-12-18T10:05:00Z",
        "replies": []
      }
    ]
  }
]
```

## HTTP-статусы

| Статус | Условие |
|---|---|
| 200 OK | Успешное получение или изменение |
| 201 Created | Успешное создание |
| 204 No Content | Успешное удаление, без тела ответа |
| 400 Bad Request | Невалидные данные, JSON, тип контента или формат идентификатора |
| 404 Not Found | Объект не найден или не принадлежит родительскому ресурсу |
| 405 Method Not Allowed | Неподдерживаемый метод |
| 409 Conflict | Повторяющийся номер эпизода внутри одного подкаста |
| 415 Unsupported Media Type | Неподдерживаемый формат тела запроса |
| 500 Internal Server Error | Непредвиденная внутренняя ошибка |

## Формат ошибки

| Поле | Тип | Значение |
|---|---|---|
| timestamp | Instant | Время возникновения ошибки |
| status | Integer | HTTP-статус |
| error | String | Категория ошибки |
| message | String | Общее описание |
| path | String | Путь запроса |
| fieldErrors | Map<String, String> | Ошибки полей; пустой объект при их отсутствии |

Пример:

```json
{
  "timestamp": "2026-12-18T17:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/videos",
  "fieldErrors": {
    "title": "Title must not be blank",
    "duration": "Duration must be positive"
  }
}
```

Для отсутствующей статьи:

```json
{
  "timestamp": "2026-12-18T17:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Article not found",
  "path": "/api/articles/550e8400-e29b-41d4-a716-446655440000",
  "fieldErrors": {}
}
```

Обработка централизована в GlobalExceptionHandler (RestControllerAdvice) с ResourceNotFoundException, ResourceConflictException и ErrorResponse. В ответ не включаются stack trace, SQL-запросы и детали внутренней конфигурации.

## Документация и тестирование

Все 24 операции включаются в Swagger/OpenAPI и Postman-коллекцию. Проверяются успешные CRUD-сценарии, отсутствие объекта, валидация, конфликт номера эпизода, принадлежность эпизода подкасту, каскадное удаление, сохранение комментария и вложенного ответа.
