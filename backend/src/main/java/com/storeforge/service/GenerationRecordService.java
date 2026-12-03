package com.storeforge.service;

import com.storeforge.entity.Artifact;
import com.storeforge.entity.Build;
import com.storeforge.entity.GenerationJob;
import com.storeforge.repository.ArtifactRepository;
import com.storeforge.repository.GenerationJobRepository;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Saves generation job and artifact details. */
@Service
public class GenerationRecordService {

    private final GenerationJobRepository jobs;
    private final ArtifactRepository artifacts;

    public GenerationRecordService(GenerationJobRepository jobs, ArtifactRepository artifacts) {
        this.jobs = jobs;
        this.artifacts = artifacts;
    }

    public GenerationJob startJob(Build build) {
        return jobs.save(new GenerationJob(build));
    }

    public GenerationJob finishJob(GenerationJob job, GenerationJob.Status result) {
        job.finish(result);
        return jobs.save(job);
    }

    public Artifact saveArtifact(Build build, String fileName, Path filePath) {
        return artifacts.save(new Artifact(build, fileName, filePath.toString()));
    }

    public List<GenerationJob> getJobs(Long buildId) {
        return jobs.findByBuildIdOrderByIdDesc(buildId);
    }

    public Optional<Artifact> getLatestArtifact(Long buildId) {
        return artifacts.findFirstByBuildIdOrderByIdDesc(buildId);
    }
}
