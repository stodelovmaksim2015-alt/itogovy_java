create table articles (
                          id uuid primary key,
                          title varchar(255) not null,
                          text text not null,
                          author varchar(255) not null,
                          publication_date date not null,
                          constraint chk_articles_title check (title ~ '[^[:space:]]'),
    constraint chk_articles_text check (text ~ '[^[:space:]]'),
    constraint chk_articles_author check (author ~ '[^[:space:]]')
);

create table videos (
                        id uuid primary key,
                        title varchar(255) not null,
                        url varchar(2048) not null,
                        duration integer not null,
                        constraint chk_videos_title check (title ~ '[^[:space:]]'),
    constraint chk_videos_url check (url ~ '[^[:space:]]'),
    constraint chk_videos_duration check (duration > 0)
);

create table podcasts (
                          id uuid primary key,
                          title varchar(255) not null,
                          constraint chk_podcasts_title check (title ~ '[^[:space:]]')
    );

create table podcast_episodes (
                                  id uuid primary key,
                                  podcast_id uuid not null,
                                  episode_number integer not null,
                                  title varchar(255) not null,
                                  audio_url varchar(2048) not null,
                                  duration integer not null,
                                  constraint fk_podcast_episodes_podcast
                                      foreign key (podcast_id)
                                          references podcasts (id)
                                          on delete cascade,
                                  constraint uq_podcast_episodes_number
                                      unique (podcast_id, episode_number),
                                  constraint chk_podcast_episodes_number check (episode_number > 0),
                                  constraint chk_podcast_episodes_title check (title ~ '[^[:space:]]'),
    constraint chk_podcast_episodes_audio_url check (audio_url ~ '[^[:space:]]'),
    constraint chk_podcast_episodes_duration check (duration > 0)
);