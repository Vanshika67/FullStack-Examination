package com.storeforge.repository;

import com.storeforge.model.Artifact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArtifactRepository extends JpaRepository<Artifact, Long> {

    List<Artifact> findAllByBuild_IdOrderByCreatedAtDesc(Long buildId);
}
