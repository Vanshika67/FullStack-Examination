package com.storeforge.config;

import com.storeforge.entity.Module;
import com.storeforge.entity.ModuleDependency;
import com.storeforge.repository.ModuleDependencyRepository;
import com.storeforge.repository.ModuleRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Inserts the six modules and their dependencies at startup, only if they are missing. */
@Component
public class DataInitializer implements ApplicationRunner {

    private final ModuleRepository modules;
    private final ModuleDependencyRepository dependencies;

    public DataInitializer(ModuleRepository modules, ModuleDependencyRepository dependencies) {
        this.modules = modules;
        this.dependencies = dependencies;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        addModule("PRODUCTS", "Product catalogue management.");
        addModule("ACCOUNTS", "User registration and authentication.");
        addModule("CART", "Shopping cart functionality.");
        addModule("ORDERS", "Order management.");
        addModule("CHECKOUT", "Checkout and mock payment functionality.");
        addModule("ADMIN", "Administration dashboard.");

        require("CART", "PRODUCTS", "ACCOUNTS");
        require("ORDERS", "CART", "ACCOUNTS");
        require("CHECKOUT", "CART", "ACCOUNTS", "ORDERS");
        require("ADMIN", "PRODUCTS", "ACCOUNTS", "ORDERS");
    }

    private void addModule(String name, String description) {
        if (modules.findByName(name).isEmpty()) {
            modules.save(new Module(name, description));
        }
    }

    private void require(String name, String... requiredNames) {
        Module module = modules.findByName(name).orElseThrow();
        for (String requiredName : List.of(requiredNames)) {
            Module required = modules.findByName(requiredName).orElseThrow();
            if (!dependencies.existsByModuleAndRequiredModule(module, required)) {
                dependencies.save(new ModuleDependency(module, required));
            }
        }
    }
}
