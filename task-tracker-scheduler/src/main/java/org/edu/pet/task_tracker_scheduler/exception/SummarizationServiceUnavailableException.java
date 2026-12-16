package org.edu.pet.task_tracker_scheduler.exception;

import org.edu.pet.task_tracker_scheduler.enums.ReportFailureCode;

public class SummarizationServiceUnavailableException extends AbstractSchedulerException  {

    public SummarizationServiceUnavailableException(String message, Throwable cause) {
        super(ReportFailureCode.SUMMARIZATION_TIMEOUT, message, cause);
    }
}