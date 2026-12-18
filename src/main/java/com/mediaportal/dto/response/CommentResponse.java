package com.mediaportal.dto.response;

import com.mediaportal.enums.ContentType;

import java.time.Instant;
import java.util.List;

public record CommentResponse(
    String id,
    String contentId,
    ContentType contentType,
    String author,
    String text,
    Instant createdAt,
    List<CommentReplyResponse> replies
) {
}
