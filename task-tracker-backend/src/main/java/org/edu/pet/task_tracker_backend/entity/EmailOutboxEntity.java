package org.edu.pet.task_tracker_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "email_outbox")
@NoArgsConstructor
@AllArgsConstructor
@DynamicInsert
@Builder
@Getter
@Setter
public class EmailOutboxEntity {

    @Id
    UUID id;

    @Column(nullable = false)
    Long userId;

    @Column(nullable = false)
    String email;

    @Column(nullable = false)
    int attempts;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    EmailOutboxStatus status;

    @Column(nullable = false)
    Instant createdAt;

    Instant lastAttemptAt;
}