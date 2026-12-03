package com.storeforge.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** "module" requires "requiredModule". */
@Entity
@Table(name = "module_dependencies",
        uniqueConstraints = @UniqueConstraint(columnNames = {"module_id", "required_module_id"}))
public class ModuleDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "module_id")
    private Module module;

    @ManyToOne(optional = false)
    @JoinColumn(name = "required_module_id")
    private Module requiredModule;

    protected ModuleDependency() {
    }

    public ModuleDependency(Module module, Module requiredModule) {
        this.module = module;
        this.requiredModule = requiredModule;
    }

    public Long getId() {
        return id;
    }

    public Module getModule() {
        return module;
    }

    public Module getRequiredModule() {
        return requiredModule;
    }
}
