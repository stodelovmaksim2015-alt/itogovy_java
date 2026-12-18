package com.mediaportal.controller;

import com.mediaportal.dto.request.PodcastEpisodeRequest;
import com.mediaportal.dto.response.PodcastEpisodeResponse;
import com.mediaportal.service.PodcastEpisodeService;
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
@RequestMapping("/api/podcasts/{id}/episodes")
public class PodcastEpisodeController {
    private final PodcastEpisodeService service;

    public PodcastEpisodeController(PodcastEpisodeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PodcastEpisodeResponse> create(
            @PathVariable("id") UUID podcastId,
            @Valid @RequestBody PodcastEpisodeRequest request) {
        PodcastEpisodeResponse response = service.create(podcastId, request);
        URI location = URI.create("/api/podcasts/" + podcastId + "/episodes/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<PodcastEpisodeResponse> getAll(@PathVariable("id") UUID podcastId) {
        return service.getAll(podcastId);
    }

    @GetMapping("/{episodeId}")
    public PodcastEpisodeResponse getById(
            @PathVariable("id") UUID podcastId,
            @PathVariable("episodeId") UUID episodeId) {
        return service.getById(podcastId, episodeId);
    }

    @PutMapping("/{episodeId}")
    public PodcastEpisodeResponse update(
            @PathVariable("id") UUID podcastId,
            @PathVariable("episodeId") UUID episodeId,
            @Valid @RequestBody PodcastEpisodeRequest request) {
        return service.update(podcastId, episodeId, request);
    }

    @DeleteMapping("/{episodeId}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") UUID podcastId,
            @PathVariable("episodeId") UUID episodeId) {
        service.delete(podcastId, episodeId);
        return ResponseEntity.noContent().build();
    }
}
