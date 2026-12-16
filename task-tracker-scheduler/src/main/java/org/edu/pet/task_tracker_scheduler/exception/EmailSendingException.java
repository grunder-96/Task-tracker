package org.edu.pet.task_tracker_scheduler.exception;

import org.edu.pet.task_tracker_scheduler.enums.ReportFailureCode;

public class EmailSendingException extends AbstractSchedulerException {

    public EmailSendingException(String message, Throwable cause) {
        super(ReportFailureCode.EMAIL_SENDING_FAILED, message, cause);
    }
}