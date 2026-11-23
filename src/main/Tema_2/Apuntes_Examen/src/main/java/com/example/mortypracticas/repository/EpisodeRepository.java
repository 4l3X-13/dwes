package com.example.mortypracticas.repository;

import com.example.mortypracticas.model.Episode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {
}
