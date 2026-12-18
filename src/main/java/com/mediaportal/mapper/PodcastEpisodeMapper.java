package com.mediaportal.mapper;

import com.mediaportal.dto.request.PodcastEpisodeRequest;
import com.mediaportal.dto.response.PodcastEpisodeResponse;
import com.mediaportal.entity.PodcastEpisode;
import com.mediaportal.entity.Podcast;
import org.springframework.stereotype.Component;

@Component
public class PodcastEpisodeMapper {
    public PodcastEpisode toEntity(PodcastEpisodeRequest request, Podcast podcast) {
        return new PodcastEpisode(podcast, request.episodeNumber(), request.title(), request.audioUrl(), request.duration());
    }

    public void update(PodcastEpisode entity, PodcastEpisodeRequest request) {
        entity.setEpisodeNumber(request.episodeNumber());
        entity.setTitle(request.title());
        entity.setAudioUrl(request.audioUrl());
        entity.setDuration(request.duration());
    }

    public PodcastEpisodeResponse toResponse(PodcastEpisode entity) {
        return new PodcastEpisodeResponse(
            entity.getId(),
            entity.getPodcast().getId(),
            entity.getEpisodeNumber(),
            entity.getTitle(),
            entity.getAudioUrl(),
            entity.getDuration()
        );
    }
}
