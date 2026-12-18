package com.mediaportal.controller;

import com.mediaportal.dto.request.ArticleRequest;
import com.mediaportal.dto.response.ArticleResponse;
import com.mediaportal.service.ArticleService;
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
@RequestMapping("/api/articles")
public class ArticleController {
    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        ArticleResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/articles/" + response.id())).body(response);
    }

    @GetMapping
    public List<ArticleResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ArticleResponse getById(@PathVariable("id") UUID id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable("id") UUID id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
