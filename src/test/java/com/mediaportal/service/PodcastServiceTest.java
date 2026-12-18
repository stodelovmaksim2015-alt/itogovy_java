package com.mediaportal.service;

import com.mediaportal.dto.request.PodcastRequest;
import com.mediaportal.entity.Podcast;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.PodcastMapper;
import com.mediaportal.mapper.PodcastEpisodeMapper;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {
    @Mock
    private PodcastRepository repository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private PodcastService service;

    @BeforeEach
    void setUp() {
        service = new PodcastService(repository, new PodcastMapper(new PodcastEpisodeMapper()), eventPublisher);
    }

    @Test
    void createsContent() {
        UUID id = UUID.randomUUID();
        PodcastRequest request = new PodcastRequest("Java");
        when(repository.save(any(Podcast.class))).thenAnswer(invocation -> {
            Podcast entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", id);
            return entity;
        });

        var result = service.create(request);

        assertEquals(id, result.id());
        assertEquals(request.title(), result.title());
        verify(repository).save(any(Podcast.class));
    }

    @Test
    void returnsExistingContent() {
        UUID id = UUID.randomUUID();
        Podcast entity = new Podcast("Old");
        ReflectionTestUtils.setField(entity, "id", id);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.findAll()).thenReturn(List.of(entity));

        assertEquals(id, service.getById(id).id());
        assertEquals(1, service.getAll().size());
    }

    @Test
    void rejectsMissingContent() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(id));
    }

    @Test
    void updatesContent() {
        UUID id = UUID.randomUUID();
        Podcast entity = new Podcast("Old");
        ReflectionTestUtils.setField(entity, "id", id);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        PodcastRequest request = new PodcastRequest("Updated");

        var result = service.update(id, request);

        assertEquals(id, result.id());
        assertEquals("Updated", result.title());
        verify(repository).save(entity);
    }

    @Test
    void deletesExistingContent() {
        UUID id = UUID.randomUUID();
        Podcast entity = new Podcast("Old");
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }
}
