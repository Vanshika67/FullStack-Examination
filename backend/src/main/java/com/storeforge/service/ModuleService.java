package com.storeforge.service;

import com.storeforge.dto.ModuleResponse;
import com.storeforge.entity.Module;
import com.storeforge.entity.ModuleDependency;
import com.storeforge.repository.ModuleDependencyRepository;
import com.storeforge.repository.ModuleRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ModuleService {

    private final ModuleRepository modules;
    private final ModuleDependencyRepository dependencies;

    public ModuleService(ModuleRepository modules, ModuleDependencyRepository dependencies) {
        this.modules = modules;
        this.dependencies = dependencies;
    }

    public List<ModuleResponse> getAvailableModules() {
        List<ModuleDependency> rules = dependencies.findAllByOrderByIdAsc();
        return modules.findAll(Sort.by("id")).stream()
                .map(module -> toResponse(module, rules))
                .toList();
    }

    private ModuleResponse toResponse(Module module, List<ModuleDependency> rules) {
        String code = module.getName();
        // API contract: id = module code, name = readable name
        String displayName = code.charAt(0) + code.substring(1).toLowerCase(java.util.Locale.ROOT);
        List<String> required = rules.stream()
                .filter(rule -> rule.getModule().getName().equals(code))
                .map(rule -> rule.getRequiredModule().getName())
                .toList();
        return new ModuleResponse(code, displayName, module.getDescription(), required);
    }
}
