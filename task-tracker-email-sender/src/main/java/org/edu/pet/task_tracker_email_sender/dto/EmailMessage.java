package org.edu.pet.task_tracker_email_sender.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record EmailMessage(

        UUID messageId,

        @NotBlank
        @Email
        String to,

        @NotBlank
        @Pattern(regexp = "^[^\\r\\n]*$")
        String subject,

        @NotBlank
        String body) {

}