package org.hareshkumar.SpringBlog.Controller; // Assuming this is your controllers package

import java.util.Optional;
import java.util.UUID;
import java.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.repositories.AccountRepository;
import org.hareshkumar.SpringBlog.services.EmailService;
import org.hareshkumar.SpringBlog.util.email.EmailDetails;

@Controller
public class PasswordResetController {

    private final EmailService emailService;

    private final AccountRepository accountRepository;

    PasswordResetController(EmailService emailService, AccountRepository accountRepository) {
        this.emailService = emailService;
        this.accountRepository = accountRepository;
    }

    @PostMapping("/reset_password")
    public String processResetPassword(@RequestParam("email") String email, RedirectAttributes attributes) {
        
        // 1. Find the user by email
        Optional<Account> optionalAccount = accountRepository.findByEmail(email);
        if (!optionalAccount.isPresent()) {
            attributes.addFlashAttribute("error", "We could not find an account with that email.");
            return "redirect:/forgot-password";
        }

        Account account = optionalAccount.get();

        // 2. Generate and SAVE the token to the database
        String resetToken = UUID.randomUUID().toString();
        account.setPasswordResetToken(resetToken);
        account.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        accountRepository.save(account);

        // 3. Construct and send the email
        EmailDetails resetEmail = new EmailDetails();
        resetEmail.setRecipient(email);
        resetEmail.setSubject("ScribblerBlogs Password Reset");
        resetEmail.setMsgBody("Hello,\n\nYou have requested to reset your password. " +
                              "Please click the link below to change it:\n\n" +
                              "http://localhost:8080/change-password?token=" + resetToken);

        boolean isSent = emailService.sendSimpleEmail(resetEmail);
        
        if (isSent) {
            attributes.addFlashAttribute("message", "A password reset link has been sent to your email.");
        } else {
            attributes.addFlashAttribute("error", "Error sending email. Please try again.");
            return "redirect:/forgot-password";
        }

        return "redirect:/login"; 
    }
}