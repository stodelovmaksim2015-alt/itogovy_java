package com.mediaportal;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.mongodb.MongoDBContainer;
import com.mediaportal.repository.CommentRepository;
import org.bson.types.ObjectId;

import java.util.UUID;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class MediaportalApplicationTests {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Container
    @ServiceConnection
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:8.0");

    @Autowired
    private CommentRepository comments;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void articleCrud() throws Exception {
        String path = "/api/articles";
        String id = create(path, """
                {"title":"Java","text":"Article text","author":"Max","publicationDate":"2026-12-18"}
                """);

        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(id)));
        mvc.perform(get(path + "/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java"))
                .andExpect(jsonPath("$.publicationDate").value("2026-12-18"));
        mvc.perform(put(path + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Updated article","text":"New text","author":"Max","publicationDate":"2026-12-19"}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Updated article"));
        mvc.perform(delete(path + "/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get(path + "/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void videoCrud() throws Exception {
        String path = "/api/videos";
        String id = create(path, """
                {"title":"Video","url":"https://example.com/video.mp4","duration":120}
                """);

        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(id)));
        mvc.perform(get(path + "/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.duration").value(120));
        mvc.perform(put(path + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Updated video","url":"https://example.com/new.mp4","duration":180}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.duration").value(180));
        mvc.perform(delete(path + "/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get(path + "/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void podcastAndEpisodeCrud() throws Exception {
        String podcastId = create("/api/podcasts", """
                {"title":"Java podcast"}
                """);
        String podcastPath = "/api/podcasts/" + podcastId;
        String episodePath = podcastPath + "/episodes";
        String episodeId = create(episodePath, episode(2));
        String firstId = create(episodePath, episode(1));

        mvc.perform(get("/api/podcasts")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(podcastId)));
        mvc.perform(get(podcastPath)).andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andExpect(jsonPath("$.episodes[0].id").value(firstId));
        mvc.perform(get(episodePath)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].episodeNumber").value(1));
        mvc.perform(get(episodePath + "/{id}", episodeId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.podcastId").value(podcastId));
        mvc.perform(put(podcastPath).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Updated podcast"}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated podcast"))
                .andExpect(jsonPath("$.episodes.length()").value(2));
        mvc.perform(put(episodePath + "/{id}", episodeId).contentType(MediaType.APPLICATION_JSON)
                .content(episode(3))).andExpect(status().isOk())
                .andExpect(jsonPath("$.episodeNumber").value(3));
        mvc.perform(delete(episodePath + "/{id}", episodeId)).andExpect(status().isNoContent());
        mvc.perform(get(episodePath + "/{id}", episodeId)).andExpect(status().isNotFound());
        mvc.perform(delete(podcastPath)).andExpect(status().isNoContent());
        mvc.perform(get(podcastPath)).andExpect(status().isNotFound());
        assertEquals(0L, jdbc.queryForObject("select count(*) from podcast_episodes where podcast_id = ?",
                Long.class, UUID.fromString(podcastId)).longValue());
    }

    @Test
    void rejectsDuplicateEpisodeAndWrongParent() throws Exception {
        String firstPodcast = create("/api/podcasts", "{\"title\":\"First\"}");
        String secondPodcast = create("/api/podcasts", "{\"title\":\"Second\"}");
        String firstPath = "/api/podcasts/" + firstPodcast + "/episodes";
        String secondPath = "/api/podcasts/" + secondPodcast + "/episodes";
        String episodeId = create(firstPath, episode(1));
        String otherEpisodeId = create(firstPath, episode(2));
        create(secondPath, episode(1));

        mvc.perform(post(firstPath).contentType(MediaType.APPLICATION_JSON).content(episode(1)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        mvc.perform(put(firstPath + "/{id}", otherEpisodeId).contentType(MediaType.APPLICATION_JSON)
                .content(episode(1))).andExpect(status().isConflict());
        mvc.perform(get(secondPath + "/{id}", episodeId)).andExpect(status().isNotFound());
        mvc.perform(get("/api/podcasts/{id}/episodes", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidRequests() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":" ","text":"","author":"","publicationDate":null}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.publicationDate").exists());
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Video","url":"ftp://example.com/video.mp4","duration":0}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.url").exists())
                .andExpect(jsonPath("$.fieldErrors.duration").exists());
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
        String podcastId = create("/api/podcasts", "{\"title\":\"Podcast\"}");
        mvc.perform(post("/api/podcasts/{id}/episodes", podcastId)
                .contentType(MediaType.APPLICATION_JSON).content(episode(0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.episodeNumber").exists());
    }

    @Test
    void returnsConsistentHttpErrors() throws Exception {
        mvc.perform(get("/api/articles/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value("Article not found"))
                .andExpect(jsonPath("$.fieldErrors").isMap());
        mvc.perform(get("/api/videos/not-a-uuid")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(post("/api/articles/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed()).andExpect(jsonPath("$.status").value(405));
        mvc.perform(post("/api/articles").contentType(MediaType.TEXT_PLAIN).content("text"))
                .andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void migrationAppliedToTestDatabase() {
        Long count = jdbc.queryForObject(
                "select count(*) from flyway_schema_history where version = '1' and success = true",
                Long.class);
        assertEquals(1L, count.longValue());
    }

    @Test
    void createsCommentTreeAndCleansUpAfterArticleDeletion() throws Exception {
        String articleId = create("/api/articles", """
                {"title":"Comment article","text":"Text","author":"Max","publicationDate":"2026-12-18"}
                """);
        String path = "/api/content/ARTICLE/" + articleId + "/comments";
        String commentId = createComment(path, "Root");
        String replyId = createComment("/api/comments/" + commentId + "/replies", "First reply");
        createComment("/api/comments/" + commentId + "/replies/" + replyId + "/replies", "Nested reply");

        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(commentId))
                .andExpect(jsonPath("$[0].replies[0].id").value(replyId))
                .andExpect(jsonPath("$[0].replies[0].replies[0].text").value("Nested reply"));

        mvc.perform(delete("/api/articles/{id}", articleId)).andExpect(status().isNoContent());
        assertFalse(comments.existsById(new ObjectId(commentId)));
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }

    @Test
    void checksCommentValidationAndMissingResources() throws Exception {
        mvc.perform(post("/api/content/ARTICLE/{id}/comments", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(commentBody("Root")))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/comments/not-an-object-id/replies")
                .contentType(MediaType.APPLICATION_JSON).content(commentBody("Reply")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/comments/{id}/replies", new ObjectId().toHexString())
                .contentType(MediaType.APPLICATION_JSON).content(commentBody("Reply")))
                .andExpect(status().isNotFound());
        String videoId = create("/api/videos", """
                {"title":"Comment video","url":"https://example.com/video.mp4","duration":60}
                """);
        mvc.perform(post("/api/content/VIDEO/{id}/comments", videoId)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.author").exists())
                .andExpect(jsonPath("$.fieldErrors.text").exists());
        String commentId = createComment("/api/content/VIDEO/" + videoId + "/comments", "Root");
        mvc.perform(post("/api/comments/{id}/replies/{replyId}/replies", commentId, UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(commentBody("Reply")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/videos/{id}", videoId)).andExpect(status().isNoContent());
        assertFalse(comments.existsById(new ObjectId(commentId)));
    }

    @Test
    void removesCommentsOnPodcastAndCascadingEpisodes() throws Exception {
        String podcastId = create("/api/podcasts", """
                {"title":"Comment podcast"}
                """);
        String episodeId = create("/api/podcasts/" + podcastId + "/episodes", episode(1));
        String podcastComment = createComment("/api/content/PODCAST/" + podcastId + "/comments", "Podcast");
        String episodeComment = createComment("/api/content/PODCAST_EPISODE/" + episodeId + "/comments", "Episode");

        mvc.perform(delete("/api/podcasts/{id}", podcastId)).andExpect(status().isNoContent());

        assertFalse(comments.existsById(new ObjectId(podcastComment)));
        assertFalse(comments.existsById(new ObjectId(episodeComment)));
    }

    @Test
    void openApiDocumentsAllOperations() throws Exception {
        String json = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("MediaPortal API"))
                .andReturn().getResponse().getContentAsString();
        Map<String, Map<String, Object>> paths = JsonPath.read(json, "$.paths");
        int count = 0;
        for (var entry : paths.entrySet()) {
            for (var operation : entry.getValue().entrySet()) {
                String expected = switch (operation.getKey()) {
                    case "post" -> "201";
                    case "delete" -> "204";
                    case "get", "put" -> "200";
                    default -> null;
                };
                if (expected != null) {
                    count++;
                    Map<?, ?> metadata = (Map<?, ?>) operation.getValue();
                    Map<?, ?> responses = (Map<?, ?>) metadata.get("responses");
                    org.junit.jupiter.api.Assertions.assertTrue(responses.containsKey(expected),
                            entry.getKey() + " " + operation.getKey());
                }
            }
        }
        assertEquals(24, count);
    }

    private String createComment(String path, String text) throws Exception {
        String json = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(commentBody(text)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isString())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.id");
    }

    private String commentBody(String text) {
        return """
                {"author":"Max","text":"%s"}
                """.formatted(text);
    }

    private String create(String path, String body) throws Exception {
        String json = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isString())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.id");
    }

    private String episode(int number) {
        return """
                {"episodeNumber":%d,"title":"Episode","audioUrl":"https://example.com/episode.mp3","duration":120}
                """.formatted(number);
    }
}
