package com.mediaportal.mapper;

import com.mediaportal.document.Comment;
import com.mediaportal.document.CommentReply;
import com.mediaportal.dto.response.CommentResponse;
import com.mediaportal.dto.response.CommentReplyResponse;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {
    public CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
            comment.getId().toHexString(),
            comment.getContentId(),
            comment.getContentType(),
            comment.getAuthor(),
            comment.getText(),
            comment.getCreatedAt(),
            comment.getReplies().stream().map(this::toResponse).toList()
        );
    }

    public CommentReplyResponse toResponse(CommentReply reply) {
        return new CommentReplyResponse(
            reply.getReplyId(),
            reply.getAuthor(),
            reply.getText(),
            reply.getCreatedAt(),
            reply.getReplies().stream().map(this::toResponse).toList()
        );
    }
}
