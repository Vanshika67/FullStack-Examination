package com.storeforge.repository;

import com.storeforge.entity.Artifact;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtifactRepository extends JpaRepository<Artifact, Long> {

    Optional<Artifact> findFirstByBuildIdOrderByIdDesc(Long buildId);
}
