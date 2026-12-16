package org.edu.pet.task_tracker_summarization_server.listener;

import lombok.RequiredArgsConstructor;
import org.edu.pet.task_tracker_summarization_server.dto.SummarizationRequest;
import org.edu.pet.task_tracker_summarization_server.dto.SummarizationResponse;
import org.edu.pet.task_tracker_summarization_server.enums.SummarizationErrorCode;
import org.edu.pet.task_tracker_summarization_server.service.SummarizationService;
import org.edu.pet.task_tracker_summarization_server.summarization.SummarizationInputData;
import org.edu.pet.task_tracker_summarization_server.summarization.SummarizationInputPreparer;
import org.edu.pet.task_tracker_summarization_server.violation.SummarizationRequestChecker;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SummarizationListener {

    private final SummarizationRequestChecker requestChecker;
    private final SummarizationService summarizationService;
    private final SummarizationInputPreparer summarizationInputPreparer;

    @KafkaListener(topics = "${app.kafka.summarization.requests-topic-name}", errorHandler = "kafkaListenerErrorHandlerImpl")
    @SendTo
    public SummarizationResponse listen(SummarizationRequest request) {

        return requestChecker.findViolationMessage(request)
            .map(violation -> SummarizationResponse.failed(SummarizationErrorCode.INVALID_REQUEST))
            .orElseGet(() -> {

                SummarizationInputData summarizationInputData = summarizationInputPreparer.prepare(request.tasks());
                return summarizationService.getResponse(request.requestId(), summarizationInputData);
            });
    }
}