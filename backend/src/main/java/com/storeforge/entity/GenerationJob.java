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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/** One attempt to generate the ZIP of a build. */
@Entity
@Table(name = "generation_jobs")
public class GenerationJob {

    public enum Status { RUNNING, COMPLETED, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_id")
    private Build build;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.RUNNING;

    @Column(nullable = false)
    private Instant startedAt = Instant.now();

    private Instant completedAt; // empty while running

    protected GenerationJob() {
    }

    public GenerationJob(Build build) {
        this.build = build;
    }

    /** Ends the job with COMPLETED or FAILED. */
    public void finish(Status result) {
        this.status = result;
        this.completedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Build getBuild() {
        return build;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
