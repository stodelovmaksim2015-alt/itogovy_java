package com.mediaportal.dto.response;

import java.util.List;
import java.util.UUID;

public record PodcastResponse(
    UUID id,
    String title,
    List<PodcastEpisodeResponse> episodes
) {
}
