package org.edu.pet.task_tracker_scheduler.dto;

import org.edu.pet.task_tracker_scheduler.enums.ReportFailureCode;

public record SummarizationResponse(boolean success, String report, ReportFailureCode errorCode) {

}