package com.kubadev.mail_sender.schedule;


import com.kubadev.mail_sender.repository.FormSubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubmissionCleanupScheduler {

    private final FormSubmissionRepository formSubmissionRepository;

    @Transactional
    @Scheduled(cron = "0 0 3 * * *")
    public void deleteOldSubmissions() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusMonths(3);
        long deletedCount = formSubmissionRepository.deleteByCreatedAtBefore(cutoffDate);

        log.info("Deleted {} form submissions older than {}", deletedCount, cutoffDate);
    }
}
