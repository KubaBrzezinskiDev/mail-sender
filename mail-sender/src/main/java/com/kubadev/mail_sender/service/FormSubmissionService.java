package com.kubadev.mail_sender.service;

import com.kubadev.mail_sender.dto.FormSubmitRequest;
import com.kubadev.mail_sender.dto.FormSubmitResponse;
import com.kubadev.mail_sender.dto.MailSendResult;
import com.kubadev.mail_sender.exception.InvalidOriginException;
import com.kubadev.mail_sender.exception.SiteInactiveException;
import com.kubadev.mail_sender.exception.SiteNotFoundException;
import com.kubadev.mail_sender.mail.MailService;
import com.kubadev.mail_sender.model.*;
import com.kubadev.mail_sender.repository.FormSubmissionRepository;
import com.kubadev.mail_sender.repository.MailLogRepository;
import com.kubadev.mail_sender.repository.SiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class FormSubmissionService {

    private final SiteRepository siteRepository;
    private final FormSubmissionRepository formSubmissionRepository;
    private final MailService mailService;
    private final MailLogRepository mailLogRepository;

    public FormSubmitResponse submitForm(FormSubmitRequest request, String origin) {
        Site site = findSiteBySiteId(request.getSiteId());

        validateSiteIsActive(site);
        validateOrigin(site, origin);

        boolean honeypotFilled = isHoneypotFilled(request);

        FormSubmission submission = buildSubmission(request, site, honeypotFilled);

        FormSubmission savedSubmission = formSubmissionRepository.save(submission);

        if (!honeypotFilled) {
            MailSendResult mailSendResult = mailService.sendOwnerNotification(savedSubmission, site);
            saveOwnerNotificationMailLog(savedSubmission, mailSendResult);
        }

        return buildResponse(savedSubmission, honeypotFilled);
    }

    private Site findSiteBySiteId(String siteId) {
        return siteRepository.findBySiteId(siteId)
                .orElseThrow(() -> new SiteNotFoundException("Site not found"));
    }

    private void validateSiteIsActive(Site site) {
        if (!site.isActive()) {
            throw new SiteInactiveException("Site is inactive");
        }
    }

    private boolean isHoneypotFilled(FormSubmitRequest request) {
        return request.getWebsite() != null && !request.getWebsite().isBlank();
    }

    private FormSubmission buildSubmission(
            FormSubmitRequest request,
            Site site,
            boolean honeypotFilled
    ) {
        return FormSubmission.builder()
                .site(site)
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .message(request.getMessage())
                .pageUrl(request.getPageUrl())
                .honeypotFilled(honeypotFilled)
                .status(honeypotFilled ? SubmissionStatusType.SPAM_REJECTED : SubmissionStatusType.RECEIVED)
                .build();
    }

    private void saveOwnerNotificationMailLog(FormSubmission submission, MailSendResult result) {
        MailLog mailLog = MailLog.builder()
                .submission(submission)
                .recipient(result.getRecipient())
                .subject(result.getSubject())
                .type(MailLogType.OWNER_NOTIFICATION)
                .status(result.isSuccess() ? MailLogStatus.SENT : MailLogStatus.FAILED)
                .errorMessage(result.getErrorMessage())
                .sentAt(result.isSuccess() ? LocalDateTime.now() : null)
                .build();

        mailLogRepository.save(mailLog);
    }

    private FormSubmitResponse buildResponse(FormSubmission submission, boolean honeypotFilled) {
        return FormSubmitResponse.builder()
                .success(true)
                .message(honeypotFilled
                        ? "Form submission rejected as spam"
                        : "Form submitted successfully")
                .submissionId(submission.getId())
                .build();
    }

    private void validateOrigin(Site site, String origin) {
        if (origin == null || origin.isBlank()) {
            throw new InvalidOriginException("Missing Origin header");
        }

        if (site.getAllowedOrigins() == null || site.getAllowedOrigins().isBlank()) {
            throw new InvalidOriginException("No allowed origins configured for this site");
        }

        boolean allowed = Arrays.stream(site.getAllowedOrigins().split(","))
                .map(String::trim)
                .anyMatch(allowedOrigin -> allowedOrigin.equalsIgnoreCase(origin));

        if (!allowed) {
            throw new InvalidOriginException("Origin is not allowed for this site");
        }
    }
}
