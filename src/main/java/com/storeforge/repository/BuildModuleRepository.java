package com.storeforge.repository;

import com.storeforge.model.BuildModule;
import com.storeforge.model.StoreModule;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BuildModuleRepository extends JpaRepository<BuildModule, Long> {

    @EntityGraph(attributePaths = "module")
    List<BuildModule> findAllByBuild_IdOrderByIdAsc(Long buildId);

    @Query("select buildModule.module from BuildModule buildModule "
            + "where buildModule.build.id = :buildId order by buildModule.id")
    List<StoreModule> findModulesByBuildId(@Param("buildId") Long buildId);
}
