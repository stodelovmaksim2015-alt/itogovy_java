package com.mediaportal.repository;

import com.mediaportal.document.Comment;
import com.mediaportal.enums.ContentType;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, ObjectId> {
    List<Comment> findAllByContentTypeAndContentIdOrderByCreatedAtAsc(ContentType contentType, String contentId);
}
