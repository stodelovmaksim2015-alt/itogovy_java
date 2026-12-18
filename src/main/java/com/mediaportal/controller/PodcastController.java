package com.mediaportal.controller;

import com.mediaportal.dto.request.PodcastRequest;
import com.mediaportal.dto.response.PodcastResponse;
import com.mediaportal.service.PodcastService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/podcasts")
public class PodcastController {
    private final PodcastService service;

    public PodcastController(PodcastService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PodcastResponse> create(@Valid @RequestBody PodcastRequest request) {
        PodcastResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/podcasts/" + response.id())).body(response);
    }

    @GetMapping
    public List<PodcastResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public PodcastResponse getById(@PathVariable("id") UUID id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public PodcastResponse update(@PathVariable("id") UUID id, @Valid @RequestBody PodcastRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
