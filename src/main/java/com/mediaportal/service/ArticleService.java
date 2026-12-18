package com.mediaportal.service;

import com.mediaportal.dto.request.ArticleRequest;
import com.mediaportal.dto.response.ArticleResponse;
import com.mediaportal.entity.Article;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.ArticleMapper;
import com.mediaportal.repository.ArticleRepository;
import com.mediaportal.enums.ContentType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ArticleService {
    private final ArticleRepository repository;
    private final ArticleMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    public ArticleService(ArticleRepository repository, ArticleMapper mapper, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article entity = mapper.toEntity(request);
        return mapper.toResponse(repository.save(entity));
    }

    public List<ArticleResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public ArticleResponse getById(UUID id) {
        return mapper.toResponse(findById(id));
    }

    @Transactional
    public ArticleResponse update(UUID id, ArticleRequest request) {
        Article entity = findById(id);
        mapper.update(entity, request);
        return mapper.toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        repository.delete(findById(id));
        eventPublisher.publishEvent(new ContentDeletedEvent(ContentType.ARTICLE, id));
    }

    private Article findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
    }
}
