package com.storeforge.repository;

import com.storeforge.entity.Module;
import com.storeforge.entity.ModuleDependency;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleDependencyRepository extends JpaRepository<ModuleDependency, Long> {

    List<ModuleDependency> findAllByOrderByIdAsc();

    boolean existsByModuleAndRequiredModule(Module module, Module requiredModule);
}
