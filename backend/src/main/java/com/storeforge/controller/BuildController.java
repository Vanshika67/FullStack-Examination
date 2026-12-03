package com.storeforge.controller;

import com.storeforge.dto.ApiResponse;
import com.storeforge.dto.BuildCreatedResponse;
import com.storeforge.dto.BuildRequest;
import com.storeforge.dto.BuildResponse;
import com.storeforge.service.BuildService;
import jakarta.validation.Valid;
import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/builds")
public class BuildController {

    private final BuildService buildService;

    public BuildController(BuildService buildService) {
        this.buildService = buildService;
    }

    @PostMapping
    public ResponseEntity<BuildCreatedResponse> create(@Valid @RequestBody BuildRequest request) {
        Long id = buildService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BuildCreatedResponse(true, id, "Build created successfully"));
    }

    @GetMapping("/{id}")
    public BuildResponse get(@PathVariable("id") Long id) {
        return buildService.get(id);
    }

    @PostMapping("/{id}/generate")
    public ApiResponse generate(@PathVariable("id") Long id) {
        buildService.generate(id);
        return new ApiResponse(true, "Project generated successfully");
    }

    @GetMapping("/{id}/zip")
    public ResponseEntity<Resource> download(@PathVariable("id") Long id) {
        Path zip = buildService.getZip(id);
        String fileName = buildService.get(id).projectName() + ".zip";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(new FileSystemResource(zip));
    }
}
