package org.hareshkumar.SpringBlog.services;

import java.util.List;
import java.util.Map;
import org.hareshkumar.SpringBlog.util.email.EmailDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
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
        // Production (Render): Use Brevo HTTPS API (Port 443)
        if (brevoApiKey != null && !brevoApiKey.isBlank()) {
            try {
                Map<String, Object> body = Map.of(
                    "sender", Map.of("name", "Scribbler", "email", senderEmail),
                    "to", List.of(Map.of("email", details.getRecipient())),
                    "subject", details.getSubject(),
                    "textContent", details.getMsgBody()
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

        // Local Dev Fallback: Use Gmail SMTP
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(senderEmail);
            mailMessage.setTo(details.getRecipient());
            mailMessage.setText(details.getMsgBody());
            mailMessage.setSubject(details.getSubject());
            javaMailSender.send(mailMessage);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}