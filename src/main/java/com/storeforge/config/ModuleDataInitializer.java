package com.storeforge.config;

import com.storeforge.model.ModuleDependency;
import com.storeforge.model.StoreModule;
import com.storeforge.repository.ModuleDependencyRepository;
import com.storeforge.repository.ModuleRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Component
public class ModuleDataInitializer implements ApplicationRunner {

    private static final Map<String, ModuleDefinition> MODULES = Map.of(
            "PRODUCTS", new ModuleDefinition("Product catalogue management.", List.of()),
            "ACCOUNTS", new ModuleDefinition("User registration and authentication.", List.of()),
            "CART", new ModuleDefinition("Shopping cart functionality.", List.of("PRODUCTS", "ACCOUNTS")),
            "ORDERS", new ModuleDefinition("Order management.", List.of("CART", "ACCOUNTS")),
            "CHECKOUT", new ModuleDefinition("Checkout and mock payment functionality.",
                    List.of("CART", "ACCOUNTS", "ORDERS")),
            "ADMIN", new ModuleDefinition("Administration dashboard.",
                    List.of("PRODUCTS", "ACCOUNTS", "ORDERS"))
    );

    private final ModuleRepository moduleRepository;
    private final ModuleDependencyRepository dependencyRepository;

    public ModuleDataInitializer(
            ModuleRepository moduleRepository,
            ModuleDependencyRepository dependencyRepository) {
        this.moduleRepository = moduleRepository;
        this.dependencyRepository = dependencyRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, StoreModule> modulesByName = new java.util.LinkedHashMap<>();
        MODULES.forEach((name, definition) -> {
            StoreModule module = moduleRepository.findByName(name)
                    .orElseGet(() -> moduleRepository.save(new StoreModule(name, definition.description())));
            modulesByName.put(name, module);
        });

        MODULES.forEach((name, definition) -> {
            StoreModule module = modulesByName.get(name);
            for (String requiredName : definition.dependencies()) {
                StoreModule requiredModule = modulesByName.get(requiredName);
                if (!dependencyRepository.existsByModule_IdAndRequiredModule_Id(
                        module.getId(), requiredModule.getId())) {
                    dependencyRepository.save(new ModuleDependency(module, requiredModule));
                }
            }
        });
    }

    private record ModuleDefinition(String description, List<String> dependencies) {
    }
}
