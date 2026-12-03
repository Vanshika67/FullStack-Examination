package com.storeforge.service;

import java.util.List;

public record ModuleValidationResponse(
        boolean valid,
        List<String> missingDependencies,
        List<String> invalidModules,
        String message,
        List<String> resolvedModules) {

    public ModuleValidationResponse {
        missingDependencies = List.copyOf(missingDependencies);
        invalidModules = List.copyOf(invalidModules);
        resolvedModules = List.copyOf(resolvedModules);
    }
}
