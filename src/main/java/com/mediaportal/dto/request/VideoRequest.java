package com.mediaportal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
    @NotBlank(message = "Title must not be blank")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    String title,

    @NotBlank(message = "URL must not be blank")
    @Size(max = 2048, message = "URL must not exceed 2048 characters")
    @URL(regexp = "(?i)^https?://[^\\s/?#]+(?:[/?#][^\\s]*)?$", message = "URL must be a valid HTTP or HTTPS URL")
    String url,

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be positive")
    Integer duration
) {
}
