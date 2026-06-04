package com.kubadev.mail_sender.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MailSendResult {

    private boolean success;
    private String recipient;
    private String subject;
    private String errorMessage;
}
