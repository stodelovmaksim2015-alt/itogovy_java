package com.mediaportal.service;

import com.mediaportal.dto.request.PodcastEpisodeRequest;
import com.mediaportal.dto.response.PodcastEpisodeResponse;
import com.mediaportal.entity.Podcast;
import com.mediaportal.entity.PodcastEpisode;
import com.mediaportal.exception.ResourceConflictException;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.PodcastEpisodeMapper;
import com.mediaportal.repository.PodcastEpisodeRepository;
import com.mediaportal.repository.PodcastRepository;
import com.mediaportal.enums.ContentType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PodcastEpisodeService {
    private final PodcastRepository podcastRepository;
    private final PodcastEpisodeRepository episodeRepository;
    private final PodcastEpisodeMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    public PodcastEpisodeService(PodcastRepository podcastRepository,
                                 PodcastEpisodeRepository episodeRepository,
                                 PodcastEpisodeMapper mapper, ApplicationEventPublisher eventPublisher) {
        this.podcastRepository = podcastRepository;
        this.episodeRepository = episodeRepository;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PodcastEpisodeResponse create(UUID podcastId, PodcastEpisodeRequest request) {
        Podcast podcast = findPodcast(podcastId);
        if (episodeRepository.existsByPodcast_IdAndEpisodeNumber(podcastId, request.episodeNumber())) {
            throw duplicateNumber();
        }
        PodcastEpisode episode = mapper.toEntity(request, podcast);
        return mapper.toResponse(episodeRepository.saveAndFlush(episode));
    }

    public List<PodcastEpisodeResponse> getAll(UUID podcastId) {
        findPodcast(podcastId);
        return episodeRepository.findAllByPodcast_IdOrderByEpisodeNumberAsc(podcastId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public PodcastEpisodeResponse getById(UUID podcastId, UUID episodeId) {
        findPodcast(podcastId);
        return mapper.toResponse(findEpisode(podcastId, episodeId));
    }

    @Transactional
    public PodcastEpisodeResponse update(UUID podcastId, UUID episodeId, PodcastEpisodeRequest request) {
        findPodcast(podcastId);
        PodcastEpisode episode = findEpisode(podcastId, episodeId);
        if (episodeRepository.existsByPodcast_IdAndEpisodeNumberAndIdNot(
                podcastId, request.episodeNumber(), episodeId)) {
            throw duplicateNumber();
        }
        mapper.update(episode, request);
        return mapper.toResponse(episodeRepository.saveAndFlush(episode));
    }

    @Transactional
    public void delete(UUID podcastId, UUID episodeId) {
        findPodcast(podcastId);
        episodeRepository.delete(findEpisode(podcastId, episodeId));
        eventPublisher.publishEvent(new ContentDeletedEvent(ContentType.PODCAST_EPISODE, episodeId));
    }

    private Podcast findPodcast(UUID podcastId) {
        return podcastRepository.findById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found"));
    }

    private PodcastEpisode findEpisode(UUID podcastId, UUID episodeId) {
        return episodeRepository.findByIdAndPodcast_Id(episodeId, podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast episode not found"));
    }

    private ResourceConflictException duplicateNumber() {
        return new ResourceConflictException("Episode number already exists in this podcast");
    }
}
