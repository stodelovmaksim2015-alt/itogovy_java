package com.mediaportal.dto.response;

import java.util.UUID;

public record PodcastEpisodeResponse(
    UUID id,
    UUID podcastId,
    Integer episodeNumber,
    String title,
    String audioUrl,
    Integer duration
) {
}
