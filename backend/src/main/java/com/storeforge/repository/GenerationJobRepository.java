package com.storeforge.repository;

import com.storeforge.entity.GenerationJob;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenerationJobRepository extends JpaRepository<GenerationJob, Long> {

    List<GenerationJob> findByBuildIdOrderByIdDesc(Long buildId);
}
