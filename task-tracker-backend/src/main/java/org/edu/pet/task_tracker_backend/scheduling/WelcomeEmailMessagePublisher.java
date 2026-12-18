package org.edu.pet.task_tracker_backend.scheduling;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.edu.pet.task_tracker_backend.dto.EmailMessage;
import org.edu.pet.task_tracker_backend.entity.EmailOutboxEntity;
import org.edu.pet.task_tracker_backend.repository.EmailOutboxRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Limit;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class WelcomeEmailMessagePublisher {

    private static final Duration SEND_TIMEOUT = Duration.ofSeconds(5);
    private static final int LIMIT = 50;

    private final KafkaTemplate<String, EmailMessage> kafkaTemplate;
    private final EmailOutboxRepository emailOutboxRepository;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.kafka.email-sending-topic-name}")
    private String topic;

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay}")
    public void publishPending() {

        List<EmailOutboxEntity> pending = emailOutboxRepository.findPending(Limit.of(LIMIT));

        for (EmailOutboxEntity emailOutboxEntity : pending) {

            try {

                EmailMessage emailMessage = WelcomeEmailMessageFactory.create(emailOutboxEntity.getId(), emailOutboxEntity.getEmail());

                kafkaTemplate.send(topic, emailMessage).get(SEND_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
                transactionTemplate.executeWithoutResult(status -> emailOutboxRepository.markSent(emailOutboxEntity.getId()));
            } catch (Exception e) {

                log.warn("Failed to publish welcome email for user {}: {}", emailOutboxEntity.getUserId(), e.getMessage());
                transactionTemplate.executeWithoutResult(status -> emailOutboxRepository.incrementAttempts(emailOutboxEntity.getId(), Instant.now()));
            }
        }
    }
}