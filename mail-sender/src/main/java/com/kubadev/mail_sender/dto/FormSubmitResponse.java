package com.kubadev.mail_sender.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormSubmitResponse {

    private boolean success;
    private String message;
    private Long submissionId;
}