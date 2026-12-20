package org.edu.pet.task_tracker_backend.repository;

import jakarta.persistence.OptimisticLockException;
import org.edu.pet.task_tracker_backend.config.DatabaseTestConfiguration;
import org.edu.pet.task_tracker_backend.entity.UserEntity;
import org.edu.pet.task_tracker_backend.entity.UserTaskEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.support.TransactionTemplate;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(DatabaseTestConfiguration.class)
public class UserTaskRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserTaskRepository userTaskRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private UserEntity user;

    private UserTaskEntity userTask;

    @BeforeEach
    void setUp() {

        transactionTemplate.setPropagationBehavior(Propagation.REQUIRES_NEW.value());

        transactionTemplate.executeWithoutResult(status -> {
            user = new UserEntity();
            user.setEmail("test@gmail.com");
            user.setPassword("Qwe12345!");
            entityManager.persistAndFlush(user);

        });

        transactionTemplate.executeWithoutResult(status -> {
            userTask = new UserTaskEntity();
            userTask.setTitle("Test task");
            userTask.setDescription("Test task description");
            userTask.setUserId(user.getId());
            entityManager.persistAndFlush(userTask);
        });
    }

    @Test
    void givenTwoCopiesLoaded_whenFirstUpdated_thenSecondUpdatedThrowsOptimisticLock() {
        //given
        UserTaskEntity firstTask = transactionTemplate.execute(status -> userTaskRepository.findByIdAndUserId(userTask.getId(), userTask.getUserId()))
            .orElseThrow();

        UserTaskEntity secondTask = transactionTemplate.execute(status -> userTaskRepository.findByIdAndUserId(userTask.getId(), userTask.getUserId()))
            .orElseThrow();

        //when
        transactionTemplate.executeWithoutResult(status -> {
            firstTask.setTitle("First test task");
            entityManager.merge(firstTask);
        });
        //then
        Assertions.assertThrows(OptimisticLockException.class, () -> {
            transactionTemplate.executeWithoutResult(status -> {
                secondTask.setTitle("Second test task");
                entityManager.merge(secondTask);
            });
        });
    }
}