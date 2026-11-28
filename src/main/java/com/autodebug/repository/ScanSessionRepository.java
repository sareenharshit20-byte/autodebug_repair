package com.autodebug.repository;

import com.autodebug.entity.ScanSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Section D Part 5: Spring Data JPA Repository for {@link ScanSessionEntity}.
 */
@Repository
public interface ScanSessionRepository extends JpaRepository<ScanSessionEntity, String> {

    List<ScanSessionEntity> findByProjectIdOrderByScannedAtDesc(String projectId);

    @Query("SELECT s FROM ScanSessionEntity s ORDER BY s.scannedAt DESC")
    List<ScanSessionEntity> findRecentSessions();
}

