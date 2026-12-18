package com.mediaportal.service;

import com.mediaportal.document.Comment;
import com.mediaportal.document.CommentReply;
import com.mediaportal.dto.request.CommentRequest;
import com.mediaportal.dto.request.CommentReplyRequest;
import com.mediaportal.dto.response.CommentResponse;
import com.mediaportal.dto.response.CommentReplyResponse;
import com.mediaportal.enums.ContentType;
import com.mediaportal.exception.InvalidRequestException;
import com.mediaportal.exception.ResourceConflictException;
import com.mediaportal.exception.ResourceNotFoundException;
import com.mediaportal.mapper.CommentMapper;
import com.mediaportal.repository.ArticleRepository;
import com.mediaportal.repository.VideoRepository;
import com.mediaportal.repository.PodcastRepository;
import com.mediaportal.repository.PodcastEpisodeRepository;
import com.mediaportal.repository.CommentRepository;
import org.bson.types.ObjectId;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class CommentService {
    private static final int MAX_REPLY_DEPTH = 10;
    private static final int MAX_SAVE_ATTEMPTS = 3;

    private final ArticleRepository articleRepository;
    private final VideoRepository videoRepository;
    private final PodcastRepository podcastRepository;
    private final PodcastEpisodeRepository episodeRepository;
    private final CommentRepository commentRepository;
    private final CommentMapper mapper;

    public CommentService(ArticleRepository articleRepository, VideoRepository videoRepository,
                          PodcastRepository podcastRepository, PodcastEpisodeRepository episodeRepository,
                          CommentRepository commentRepository, CommentMapper mapper) {
        this.articleRepository = articleRepository;
        this.videoRepository = videoRepository;
        this.podcastRepository = podcastRepository;
        this.episodeRepository = episodeRepository;
        this.commentRepository = commentRepository;
        this.mapper = mapper;
    }

    public CommentResponse create(ContentType type, UUID contentId, CommentRequest request) {
        ensureContentExists(type, contentId);
        Comment comment = commentRepository.save(new Comment(contentId.toString(), type, request.author(),
                request.text(), Instant.now().truncatedTo(ChronoUnit.MILLIS)));
        if (!contentExists(type, contentId)) {
            commentRepository.deleteById(comment.getId());
            throw new ResourceNotFoundException("Content not found");
        }
        return mapper.toResponse(comment);
    }

    public List<CommentResponse> getAll(ContentType type, UUID contentId) {
        ensureContentExists(type, contentId);
        return commentRepository.findAllByContentTypeAndContentIdOrderByCreatedAtAsc(type, contentId.toString())
                .stream().map(mapper::toResponse).toList();
    }

    public CommentReplyResponse addReply(String commentId, CommentReplyRequest request) {
        return addReply(commentId, null, request);
    }

    public CommentReplyResponse addNestedReply(String commentId, UUID replyId, CommentReplyRequest request) {
        return addReply(commentId, replyId.toString(), request);
    }

    private CommentReplyResponse addReply(String commentId, String parentReplyId, CommentReplyRequest request) {
        if (!ObjectId.isValid(commentId)) {
            throw new InvalidRequestException("Invalid comment identifier");
        }
        ObjectId id = new ObjectId(commentId);
        CommentReply reply = new CommentReply(request.author(), request.text(),
                Instant.now().truncatedTo(ChronoUnit.MILLIS));

        for (int attempt = 0; attempt < MAX_SAVE_ATTEMPTS; attempt++) {
            Comment comment = commentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
            ensureContentExists(comment.getContentType(), UUID.fromString(comment.getContentId()));

            if (parentReplyId == null) {
                comment.getReplies().add(reply);
            } else {
                ReplyMatch parent = findReply(comment.getReplies(), parentReplyId, 1);
                if (parent == null) {
                    throw new ResourceNotFoundException("Reply not found");
                }
                if (parent.depth() >= MAX_REPLY_DEPTH) {
                    throw new InvalidRequestException("Maximum reply depth exceeded");
                }
                parent.reply().getReplies().add(reply);
            }

            try {
                commentRepository.save(comment);
                return mapper.toResponse(reply);
            } catch (OptimisticLockingFailureException ex) {
                if (attempt + 1 == MAX_SAVE_ATTEMPTS) {
                    throw new ResourceConflictException("Comment was modified concurrently");
                }
            }
        }
        throw new ResourceConflictException("Comment was modified concurrently");
    }

    private ReplyMatch findReply(List<CommentReply> replies, String id, int depth) {
        for (CommentReply reply : replies) {
            if (reply.getReplyId().equals(id)) {
                return new ReplyMatch(reply, depth);
            }
            ReplyMatch match = findReply(reply.getReplies(), id, depth + 1);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private void ensureContentExists(ContentType type, UUID id) {
        if (!contentExists(type, id)) {
            throw new ResourceNotFoundException("Content not found");
        }
    }

    private boolean contentExists(ContentType type, UUID id) {
        return switch (type) {
            case ARTICLE -> articleRepository.existsById(id);
            case VIDEO -> videoRepository.existsById(id);
            case PODCAST -> podcastRepository.existsById(id);
            case PODCAST_EPISODE -> episodeRepository.existsById(id);
        };
    }

    private record ReplyMatch(CommentReply reply, int depth) {
    }
}
