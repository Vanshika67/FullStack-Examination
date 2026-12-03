package com.storeforge.repository;

import com.storeforge.model.StoreModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ModuleRepository extends JpaRepository<StoreModule, Long> {

    Optional<StoreModule> findByName(String name);

    List<StoreModule> findAllByOrderByIdAsc();

    boolean existsByName(String name);
}
