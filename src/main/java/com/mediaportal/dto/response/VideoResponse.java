package com.mediaportal.dto.response;

import java.util.UUID;

public record VideoResponse(
    UUID id,
    String title,
    String url,
    Integer duration
) {
}
