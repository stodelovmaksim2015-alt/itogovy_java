package com.mediaportal.dto.response;

import java.time.Instant;
import java.util.List;

public record CommentReplyResponse(
    String id,
    String author,
    String text,
    Instant createdAt,
    List<CommentReplyResponse> replies
) {
}
