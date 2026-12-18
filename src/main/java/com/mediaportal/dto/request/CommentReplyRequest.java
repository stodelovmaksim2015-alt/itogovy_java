package com.mediaportal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentReplyRequest(
    @NotBlank(message = "Author must not be blank")
    @Size(max = 255, message = "Author must not exceed 255 characters")
    String author,

    @NotBlank(message = "Text must not be blank")
    @Size(max = 5000, message = "Text must not exceed 5000 characters")
    String text
) {
}
