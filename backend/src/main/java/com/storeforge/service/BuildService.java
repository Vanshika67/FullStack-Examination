package com.storeforge.service;

import com.storeforge.dto.BuildRequest;
import com.storeforge.dto.BuildResponse;
import com.storeforge.dto.ValidationResult;
import com.storeforge.entity.Build;
import com.storeforge.entity.GenerationJob;
import com.storeforge.entity.Module;
import com.storeforge.exception.ApiException;
import com.storeforge.repository.ModuleRepository;
import com.storeforge.repository.BuildRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class BuildService {

    private final BuildRepository repository;
    private final DependencyService dependencyService;
    private final ProjectGeneratorService generator;
    private final ModuleRepository moduleRepository;
    private final GenerationRecordService records;

    public BuildService(BuildRepository repository, DependencyService dependencyService,
                        ProjectGeneratorService generator, ModuleRepository moduleRepository,
                        GenerationRecordService records) {
        this.repository = repository;
        this.dependencyService = dependencyService;
        this.generator = generator;
        this.moduleRepository = moduleRepository;
        this.records = records;
    }

    public Long create(BuildRequest request) {
        ValidationResult result = dependencyService.validate(request.selectedModules());
        if (!result.valid()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, result.message());
        }
        List<Module> modules = request.selectedModules().stream()
                .map(name -> name.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .map(name -> moduleRepository.findByName(name).orElseThrow())
                .toList();
        return repository.save(new Build(request.projectName(), modules)).getId();
    }

    public BuildResponse get(Long id) {
        Build build = find(id);
        List<String> modules = moduleNames(build);
        return new BuildResponse(build.getId(), build.getProjectName(), modules,
                build.getStatus().name(), build.getCreatedAt());
    }

    public void generate(Long id) {
        Build build = find(id);
        GenerationJob job = records.startJob(build);
        try {
            generator.generate(build.getId(), build.getProjectName(), moduleNames(build));
        } catch (Exception ex) {
            build.setStatus(Build.Status.FAILED);
            repository.save(build);
            records.finishJob(job, GenerationJob.Status.FAILED);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Project generation failed", ex);
        }
        build.setStatus(Build.Status.GENERATED);
        repository.save(build);
        records.saveArtifact(build, build.getProjectName() + ".zip", generator.zipPath(id));
        records.finishJob(job, GenerationJob.Status.COMPLETED);
    }

    /** Returns the ZIP of a successfully generated build. */
    public Path getZip(Long id) {
        Build build = find(id);
        Path zip = generator.zipPath(id);
        if (build.getStatus() != Build.Status.GENERATED || !Files.exists(zip)) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "ZIP is not available. Generate the project first.");
        }
        return zip;
    }

    private List<String> moduleNames(Build build) {
        return build.getModules().stream()
                .sorted(Comparator.comparing(Module::getId))
                .map(Module::getName)
                .toList();
    }

    private Build find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Build not found: " + id));
    }
}
