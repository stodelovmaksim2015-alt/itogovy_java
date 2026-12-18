package com.mediaportal.mapper;

import com.mediaportal.dto.request.ArticleRequest;
import com.mediaportal.dto.response.ArticleResponse;
import com.mediaportal.entity.Article;
import org.springframework.stereotype.Component;

@Component
public class ArticleMapper {
    public Article toEntity(ArticleRequest request) {
        return new Article(request.title(), request.text(), request.author(), request.publicationDate());
    }

    public void update(Article entity, ArticleRequest request) {
        entity.setTitle(request.title());
        entity.setText(request.text());
        entity.setAuthor(request.author());
        entity.setPublicationDate(request.publicationDate());
    }

    public ArticleResponse toResponse(Article entity) {
        return new ArticleResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getText(),
            entity.getAuthor(),
            entity.getPublicationDate()
        );
    }
}
