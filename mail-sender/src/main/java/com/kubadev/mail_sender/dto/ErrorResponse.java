package com.kubadev.mail_sender.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    private boolean success;
    private String message;
    private Long submissionId;
    private Map<String, String> errors;
}
