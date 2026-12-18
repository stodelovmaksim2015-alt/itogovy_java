package com.mediaportal.service;

import com.mediaportal.document.Comment;
import com.mediaportal.dto.request.CommentRequest;
import com.mediaportal.dto.request.CommentReplyRequest;
import com.mediaportal.enums.ContentType;
import com.mediaportal.exception.InvalidRequestException;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.CommentMapper;
import com.mediaportal.repository.ArticleRepository;
import com.mediaportal.repository.VideoRepository;
import com.mediaportal.repository.PodcastRepository;
import com.mediaportal.repository.PodcastEpisodeRepository;
import com.mediaportal.repository.CommentRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {
    @Mock
    private ArticleRepository articles;
    @Mock
    private VideoRepository videos;
    @Mock
    private PodcastRepository podcasts;
    @Mock
    private PodcastEpisodeRepository episodes;
    @Mock
    private CommentRepository comments;
    private CommentService service;

    @BeforeEach
    void setUp() {
        service = new CommentService(articles, videos, podcasts, episodes, comments, new CommentMapper());
    }

    @Test
    void createsCommentForExistingArticle() {
        UUID id = UUID.randomUUID();
        ObjectId commentId = new ObjectId();
        when(articles.existsById(id)).thenReturn(true);
        when(comments.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            ReflectionTestUtils.setField(comment, "id", commentId);
            return comment;
        });

        var result = service.create(ContentType.ARTICLE, id, new CommentRequest("Max", "Text"));

        assertEquals(commentId.toHexString(), result.id());
        assertEquals(id.toString(), result.contentId());
    }

    @Test
    void rejectsMissingContent() {
        UUID id = UUID.randomUUID();
        when(videos.existsById(id)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(ContentType.VIDEO, id, new CommentRequest("Max", "Text")));
    }

    @Test
    void addsRootReply() {
        UUID contentId = UUID.randomUUID();
        ObjectId commentId = new ObjectId();
        Comment comment = new Comment(contentId.toString(), ContentType.ARTICLE, "Max", "Root", Instant.now());
        when(comments.findById(commentId)).thenReturn(Optional.of(comment));
        when(articles.existsById(contentId)).thenReturn(true);

        var result = service.addReply(commentId.toHexString(), new CommentReplyRequest("Max", "Reply"));

        assertEquals("Reply", result.text());
        assertEquals(result.id(), comment.getReplies().getFirst().getReplyId());
        verify(comments).save(comment);
    }

    @Test
    void rejectsInvalidCommentIdentifier() {
        assertThrows(InvalidRequestException.class,
                () -> service.addReply("invalid", new CommentReplyRequest("Max", "Reply")));
    }
}
