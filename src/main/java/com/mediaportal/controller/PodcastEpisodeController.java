package com.mediaportal.controller;

import com.mediaportal.dto.request.PodcastEpisodeRequest;
import com.mediaportal.dto.response.PodcastEpisodeResponse;
import com.mediaportal.service.PodcastEpisodeService;
import com.mediaportal.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Podcast episodes")
@RestController
@RequestMapping("/api/podcasts/{id}/episodes")
public class PodcastEpisodeController {
    private final PodcastEpisodeService service;

    public PodcastEpisodeController(PodcastEpisodeService service) {
        this.service = service;
    }

    @Operation(summary = "Create podcast episode", operationId = "podcastEpisodeCreate", responses = {
            @ApiResponse(responseCode = "201", description = "Created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PodcastEpisodeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported media type", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<PodcastEpisodeResponse> create(
            @PathVariable("id") UUID podcastId,
            @Valid @RequestBody PodcastEpisodeRequest request) {
        PodcastEpisodeResponse response = service.create(podcastId, request);
        URI location = URI.create("/api/podcasts/" + podcastId + "/episodes/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "List podcast episodes", operationId = "podcastEpisodeGetAll", responses = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PodcastEpisodeResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public List<PodcastEpisodeResponse> getAll(@PathVariable("id") UUID podcastId) {
        return service.getAll(podcastId);
    }

    @Operation(summary = "Get podcast episode by ID", operationId = "podcastEpisodeGetById", responses = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PodcastEpisodeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{episodeId}")
    public PodcastEpisodeResponse getById(
            @PathVariable("id") UUID podcastId,
            @PathVariable("episodeId") UUID episodeId) {
        return service.getById(podcastId, episodeId);
    }

    @Operation(summary = "Update podcast episode", operationId = "podcastEpisodeUpdate", responses = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PodcastEpisodeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported media type", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{episodeId}")
    public PodcastEpisodeResponse update(
            @PathVariable("id") UUID podcastId,
            @PathVariable("episodeId") UUID episodeId,
            @Valid @RequestBody PodcastEpisodeRequest request) {
        return service.update(podcastId, episodeId, request);
    }

    @Operation(summary = "Delete podcast episode", operationId = "podcastEpisodeDelete", responses = {
            @ApiResponse(responseCode = "204", description = "No content", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Resource not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{episodeId}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") UUID podcastId,
            @PathVariable("episodeId") UUID episodeId) {
        service.delete(podcastId, episodeId);
        return ResponseEntity.noContent().build();
    }
}
