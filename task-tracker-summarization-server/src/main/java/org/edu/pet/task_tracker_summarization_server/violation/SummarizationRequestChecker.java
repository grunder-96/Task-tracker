package org.edu.pet.task_tracker_summarization_server.violation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.edu.pet.task_tracker_summarization_server.dto.SummarizationRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SummarizationRequestChecker {

    private final Validator validator;

    public Optional<String> findViolationMessage(SummarizationRequest request) {

        if (request == null) {
            return Optional.of("Invalid request: must not be null");
        }

        Set<ConstraintViolation<SummarizationRequest>> violations = validator.validate(request);

        if (violations.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(violations.stream()
            .map(cv -> cv.getPropertyPath() + ": " + cv.getMessage())
            .sorted()
            .collect(Collectors.joining("; ", "Invalid request: ", "")));
    }
}