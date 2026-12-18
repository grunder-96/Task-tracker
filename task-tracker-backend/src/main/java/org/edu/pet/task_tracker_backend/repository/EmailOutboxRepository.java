package org.edu.pet.task_tracker_backend.repository;

import org.edu.pet.task_tracker_backend.entity.EmailOutboxEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface EmailOutboxRepository extends JpaRepository<EmailOutboxEntity, UUID> {

    @Query("FROM EmailOutboxEntity e WHERE e.status = 'PENDING' ORDER BY e.createdAt DESC")
    List<EmailOutboxEntity> findPending(Limit limit);

    @Modifying
    @Query("UPDATE EmailOutboxEntity e SET e.attempts = e.attempts + 1, e.lastAttemptAt = :now WHERE e.id = :id")
    int incrementAttempts(UUID id, Instant now);

    @Modifying
    @Query("UPDATE EmailOutboxEntity e SET e.status = 'SENT' WHERE e.id = :id")
    int markSent(UUID id);
}