package com.mediaportal.service;

import com.mediaportal.document.Comment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class CommentCleanupListener {
    private static final Logger log = LoggerFactory.getLogger(CommentCleanupListener.class);
    private final MongoTemplate mongoTemplate;

    public CommentCleanupListener(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void cleanup(ContentDeletedEvent event) {
        try {
            mongoTemplate.remove(Query.query(Criteria.where("contentType").is(event.contentType())
                    .and("contentId").is(event.contentId().toString())), Comment.class);
        } catch (RuntimeException ex) {
            log.error("Failed to remove comments for {} {}", event.contentType(), event.contentId(), ex);
        }
    }
}
