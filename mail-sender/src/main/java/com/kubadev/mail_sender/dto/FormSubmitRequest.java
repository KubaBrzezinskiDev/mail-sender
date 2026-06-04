package com.kubadev.mail_sender.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormSubmitRequest {

    @NotBlank(message = "siteId is required")
    @Size(max = 100, message = "siteId must not exceed 100 characters")
    private String siteId;

    @NotBlank(message = "name is required")
    @Size(max = 255, message = "name must not exceed 255 characters")
    private String name;

    @NotBlank(message = "email is required")
    @Email(message = "email must be valid")
    @Size(max = 255, message = "email must not exceed 255 characters")
    private String email;

    @Size(max = 50, message = "phone must not exceed 50 characters")
    private String phone;

    @NotBlank(message = "message is required")
    @Size(max = 5000, message = "message must not exceed 5000 characters")
    private String message;

    @Size(max = 500, message = "pageUrl must not exceed 500 characters")
    private String pageUrl;

    @Size(max = 255, message = "website must not exceed 255 characters")
    private String website; //honeypot
}
