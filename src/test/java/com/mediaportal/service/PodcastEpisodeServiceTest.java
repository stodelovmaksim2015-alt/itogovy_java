package com.mediaportal.service;

import com.mediaportal.dto.request.PodcastEpisodeRequest;
import com.mediaportal.entity.Podcast;
import com.mediaportal.entity.PodcastEpisode;
import com.mediaportal.exception.ResourceConflictException;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.PodcastEpisodeMapper;
import com.mediaportal.repository.PodcastEpisodeRepository;
import com.mediaportal.repository.PodcastRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PodcastEpisodeServiceTest {
    @Mock
    private PodcastRepository podcastRepository;

    @Mock
    private PodcastEpisodeRepository episodeRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private PodcastEpisodeService service;
    private Podcast podcast;
    private UUID podcastId;

    @BeforeEach
    void setUp() {
        service = new PodcastEpisodeService(podcastRepository, episodeRepository, new PodcastEpisodeMapper(), eventPublisher);
        podcastId = UUID.randomUUID();
        podcast = new Podcast("Java");
        ReflectionTestUtils.setField(podcast, "id", podcastId);
    }

    @Test
    void createsEpisode() {
        UUID episodeId = UUID.randomUUID();
        PodcastEpisodeRequest request = request(1);
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodeRepository.saveAndFlush(any(PodcastEpisode.class))).thenAnswer(invocation -> {
            PodcastEpisode episode = invocation.getArgument(0);
            ReflectionTestUtils.setField(episode, "id", episodeId);
            return episode;
        });

        var result = service.create(podcastId, request);

        assertEquals(episodeId, result.id());
        assertEquals(podcastId, result.podcastId());
        assertEquals(1, result.episodeNumber());
    }

    @Test
    void rejectsMissingPodcast() {
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.create(podcastId, request(1)));
        verify(episodeRepository, never()).saveAndFlush(any(PodcastEpisode.class));
    }

    @Test
    void rejectsDuplicateEpisodeNumber() {
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodeRepository.existsByPodcast_IdAndEpisodeNumber(podcastId, 1)).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> service.create(podcastId, request(1)));
        verify(episodeRepository, never()).saveAndFlush(any(PodcastEpisode.class));
    }

    @Test
    void returnsEpisodesForPodcast() {
        PodcastEpisode episode = new PodcastEpisode(podcast, 1, "Episode", "https://example.com/audio.mp3", 60);
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodeRepository.findAllByPodcast_IdOrderByEpisodeNumberAsc(podcastId))
                .thenReturn(List.of(episode));

        assertEquals(1, service.getAll(podcastId).size());
        assertEquals(podcastId, service.getAll(podcastId).getFirst().podcastId());
    }

    @Test
    void rejectsEpisodeOutsidePodcast() {
        UUID episodeId = UUID.randomUUID();
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodeRepository.findByIdAndPodcast_Id(episodeId, podcastId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(podcastId, episodeId));
    }

    @Test
    void updatesEpisode() {
        UUID episodeId = UUID.randomUUID();
        PodcastEpisode episode = new PodcastEpisode(podcast, 1, "Old", "https://example.com/old.mp3", 60);
        ReflectionTestUtils.setField(episode, "id", episodeId);
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodeRepository.findByIdAndPodcast_Id(episodeId, podcastId)).thenReturn(Optional.of(episode));
        when(episodeRepository.saveAndFlush(episode)).thenReturn(episode);

        var result = service.update(podcastId, episodeId, request(2));

        assertEquals(episodeId, result.id());
        assertEquals(2, result.episodeNumber());
        assertEquals("Episode 2", result.title());
    }

    @Test
    void rejectsConflictingUpdate() {
        UUID episodeId = UUID.randomUUID();
        PodcastEpisode episode = new PodcastEpisode(podcast, 1, "Old", "https://example.com/old.mp3", 60);
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodeRepository.findByIdAndPodcast_Id(episodeId, podcastId)).thenReturn(Optional.of(episode));
        when(episodeRepository.existsByPodcast_IdAndEpisodeNumberAndIdNot(podcastId, 2, episodeId))
                .thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> service.update(podcastId, episodeId, request(2)));
        verify(episodeRepository, never()).saveAndFlush(any(PodcastEpisode.class));
    }

    @Test
    void deletesEpisode() {
        UUID episodeId = UUID.randomUUID();
        PodcastEpisode episode = new PodcastEpisode(podcast, 1, "Episode", "https://example.com/audio.mp3", 60);
        when(podcastRepository.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodeRepository.findByIdAndPodcast_Id(episodeId, podcastId)).thenReturn(Optional.of(episode));

        service.delete(podcastId, episodeId);

        verify(episodeRepository).delete(episode);
    }

    private PodcastEpisodeRequest request(int number) {
        return new PodcastEpisodeRequest(number, "Episode " + number, "https://example.com/audio.mp3", 120);
    }
}
