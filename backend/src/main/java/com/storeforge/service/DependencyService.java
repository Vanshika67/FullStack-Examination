package com.storeforge.service;

import com.storeforge.dto.ValidationResult;
import com.storeforge.entity.Module;
import com.storeforge.entity.ModuleDependency;
import com.storeforge.repository.ModuleDependencyRepository;
import com.storeforge.repository.ModuleRepository;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/** Dependency engine: validates and resolves module selections. */
@Service
public class DependencyService {

    private final ModuleRepository modules;
    private final ModuleDependencyRepository dependencies;

    public DependencyService(ModuleRepository modules, ModuleDependencyRepository dependencies) {
        this.modules = modules;
        this.dependencies = dependencies;
    }

    /** Checks the names and all direct and indirect dependencies. Never changes the selection. */
    public ValidationResult validate(List<String> names) {
        Set<String> selected = normalize(names);
        String problem = checkNames(selected);
        if (problem != null) {
            return new ValidationResult(false, List.of(), problem);
        }

        Map<String, String> missing = findMissing(selected);
        if (missing.isEmpty()) {
            return new ValidationResult(true, List.of(), "All module dependencies are satisfied");
        }
        List<String> details = new ArrayList<>();
        missing.forEach((module, requiredBy) -> details.add(module + " (required by " + requiredBy + ")"));
        return new ValidationResult(false, List.copyOf(missing.keySet()),
                "Missing dependencies: " + String.join(", ", details));
    }

    /**
     * Returns the selected modules plus everything they need.
     *
     * @throws IllegalArgumentException if the selection is empty or has an invalid name
     */
    public List<String> resolve(List<String> names) {
        Set<String> selected = normalize(names);
        String problem = checkNames(selected);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
        Set<String> result = new LinkedHashSet<>(selected);
        result.addAll(findMissing(selected).keySet());
        return List.copyOf(result);
    }

    /** Upper case, trimmed, without duplicates. */
    private Set<String> normalize(List<String> names) {
        Set<String> result = new LinkedHashSet<>();
        if (names != null) {
            for (String name : names) {
                result.add(String.valueOf(name).trim().toUpperCase(Locale.ROOT));
            }
        }
        return result;
    }

    private String checkNames(Set<String> selected) {
        if (selected.isEmpty()) {
            return "Select at least one module";
        }
        Set<String> known = new LinkedHashSet<>();
        for (Module module : modules.findAll()) {
            known.add(module.getName());
        }
        List<String> invalid = selected.stream().filter(name -> !known.contains(name)).toList();
        return invalid.isEmpty() ? null : "Invalid module: " + String.join(", ", invalid);
    }

    /**
     * Walks the dependency graph level by level, so indirect dependencies are found too.
     * Result: missing module -> the module that first required it.
     */
    private Map<String, String> findMissing(Set<String> selected) {
        List<ModuleDependency> rules = dependencies.findAllByOrderByIdAsc();
        Map<String, String> missing = new LinkedHashMap<>();
        Deque<String> toCheck = new ArrayDeque<>(selected);
        while (!toCheck.isEmpty()) {
            String current = toCheck.removeFirst();
            for (ModuleDependency rule : rules) {
                String required = rule.getRequiredModule().getName();
                if (rule.getModule().getName().equals(current)
                        && !selected.contains(required) && !missing.containsKey(required)) {
                    missing.put(required, current);
                    toCheck.addLast(required);
                }
            }
        }
        return missing;
    }
}
