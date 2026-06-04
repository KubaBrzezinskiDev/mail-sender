package com.kubadev.mail_sender.repository;

import com.kubadev.mail_sender.model.MailLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MailLogRepository extends JpaRepository<MailLog, Long> {
}
