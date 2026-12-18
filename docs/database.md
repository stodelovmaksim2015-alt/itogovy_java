# MediaPortal — модель данных

Документ фиксирует согласованную целевую модель. SQL-миграции создаются в Task 5.

## PostgreSQL

| Параметр | Значение |
|---|---|
| Версия | 17 |
| База данных | mediaportal |
| Схема | public |
| Пользователь | mediaportal_user |
| Кодировка | UTF-8 |
| Порт на хосте / внутри Docker | 5433 / 5432 |
| Управление схемой | Flyway |
| Hibernate DDL | validate |

Пароль передаётся через переменные окружения.

### articles

| Поле | Тип SQL | Тип Java | Ограничения |
|---|---|---|---|
| id | uuid | UUID | primary key |
| title | varchar(255) | String | not null, не пустое |
| text | text | String | not null, не пустое |
| author | varchar(255) | String | not null, не пустое |
| publication_date | date | LocalDate | not null |

Дата публикации не включает время. Будущая дата допустима.

### videos

| Поле | Тип SQL | Тип Java | Ограничения |
|---|---|---|---|
| id | uuid | UUID | primary key |
| title | varchar(255) | String | not null, не пустое |
| url | varchar(2048) | String | not null, не пустое |
| duration | integer | Integer | not null, check (duration > 0) |

### podcasts

| Поле | Тип SQL | Тип Java | Ограничения |
|---|---|---|---|
| id | uuid | UUID | primary key |
| title | varchar(255) | String | not null, не пустое |

### podcast_episodes

| Поле | Тип SQL | Тип Java | Ограничения |
|---|---|---|---|
| id | uuid | UUID | primary key |
| podcast_id | uuid | Podcast (JPA-связь) | not null, foreign key |
| episode_number | integer | Integer | not null, check (episode_number > 0) |
| title | varchar(255) | String | not null, не пустое |
| audio_url | varchar(2048) | String | not null, не пустое |
| duration | integer | Integer | not null, check (duration > 0) |

Дополнительные ограничения:

- foreign key (podcast_id) references podcasts(id) on delete cascade;
- unique (podcast_id, episode_number).

## Связи и правила целостности

```mermaid
erDiagram
    PODCASTS ||--o{ PODCAST_EPISODES : contains
    ARTICLES {
        uuid id PK
        varchar title
        text text
        varchar author
        date publication_date
    }
    VIDEOS {
        uuid id PK
        varchar title
        varchar url
        integer duration
    }
    PODCASTS {
        uuid id PK
        varchar title
    }
    PODCAST_EPISODES {
        uuid id PK
        uuid podcast_id FK
        integer episode_number
        varchar title
        varchar audio_url
        integer duration
    }
```

Полная редактируемая диаграмма с типами и ограничениями: [erd.drawio](erd.drawio).

- Один подкаст содержит от нуля до нескольких эпизодов; каждый эпизод принадлежит одному подкасту.
- Связь JPA: OneToMany со стороны Podcast и ManyToOne со стороны PodcastEpisode.
- Эпизоды возвращаются по возрастанию episodeNumber.
- Удаление подкаста каскадно удаляет его эпизоды, но удаление эпизода не удаляет подкаст.
- Номер эпизода уникален только внутри родительского подкаста.
- UUID генерируются средствами JPA при сохранении.
- Длительность хранится в секундах.
- Заголовки могут повторяться.
- Все перечисленные столбцы обязательны.
- Ограничения CHECK обеспечивают непустые текстовые значения и положительные числа. Формат HTTP/HTTPS URL проверяется приложением.

## Индексы PostgreSQL

| Таблица | Поля | Тип |
|---|---|---|
| articles | id | Уникальный, первичный ключ |
| videos | id | Уникальный, первичный ключ |
| podcasts | id | Уникальный, первичный ключ |
| podcast_episodes | id | Уникальный, первичный ключ |
| podcast_episodes | podcast_id, episode_number | Составной уникальный |

Пять индексов создаются автоматически при определении первичных ключей и составного ограничения уникальности. Отдельный индекс на podcast_id не требуется для согласованных запросов.

## MongoDB

| Параметр | Значение |
|---|---|
| База данных | mediaportal_comments |
| Коллекция | comments |
| Индекс | contentType, contentId |

### Корневой комментарий

| Поле | Тип хранения | Назначение |
|---|---|---|
| _id | ObjectId | Идентификатор документа (id в API) |
| contentId | String | UUID контента |
| contentType | String | ARTICLE, VIDEO, PODCAST или PODCAST_EPISODE |
| author | String | Автор, до 255 символов |
| text | String | Текст, до 5000 символов |
| createdAt | BSON Date | Дата и время создания |
| replies | Array | Вложенные ответы |

### Вложенный ответ

| Поле | Тип хранения |
|---|---|
| id | String (UUID) |
| author | String |
| text | String |
| createdAt | BSON Date |
| replies | Array |

Ответы встраиваются в документ корневого комментария; каждый ответ может содержать собственный массив replies.

```json
{
  "_id": { "$oid": "675b8a120cf129382a123456" },
  "contentId": "550e8400-e29b-41d4-a716-446655440000",
  "contentType": "ARTICLE",
  "author": "Max",
  "text": "Interesting article",
  "createdAt": { "$date": "2026-12-18T10:00:00Z" },
  "replies": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440001",
      "author": "Alex",
      "text": "Agreed",
      "createdAt": { "$date": "2026-12-18T10:05:00Z" },
      "replies": []
    }
  ]
}
```

