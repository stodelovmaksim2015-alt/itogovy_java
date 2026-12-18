package com.mediaportal.mapper;

import com.mediaportal.dto.request.VideoRequest;
import com.mediaportal.dto.response.VideoResponse;
import com.mediaportal.entity.Video;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {
    public Video toEntity(VideoRequest request) {
        return new Video(request.title(), request.url(), request.duration());
    }

    public void update(Video entity, VideoRequest request) {
        entity.setTitle(request.title());
        entity.setUrl(request.url());
        entity.setDuration(request.duration());
    }

    public VideoResponse toResponse(Video entity) {
        return new VideoResponse(
            entity.getId(),
            entity.getTitle(),
            entity.getUrl(),
            entity.getDuration()
        );
    }
}
