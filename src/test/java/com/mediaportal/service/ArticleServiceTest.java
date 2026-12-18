package com.mediaportal.service;

import com.mediaportal.dto.request.ArticleRequest;
import com.mediaportal.entity.Article;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.ArticleMapper;
import com.mediaportal.repository.ArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {
    @Mock
    private ArticleRepository repository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ArticleService service;

    @BeforeEach
    void setUp() {
        service = new ArticleService(repository, new ArticleMapper(), eventPublisher);
    }

    @Test
    void createsContent() {
        UUID id = UUID.randomUUID();
        ArticleRequest request = new ArticleRequest("Java", "Text", "Max", LocalDate.of(2026, 12, 18));
        when(repository.save(any(Article.class))).thenAnswer(invocation -> {
            Article entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", id);
            return entity;
        });

        var result = service.create(request);

        assertEquals(id, result.id());
        assertEquals(request.title(), result.title());
        verify(repository).save(any(Article.class));
    }

    @Test
    void returnsExistingContent() {
        UUID id = UUID.randomUUID();
        Article entity = new Article("Old", "Old text", "Max", LocalDate.of(2026, 12, 18));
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
        Article entity = new Article("Old", "Old text", "Max", LocalDate.of(2026, 12, 18));
        ReflectionTestUtils.setField(entity, "id", id);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        ArticleRequest request = new ArticleRequest("Updated", "Changed text", "Max", LocalDate.of(2026, 12, 19));

        var result = service.update(id, request);

        assertEquals(id, result.id());
        assertEquals("Updated", result.title());
        verify(repository).save(entity);
    }

    @Test
    void deletesExistingContent() {
        UUID id = UUID.randomUUID();
        Article entity = new Article("Old", "Old text", "Max", LocalDate.of(2026, 12, 18));
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).delete(entity);
    }
}
