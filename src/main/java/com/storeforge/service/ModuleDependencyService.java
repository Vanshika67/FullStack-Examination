package com.storeforge.service;

import com.storeforge.model.ModuleDependency;
import com.storeforge.model.StoreModule;
import com.storeforge.repository.ModuleDependencyRepository;
import com.storeforge.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ModuleDependencyService {

    private final ModuleRepository moduleRepository;
    private final ModuleDependencyRepository dependencyRepository;

    public ModuleDependencyService(
            ModuleRepository moduleRepository,
            ModuleDependencyRepository dependencyRepository) {
        this.moduleRepository = moduleRepository;
        this.dependencyRepository = dependencyRepository;
    }

    public List<StoreModule> getAllModules() {
        return moduleRepository.findAllByOrderByIdAsc();
    }

    public ModuleValidationResponse validateModules(List<String> selectedModules) {
        List<String> requested = normalize(selectedModules);
        List<StoreModule> modules = moduleRepository.findAllByOrderByIdAsc();
        Map<String, StoreModule> modulesByName = new LinkedHashMap<>();
        for (StoreModule module : modules) {
            modulesByName.put(module.getName(), module);
        }

        List<String> invalidModules = requested.stream()
                .filter(name -> !modulesByName.containsKey(name))
                .toList();
        if (!invalidModules.isEmpty()) {
            return new ModuleValidationResponse(false, List.of(), invalidModules,
                    "Unknown module names: " + String.join(", ", invalidModules), List.of());
        }

        List<String> resolved = resolve(requested, modulesByName, dependencyRepository.findAllByOrderByIdAsc());
        Set<String> selected = new LinkedHashSet<>(requested);
        List<String> missing = resolved.stream()
                .filter(name -> !selected.contains(name))
                .toList();

        String message = missing.isEmpty()
                ? "All selected modules and their dependencies are present."
                : "Missing dependencies: " + String.join(", ", missing);
        return new ModuleValidationResponse(missing.isEmpty(), missing, List.of(), message, resolved);
    }

    public List<String> resolveDependencies(List<String> selectedModules) {
        List<String> requested = normalize(selectedModules);
        List<StoreModule> modules = moduleRepository.findAllByOrderByIdAsc();
        Map<String, StoreModule> modulesByName = new LinkedHashMap<>();
        for (StoreModule module : modules) {
            modulesByName.put(module.getName(), module);
        }

        List<String> invalidModules = requested.stream()
                .filter(name -> !modulesByName.containsKey(name))
                .toList();
        if (!invalidModules.isEmpty()) {
            throw new IllegalArgumentException("Unknown module names: " + String.join(", ", invalidModules));
        }

        return resolve(requested, modulesByName, dependencyRepository.findAllByOrderByIdAsc());
    }

    private List<String> resolve(
            Collection<String> requested,
            Map<String, StoreModule> modulesByName,
            List<ModuleDependency> dependencies) {
        Map<String, List<String>> dependencyNames = new LinkedHashMap<>();
        for (ModuleDependency dependency : dependencies) {
            dependencyNames.computeIfAbsent(dependency.getModule().getName(), ignored -> new ArrayList<>())
                    .add(dependency.getRequiredModule().getName());
        }

        List<String> resolved = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        Set<String> visiting = new LinkedHashSet<>();
        for (String name : requested) {
            visit(name, modulesByName, dependencyNames, visited, visiting, resolved);
        }
        return List.copyOf(resolved);
    }

    private void visit(
            String name,
            Map<String, StoreModule> modulesByName,
            Map<String, List<String>> dependencyNames,
            Set<String> visited,
            Set<String> visiting,
            List<String> resolved) {
        if (visited.contains(name)) {
            return;
        }
        if (!visiting.add(name)) {
            List<String> cycle = new ArrayList<>(visiting);
            cycle.add(name);
            throw new IllegalStateException("Circular module dependency detected: " + String.join(" -> ", cycle));
        }

        for (String requiredName : dependencyNames.getOrDefault(name, List.of())) {
            if (!modulesByName.containsKey(requiredName)) {
                throw new IllegalStateException("Dependency references unknown module: " + requiredName);
            }
            visit(requiredName, modulesByName, dependencyNames, visited, visiting, resolved);
        }

        visiting.remove(name);
        visited.add(name);
        resolved.add(name);
    }

    private List<String> normalize(List<String> selectedModules) {
        if (selectedModules == null) {
            return List.of();
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String name : selectedModules) {
            normalized.add(name == null ? "" : name.trim().toUpperCase(Locale.ROOT));
        }
        return List.copyOf(normalized);
    }
}
