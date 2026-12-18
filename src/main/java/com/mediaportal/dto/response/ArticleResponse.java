package com.mediaportal.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record ArticleResponse(
    UUID id,
    String title,
    String text,
    String author,
    LocalDate publicationDate
) {
}
