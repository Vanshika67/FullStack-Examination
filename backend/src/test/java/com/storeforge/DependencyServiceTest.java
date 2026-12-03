package com.storeforge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.storeforge.config.DataInitializer;
import com.storeforge.dto.ValidationResult;
import com.storeforge.repository.ModuleDependencyRepository;
import com.storeforge.repository.ModuleRepository;
import com.storeforge.service.DependencyService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:dependency-test")
class DependencyServiceTest {

    @Autowired
    private DependencyService service;
    @Autowired
    private DataInitializer initializer;
    @Autowired
    private ModuleRepository modules;
    @Autowired
    private ModuleDependencyRepository dependencies;

    @Test
    void acceptsCompleteSelection() {
        ValidationResult result = service.validate(List.of("PRODUCTS", "ACCOUNTS", "CART"));
        assertTrue(result.valid());
        assertTrue(result.missingDependencies().isEmpty());
        assertEquals("All module dependencies are satisfied", result.message());
    }

    @Test
    void findsIndirectDependencies() {
        ValidationResult result = service.validate(List.of("CHECKOUT"));
        assertFalse(result.valid());
        assertEquals(List.of("CART", "ACCOUNTS", "ORDERS", "PRODUCTS"), result.missingDependencies());
    }

    @Test
    void resolvesAutomatically() {
        assertEquals(List.of("CHECKOUT", "CART", "ACCOUNTS", "ORDERS", "PRODUCTS"),
                service.resolve(List.of("checkout")));
    }

    @Test
    void rejectsInvalidAndEmptyInput() {
        assertEquals("Invalid module: WRONG", service.validate(List.of("wrong")).message());
        assertEquals("Select at least one module", service.validate(List.of()).message());
        assertThrows(IllegalArgumentException.class, () -> service.resolve(List.of("WRONG")));
    }

    @Test
    void runningInitializerAgainAddsNoDuplicates() {
        initializer.run(null);
        assertEquals(6, modules.count());
        assertEquals(10, dependencies.count());
    }
}
