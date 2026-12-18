package org.edu.pet.task_tracker_backend.listener;

import lombok.RequiredArgsConstructor;
import org.edu.pet.task_tracker_backend.entity.EmailOutboxEntity;
import org.edu.pet.task_tracker_backend.event.UserRegisteredEvent;
import org.edu.pet.task_tracker_backend.repository.EmailOutboxRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class UserRegisteredOutboxListener {

    private final EmailOutboxRepository emailOutboxRepository;

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void onUserRegistered(UserRegisteredEvent event) {

        EmailOutboxEntity outbox = EmailOutboxEntity.builder()
                .id(MessageIds.buildWelcomeMessageId(event.userId()))
                .userId(event.userId())
                .email(event.email())
                .build();

        emailOutboxRepository.save(outbox);
    }
}