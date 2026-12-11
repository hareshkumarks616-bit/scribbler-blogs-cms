package org.hareshkumar.SpringBlog.services;

import java.util.List;
import java.util.Map;
import jakarta.mail.internet.MimeMessage;
import org.hareshkumar.SpringBlog.util.email.EmailDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EmailService {

    private final JavaMailSender javaMailSender;
    private final RestClient restClient = RestClient.create();

    @Value("${brevo.api.key:}")
    private String brevoApiKey;

    @Value("${spring.mail.username:mailtohareshkumar616@gmail.com}")
    private String senderEmail;

    public EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    public boolean sendSimpleEmail(EmailDetails details) {
        // Production (Render): Use Brevo HTTPS API with HTML content
        if (brevoApiKey != null && !brevoApiKey.isBlank()) {
            try {
                Map<String, Object> body = Map.of(
                    "sender", Map.of("name", "Scribbler", "email", senderEmail),
                    "to", List.of(Map.of("email", details.getRecipient())),
                    "subject", details.getSubject(),
                    "htmlContent", details.getMsgBody()
                );

                restClient.post()
                    .uri("https://api.brevo.com/v3/smtp/email")
                    .header("api-key", brevoApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        // Local Dev Fallback: Use Gmail SMTP with HTML enabled
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
            helper.setFrom(senderEmail);
            helper.setTo(details.getRecipient());
            helper.setSubject(details.getSubject());
            helper.setText(details.getMsgBody(), true);
            javaMailSender.send(mimeMessage);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}