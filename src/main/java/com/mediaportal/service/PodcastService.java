package com.mediaportal.service;

import com.mediaportal.dto.request.PodcastRequest;
import com.mediaportal.dto.response.PodcastResponse;
import com.mediaportal.entity.Podcast;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.PodcastMapper;
import com.mediaportal.repository.PodcastRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PodcastService {
    private final PodcastRepository repository;
    private final PodcastMapper mapper;

    public PodcastService(PodcastRepository repository, PodcastMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast entity = mapper.toEntity(request);
        return mapper.toResponse(repository.save(entity));
    }

    public List<PodcastResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public PodcastResponse getById(UUID id) {
        return mapper.toResponse(findById(id));
    }

    @Transactional
    public PodcastResponse update(UUID id, PodcastRequest request) {
        Podcast entity = findById(id);
        mapper.update(entity, request);
        return mapper.toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        repository.delete(findById(id));
    }

    private Podcast findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Podcast not found"));
    }
}
