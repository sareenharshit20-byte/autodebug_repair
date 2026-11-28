package com.autodebug.repository;

import com.autodebug.entity.RepairRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Section D Part 5: Spring Data JPA Repository for {@link RepairRecordEntity}.
 */
@Repository
public interface RepairRecordRepository extends JpaRepository<RepairRecordEntity, String> {
    List<RepairRecordEntity> findBySessionId(String sessionId);
}

