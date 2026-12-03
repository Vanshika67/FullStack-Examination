package com.storeforge.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** One storefront build. */
@Entity
@Table(name = "builds")
public class Build {

    public enum Status { CREATED, GENERATED, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String projectName;

    // Modules selected for this build (join table: build_modules)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "build_modules",
            joinColumns = @JoinColumn(name = "build_id"),
            inverseJoinColumns = @JoinColumn(name = "module_id"))
    private List<Module> modules = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Status status = Status.CREATED;

    private Instant createdAt = Instant.now();

    protected Build() {
        // required by JPA
    }

    public Build(String projectName, List<Module> modules) {
        this.projectName = projectName;
        this.modules = new ArrayList<>(modules);
    }

    public Long getId() {
        return id;
    }

    public String getProjectName() {
        return projectName;
    }

    public List<Module> getModules() {
        return modules;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
