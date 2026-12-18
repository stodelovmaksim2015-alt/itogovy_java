package com.mediaportal.service;

import com.mediaportal.enums.ContentType;

import java.util.UUID;

public record ContentDeletedEvent(ContentType contentType, UUID contentId) {
}
