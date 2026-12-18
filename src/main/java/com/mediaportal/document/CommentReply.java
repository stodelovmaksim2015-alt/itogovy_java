package com.mediaportal.document;

import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CommentReply {
    @Field("id")
    private String replyId;
    private String author;
    private String text;
    private Instant createdAt;
    private List<CommentReply> replies = new ArrayList<>();

    protected CommentReply() {
    }

    public CommentReply(String author, String text, Instant createdAt) {
        this.replyId = UUID.randomUUID().toString();
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public String getReplyId() {
        return replyId;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<CommentReply> getReplies() {
        return replies;
    }
}
