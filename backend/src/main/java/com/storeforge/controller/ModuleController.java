package com.storeforge.controller;

import com.storeforge.dto.ModuleResponse;
import com.storeforge.service.ModuleService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping
    public List<ModuleResponse> getModules() {
        return moduleService.getAvailableModules();
    }
}
