package com.mediaportal.service;

import com.mediaportal.dto.request.VideoRequest;
import com.mediaportal.dto.response.VideoResponse;
import com.mediaportal.entity.Video;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.VideoMapper;
import com.mediaportal.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class VideoService {
    private final VideoRepository repository;
    private final VideoMapper mapper;

    public VideoService(VideoRepository repository, VideoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video entity = mapper.toEntity(request);
        return mapper.toResponse(repository.save(entity));
    }

    public List<VideoResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public VideoResponse getById(UUID id) {
        return mapper.toResponse(findById(id));
    }

    @Transactional
    public VideoResponse update(UUID id, VideoRequest request) {
        Video entity = findById(id);
        mapper.update(entity, request);
        return mapper.toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        repository.delete(findById(id));
    }

    private Video findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found"));
    }
}
