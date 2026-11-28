package com.autodebug.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Section D Part 5: Hibernate/JPA Entity representing a scanned project.
 */
@Entity
@Table(name = "projects")
public class ProjectEntity {

    @Id
    @Column(name = "id", length = 64, nullable = false)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "root_path", length = 1024, nullable = false)
    private String rootPath;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ScanSessionEntity> scanSessions = new ArrayList<>();

    public ProjectEntity() {}

    public ProjectEntity(String id, String name, String rootPath, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.rootPath = rootPath;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRootPath() { return rootPath; }
    public void setRootPath(String rootPath) { this.rootPath = rootPath; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<ScanSessionEntity> getScanSessions() { return scanSessions; }
    public void setScanSessions(List<ScanSessionEntity> scanSessions) { this.scanSessions = scanSessions; }
}

