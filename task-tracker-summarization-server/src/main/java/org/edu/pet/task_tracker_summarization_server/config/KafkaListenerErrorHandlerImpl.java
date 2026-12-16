package org.edu.pet.task_tracker_summarization_server.config;

import lombok.extern.slf4j.Slf4j;
import org.edu.pet.task_tracker_summarization_server.dto.SummarizationRequest;
import org.edu.pet.task_tracker_summarization_server.dto.SummarizationResponse;
import org.edu.pet.task_tracker_summarization_server.enums.SummarizationErrorCode;
import org.edu.pet.task_tracker_summarization_server.exception.AbstractLlmException;
import org.edu.pet.task_tracker_summarization_server.exception.LlmAuthException;
import org.edu.pet.task_tracker_summarization_server.exception.ReportStorageException;
import org.springframework.kafka.listener.KafkaListenerErrorHandler;
import org.springframework.kafka.listener.ListenerExecutionFailedException;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

@Component
@Slf4j
public class KafkaListenerErrorHandlerImpl implements KafkaListenerErrorHandler {

    @Override
    public Object handleError(Message<?> message, ListenerExecutionFailedException exception) {

        String requestId = extractRequestId(message);
        Throwable cause = exception.getCause();

        SummarizationErrorCode errorCode = switch (cause) {
            case LlmAuthException e -> {

                log.error("LLM authentication failed for request {}: {}", requestId, e.getMessage());
                yield SummarizationErrorCode.LLM_AUTH_FAILED;
            }
            case AbstractLlmException e -> {

                log.warn("Llm error(status: {}) for request {}: {}", e.getStatusCode(), requestId, e.getMessage());
                yield e.getStatusCode() >= 500 ? SummarizationErrorCode.LLM_SERVER_ERROR : SummarizationErrorCode.LLM_CLIENT_ERROR;
            }
            case ResourceAccessException e -> {

                log.warn("LLM is unreachable for request {}: {}", requestId, e.getMessage());
                yield SummarizationErrorCode.LLM_UNAVAILABLE;
            }
            case ReportStorageException e -> {

                log.warn("Report storage failure for request {}: {}", requestId, e.getMessage());
                yield SummarizationErrorCode.REPORT_STORAGE_UNAVAILABLE;
            }
            case null, default -> {

                log.error("Unexpected error while building report for request {}", requestId, exception);
                yield SummarizationErrorCode.UNEXPECTED;
            }
        };

        return SummarizationResponse.failed(errorCode);
    }

    private String extractRequestId(Message<?> message) {

        if (message.getPayload() instanceof SummarizationRequest request) {
            return String.valueOf(request.requestId());
        }

        return "unknown";
    }
}