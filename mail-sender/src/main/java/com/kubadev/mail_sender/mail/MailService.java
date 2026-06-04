package com.kubadev.mail_sender.mail;

import com.kubadev.mail_sender.dto.MailSendResult;
import com.kubadev.mail_sender.model.FormSubmission;
import com.kubadev.mail_sender.model.Site;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String defaultFromAddress;

    public MailSendResult sendOwnerNotification(FormSubmission submission, Site site) {
        String subject = "Nowe zgłoszenie formularza kontaktowego - " + site.getName();
        String recipient = site.getOwnerEmail();

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setFrom(defaultFromAddress);
            helper.setTo(recipient);
            helper.setReplyTo(submission.getEmail());
            helper.setSubject(subject);

            helper.setText(buildHtmlContent(submission), true);

            mailSender.send(mimeMessage);

            return MailSendResult.builder()
                    .success(true)
                    .recipient(recipient)
                    .subject(subject)
                    .build();
        } catch (Exception e) {
            log.error("Failed to send owner notification for submission {}", submission.getId(), e);

            return MailSendResult.builder()
                    .success(false)
                    .recipient(recipient)
                    .subject(subject)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    private String buildHtmlContent(FormSubmission submission) {
        String phone = hasText(submission.getPhone()) ? submission.getPhone() : "Nie podano";
        String pageUrl = hasText(submission.getPageUrl()) ? submission.getPageUrl() : "Nie podano";

        String message = escapeHtml(submission.getMessage()).replace("\n", "<br>");
        String name = escapeHtml(submission.getName());
        String email = escapeHtml(submission.getEmail());

        return """
        <html>
        <body style="font-family: Arial, sans-serif; background-color: #f6f6f6; padding: 20px;">
            <table style="max-width: 600px; margin: auto; background: #ffffff; padding: 20px; border-radius: 8px;">

                <tr>
                    <td>
                        <h2 style="margin-bottom: 10px;">Nowe zgłoszenie z formularza</h2>
                        <p>Na stronie internetowej został wysłany nowy formularz kontaktowy.</p>

                        <h3>Dane kontaktowe:</h3>
                        <p><strong>Imię i nazwisko:</strong> %s</p>
                        <p><strong>Email:</strong> %s</p>
                        <p><strong>Telefon:</strong> %s</p>

                        <h3>Wiadomość:</h3>
                        <p>%s</p>

                        <p><strong>Strona:</strong> %s</p>
                    </td>
                </tr>

                <tr>
                    <td style="padding-top: 20px; font-size: 12px; color: #888;">
                        <hr>
                        <p>Wiadomość została wysłana automatycznie przez system formularzy BTF Systems.</p>
                    </td>
                </tr>

            </table>
        </body>
        </html>
    """.formatted(name, email, phone, message, pageUrl);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
