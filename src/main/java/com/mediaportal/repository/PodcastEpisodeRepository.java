package com.mediaportal.repository;

import com.mediaportal.entity.PodcastEpisode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PodcastEpisodeRepository extends JpaRepository<PodcastEpisode, UUID> {

    List<PodcastEpisode> findAllByPodcast_IdOrderByEpisodeNumberAsc(UUID podcastId);

    Optional<PodcastEpisode> findByIdAndPodcast_Id(UUID id, UUID podcastId);

    boolean existsByPodcast_IdAndEpisodeNumber(UUID podcastId, Integer episodeNumber);

    boolean existsByPodcast_IdAndEpisodeNumberAndIdNot(UUID podcastId, Integer episodeNumber, UUID id);
}
