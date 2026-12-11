package org.hareshkumar.SpringBlog.Controller;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.repositories.AccountRepository;
import org.hareshkumar.SpringBlog.services.EmailService;
import org.hareshkumar.SpringBlog.util.email.EmailDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.HtmlUtils;

@Controller
public class PasswordResetController {

    private final EmailService emailService;
    private final AccountRepository accountRepository;

    @Value("${site.domain}")
    private String siteDomain;

    PasswordResetController(EmailService emailService, AccountRepository accountRepository) {
        this.emailService = emailService;
        this.accountRepository = accountRepository;
    }

    @PostMapping("/reset_password")
    public String processResetPassword(@RequestParam("email") String email, RedirectAttributes attributes) {

        // 1. Find the user by email
        Optional<Account> optionalAccount = accountRepository.findByEmail(email);
        if (optionalAccount.isEmpty()) {
            attributes.addFlashAttribute("error", "We could not find an account with that email.");
            return "redirect:/forgot-password";
        }

        Account account = optionalAccount.get();

        // 2. Generate and SAVE the token to the database
        String resetToken = UUID.randomUUID().toString();
        account.setPasswordResetToken(resetToken);
        account.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        accountRepository.save(account);

        // 3. Build reset URL safely (handles whether SITE_DOMAIN ends with '/' or not)
        String baseUrl = siteDomain.endsWith("/") ? siteDomain : siteDomain + "/";
        String resetLink = baseUrl + "change-password?token=" + resetToken;

        // 4. Build styled HTML email and send
        String greetingName = (account.getFirstname() != null && !account.getFirstname().isBlank())
                ? HtmlUtils.htmlEscape(account.getFirstname().trim())
                : "there";

        EmailDetails resetEmail = new EmailDetails();
        resetEmail.setRecipient(email);
        resetEmail.setSubject("Reset Your Scribbler Password");
        resetEmail.setMsgBody(buildResetEmailHtml(greetingName, resetLink));

        boolean isSent = emailService.sendSimpleEmail(resetEmail);

        if (isSent) {
            attributes.addFlashAttribute(
                "message",
                "A password reset link has been sent to your email. Please check your spam folder in case it is there."
            );
        } else {
            attributes.addFlashAttribute("error", "Error sending email. Please try again.");
            return "redirect:/forgot-password";
        }

        return "redirect:/login";
    }

    private String buildResetEmailHtml(String firstName, String resetLink) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Password Reset</title>
                </head>
                <body style="margin:0; padding:0; background-color:#f4f5f7; font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;">
                    <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background-color:#f4f5f7; padding:32px 16px;">
                        <tr>
                            <td align="center">
                                <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="max-width:520px; background-color:#ffffff; border-radius:12px; overflow:hidden; border:1px solid #e5e7eb;">
                                    <!-- Header -->
                                    <tr>
                                        <td style="background-color:#6c63c4; padding:24px 32px; text-align:center;">
                                            <h1 style="margin:0; color:#ffffff; font-size:22px; font-weight:700; letter-spacing:0.3px;">
                                                Scribbler
                                            </h1>
                                            <p style="margin:6px 0 0; color:#e6e4fa; font-size:13px;">
                                                Account Security &amp; Password Recovery
                                            </p>
                                        </td>
                                    </tr>

                                    <!-- Body -->
                                    <tr>
                                        <td style="padding:32px; color:#1f2937; font-size:15px; line-height:1.6;">
                                            <p style="margin:0 0 16px;">Hi <strong>{{FIRST_NAME}}</strong>,</p>
                                            <p style="margin:0 0 24px; color:#4b5563;">
                                                We received a request to reset the password for your Scribbler account. Click the button below to set a new password:
                                            </p>

                                            <!-- Primary CTA Button -->
                                            <table role="presentation" width="100%" cellspacing="0" cellpadding="0">
                                                <tr>
                                                    <td align="center" style="padding:4px 0 24px;">
                                                        <a href="{{RESET_LINK}}"
                                                           style="display:inline-block; background-color:#2c313a; color:#ffffff; text-decoration:none; font-weight:600; font-size:15px; padding:13px 28px; border-radius:8px;">
                                                            Reset Password
                                                        </a>
                                                    </td>
                                                </tr>
                                            </table>

                                            <p style="margin:0 0 12px; font-size:13px; color:#6b7280; text-align:center;">
                                                If the button doesn&rsquo;t work, <a href="{{RESET_LINK}}" style="color:#6c63c4; font-weight:600; text-decoration:underline;">click the link</a> to continue.
                                            </p>

                                            <hr style="border:none; border-top:1px solid #e5e7eb; margin:24px 0;">

                                            <p style="margin:0; font-size:13px; color:#6b7280;">
                                                This link will expire in <strong>30 minutes</strong>. If you did not request a password reset, you can safely ignore this email—your password will remain unchanged.
                                            </p>
                                        </td>
                                    </tr>

                                    <!-- Footer -->
                                    <tr>
                                        <td style="background-color:#f9fafb; padding:16px 32px; text-align:center; border-top:1px solid #e5e7eb;">
                                            <p style="margin:0; font-size:12px; color:#9ca3af;">
                                                Scribbler CMS &bull; Automated Security Notification
                                            </p>
                                        </td>
                                    </tr>
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """
                .replace("{{FIRST_NAME}}", firstName)
                .replace("{{RESET_LINK}}", resetLink);
    }
}