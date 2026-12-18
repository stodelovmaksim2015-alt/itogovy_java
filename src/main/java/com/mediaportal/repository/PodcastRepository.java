package com.mediaportal.repository;

import com.mediaportal.entity.Podcast;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PodcastRepository extends JpaRepository<Podcast, UUID> {
}
