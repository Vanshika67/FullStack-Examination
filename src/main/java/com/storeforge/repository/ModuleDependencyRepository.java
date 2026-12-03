package com.storeforge.repository;

import com.storeforge.model.ModuleDependency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleDependencyRepository extends JpaRepository<ModuleDependency, Long> {

    List<ModuleDependency> findAllByOrderByIdAsc();

    boolean existsByModule_IdAndRequiredModule_Id(Long moduleId, Long requiredModuleId);
}
