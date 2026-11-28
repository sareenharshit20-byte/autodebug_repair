package com.autodebug.repository;

import com.autodebug.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Section D Part 5: Spring Data JPA Repository for {@link ProjectEntity}.
 */
@Repository
public interface ProjectRepository extends JpaRepository<ProjectEntity, String> {
    Optional<ProjectEntity> findByName(String name);
}

