package com.mediaportal.mapper;

import com.mediaportal.dto.request.PodcastRequest;
import com.mediaportal.dto.response.PodcastResponse;
import com.mediaportal.entity.Podcast;
import com.mediaportal.entity.PodcastEpisode;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Component
public class PodcastMapper {
    private final PodcastEpisodeMapper episodeMapper;

    public PodcastMapper(PodcastEpisodeMapper episodeMapper) {
        this.episodeMapper = episodeMapper;
    }

    public Podcast toEntity(PodcastRequest request) {
        return new Podcast(request.title());
    }

    public void update(Podcast entity, PodcastRequest request) {
        entity.setTitle(request.title());
    }

    public PodcastResponse toResponse(Podcast entity) {
        return new PodcastResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getEpisodes().stream()
                .sorted(Comparator.comparing(PodcastEpisode::getEpisodeNumber))
                .map(episodeMapper::toResponse)
                .toList()
        );
    }
}
