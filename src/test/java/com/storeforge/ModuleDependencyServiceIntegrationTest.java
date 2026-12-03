package com.storeforge;

import com.storeforge.config.ModuleDataInitializer;
import com.storeforge.model.Build;
import com.storeforge.model.BuildModule;
import com.storeforge.model.ModuleDependency;
import com.storeforge.model.StoreModule;
import com.storeforge.repository.BuildModuleRepository;
import com.storeforge.repository.BuildRepository;
import com.storeforge.repository.ModuleDependencyRepository;
import com.storeforge.repository.ModuleRepository;
import com.storeforge.service.ModuleDependencyService;
import com.storeforge.service.ModuleValidationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ModuleDependencyServiceIntegrationTest {

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private ModuleDependencyRepository dependencyRepository;

    @Autowired
    private ModuleDependencyService dependencyService;

    @Autowired
    private ModuleDataInitializer initializer;

    @Autowired
    private BuildRepository buildRepository;

    @Autowired
    private BuildModuleRepository buildModuleRepository;

    @Test
    void initializesSixModulesAndExactDependenciesIdempotently() throws Exception {
        assertThat(moduleRepository.findAll()).hasSize(6);
        assertThat(dependencyNames()).containsExactlyInAnyOrder(
                "CART>PRODUCTS", "CART>ACCOUNTS",
                "ORDERS>CART", "ORDERS>ACCOUNTS",
                "CHECKOUT>CART", "CHECKOUT>ACCOUNTS", "CHECKOUT>ORDERS",
                "ADMIN>PRODUCTS", "ADMIN>ACCOUNTS", "ADMIN>ORDERS");

        ApplicationArguments args = new DefaultApplicationArguments(new String[0]);
        initializer.run(args);

        assertThat(moduleRepository.findAll()).hasSize(6);
        assertThat(dependencyRepository.findAll()).hasSize(10);
    }

    @Test
    void productsSelectionHasNoMissingDependencies() {
        ModuleValidationResponse result = dependencyService.validateModules(List.of("PRODUCTS"));

        assertThat(result.valid()).isTrue();
        assertThat(result.missingDependencies()).isEmpty();
        assertThat(result.resolvedModules()).containsExactly("PRODUCTS");
    }

    @Test
    void cartSelectionReportsItsDirectDependencies() {
        ModuleValidationResponse result = dependencyService.validateModules(List.of("CART"));

        assertThat(result.valid()).isFalse();
        assertThat(result.missingDependencies()).containsExactly("PRODUCTS", "ACCOUNTS");
        assertThat(result.resolvedModules()).containsExactly("PRODUCTS", "ACCOUNTS", "CART");
    }

    @Test
    void checkoutResolvesDirectAndIndirectDependenciesInOrder() {
        ModuleValidationResponse result = dependencyService.validateModules(List.of("CHECKOUT"));

        assertThat(result.valid()).isFalse();
        assertThat(result.missingDependencies()).containsExactly("PRODUCTS", "ACCOUNTS", "CART", "ORDERS");
        assertThat(result.resolvedModules()).containsExactly("PRODUCTS", "ACCOUNTS", "CART", "ORDERS", "CHECKOUT");
        assertThat(dependencyService.resolveDependencies(List.of("CHECKOUT")))
                .containsExactly("PRODUCTS", "ACCOUNTS", "CART", "ORDERS", "CHECKOUT");
    }

    @Test
    void selectedDependenciesAreNotReportedAsMissing() {
        ModuleValidationResponse result = dependencyService.validateModules(List.of("PRODUCTS", "CART"));

        assertThat(result.valid()).isFalse();
        assertThat(result.missingDependencies()).containsExactly("ACCOUNTS");
    }

    @Test
    void invalidNamesAreReportedAndRejectedByResolution() {
        ModuleValidationResponse result = dependencyService.validateModules(List.of("UNKNOWN"));

        assertThat(result.valid()).isFalse();
        assertThat(result.invalidModules()).containsExactly("UNKNOWN");
        assertThat(result.message()).contains("Unknown module names");
        assertThatThrownBy(() -> dependencyService.resolveDependencies(List.of("UNKNOWN")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    void duplicateSelectionsAreDeduplicated() {
        assertThat(dependencyService.resolveDependencies(List.of("products", "PRODUCTS", "PRODUCTS")))
                .containsExactly("PRODUCTS");
    }

    @Test
    void circularDependenciesAreReported() {
        StoreModule products = moduleRepository.findByName("PRODUCTS").orElseThrow();
        StoreModule accounts = moduleRepository.findByName("ACCOUNTS").orElseThrow();
        dependencyRepository.save(new ModuleDependency(products, accounts));
        dependencyRepository.save(new ModuleDependency(accounts, products));

        assertThatThrownBy(() -> dependencyService.resolveDependencies(List.of("PRODUCTS")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Circular module dependency detected");
    }

    @Test
    void buildModulesCanBeSavedRetrievedAndCannotBeDuplicated() {
        Build build = buildRepository.save(new Build("Test Store", "CREATED"));
        StoreModule products = moduleRepository.findByName("PRODUCTS").orElseThrow();
        buildModuleRepository.save(new BuildModule(build, products, false));

        assertThat(buildModuleRepository.findModulesByBuildId(build.getId()))
                .extracting(StoreModule::getName)
                .containsExactly("PRODUCTS");
        assertThatThrownBy(() -> {
            buildModuleRepository.saveAndFlush(new BuildModule(build, products, true));
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    private List<String> dependencyNames() {
        return dependencyRepository.findAll().stream()
                .map(dependency -> dependency.getModule().getName() + ">"
                        + dependency.getRequiredModule().getName())
                .toList();
    }
}
