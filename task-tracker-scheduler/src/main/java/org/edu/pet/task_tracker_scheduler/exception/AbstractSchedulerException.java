package org.edu.pet.task_tracker_scheduler.exception;

import org.edu.pet.task_tracker_scheduler.enums.ReportFailureCode;

public abstract class AbstractSchedulerException extends RuntimeException {

    private final ReportFailureCode errorCode;

    public ReportFailureCode getErrorCode() {
        return errorCode;
    }

    protected AbstractSchedulerException(ReportFailureCode errorCode, String message, Throwable cause) {

        this.errorCode = errorCode;
        super(message, cause);
    }
}