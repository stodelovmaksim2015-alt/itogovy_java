package com.mediaportal.document;

import com.mediaportal.enums.ContentType;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "comments")
@CompoundIndex(name = "idx_comment_content", def = "{'contentType': 1, 'contentId': 1}")
public class Comment {
    @Id
    private ObjectId id;
    @Version
    private Long version;
    private String contentId;
    private ContentType contentType;
    private String author;
    private String text;
    private Instant createdAt;
    private List<CommentReply> replies = new ArrayList<>();

    protected Comment() {
    }

    public Comment(String contentId, ContentType contentType, String author, String text, Instant createdAt) {
        this.contentId = contentId;
        this.contentType = contentType;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public ObjectId getId() {
        return id;
    }

    public String getContentId() {
        return contentId;
    }

    public ContentType getContentType() {
        return contentType;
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
