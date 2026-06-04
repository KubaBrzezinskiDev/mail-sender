package com.kubadev.mail_sender.repository;

import com.kubadev.mail_sender.model.FormSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface FormSubmissionRepository extends JpaRepository<FormSubmission,Long> {
    long deleteByCreatedAtBefore(LocalDateTime cutoffDate);
}
