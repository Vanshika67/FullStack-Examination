package com.storeforge.repository;

import com.storeforge.model.GenerationJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GenerationJobRepository extends JpaRepository<GenerationJob, Long> {

    List<GenerationJob> findAllByBuild_IdOrderByStartedAtDesc(Long buildId);
}
