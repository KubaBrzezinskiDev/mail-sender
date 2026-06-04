package com.kubadev.mail_sender.controller;

import com.kubadev.mail_sender.dto.FormSubmitRequest;
import com.kubadev.mail_sender.dto.FormSubmitResponse;
import com.kubadev.mail_sender.service.FormSubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/forms")
@RequiredArgsConstructor
public class FormSubmissionController {

    private final FormSubmissionService formSubmissionService;

    @PostMapping("/submit")
    public ResponseEntity<FormSubmitResponse> submitForm(
            @Valid @RequestBody FormSubmitRequest request,
            @RequestHeader(value = "Origin", required = false) String origin
    ) {
        FormSubmitResponse response = formSubmissionService.submitForm(request, origin);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
