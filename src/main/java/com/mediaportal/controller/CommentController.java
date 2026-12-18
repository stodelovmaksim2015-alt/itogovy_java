package com.mediaportal.controller;

import com.mediaportal.dto.request.CommentRequest;
import com.mediaportal.dto.request.CommentReplyRequest;
import com.mediaportal.dto.response.CommentResponse;
import com.mediaportal.dto.response.CommentReplyResponse;
import com.mediaportal.enums.ContentType;
import com.mediaportal.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class CommentController {
    private final CommentService service;

    public CommentController(CommentService service) {
        this.service = service;
    }

    @PostMapping("/content/{contentType}/{contentId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@PathVariable("contentType") ContentType type,
                                  @PathVariable("contentId") UUID contentId,
                                  @Valid @RequestBody CommentRequest request) {
        return service.create(type, contentId, request);
    }

    @GetMapping("/content/{contentType}/{contentId}/comments")
    public List<CommentResponse> getAll(@PathVariable("contentType") ContentType type,
                                        @PathVariable("contentId") UUID contentId) {
        return service.getAll(type, contentId);
    }

    @PostMapping("/comments/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentReplyResponse addReply(@PathVariable("commentId") String commentId,
                                         @Valid @RequestBody CommentReplyRequest request) {
        return service.addReply(commentId, request);
    }

    @PostMapping("/comments/{commentId}/replies/{replyId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentReplyResponse addNestedReply(@PathVariable("commentId") String commentId,
                                               @PathVariable("replyId") UUID replyId,
                                               @Valid @RequestBody CommentReplyRequest request) {
        return service.addNestedReply(commentId, replyId, request);
    }
}
