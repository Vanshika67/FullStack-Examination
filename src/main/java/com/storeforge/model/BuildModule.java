package com.storeforge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "build_modules", uniqueConstraints = {
        @UniqueConstraint(name = "uk_build_module_pair", columnNames = {"build_id", "module_id"})
})
public class BuildModule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_build_module_build"))
    private Build build;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "module_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_build_module_module"))
    private StoreModule module;

    @Column(nullable = false)
    private boolean automaticallyAdded;

    protected BuildModule() {
    }

    public BuildModule(Build build, StoreModule module, boolean automaticallyAdded) {
        this.build = build;
        this.module = module;
        this.automaticallyAdded = automaticallyAdded;
    }

    public Long getId() {
        return id;
    }

    public Build getBuild() {
        return build;
    }

    public StoreModule getModule() {
        return module;
    }

    public boolean isAutomaticallyAdded() {
        return automaticallyAdded;
    }
}
