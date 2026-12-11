package org.hareshkumar.SpringBlog.Controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest; // Ensure this is imported at the top

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.repositories.AccountRepository;
import org.hareshkumar.SpringBlog.services.AccountService;
import org.hareshkumar.SpringBlog.services.EmailService;
import org.hareshkumar.SpringBlog.services.StorageService;
import org.hareshkumar.SpringBlog.util.email.EmailDetails;
import jakarta.validation.Valid;

@Controller
public class AccountController {

    private final AccountService accountService;

    private final EmailService emailService;

    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    private final org.hareshkumar.SpringBlog.repositories.AccountRepository accountRepository;

    @Value("${app.photo.default}")
    private String defaultPhoto;

    @Value("${site.domain}")
    private String site_domain;

    @Value("${password.token.reset.timeout.minutes}")
    private int password_token_timeout;

    private final Optional<StorageService> storageService;


    AccountController(AccountService accountService, EmailService emailService, PasswordEncoder passwordEncoder,
            AccountRepository accountRepository, Optional<StorageService> storageService) {
        this.accountService = accountService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
        this.storageService = storageService;

    }

    @GetMapping("/register")
    public String register(Model model) {
        Account account = new Account();
        model.addAttribute("account", account);
        return "account_views/register";
    }

    @PostMapping("/register")
    public String register_user(@Valid @ModelAttribute Account account, BindingResult result) {
        if (result.hasErrors()) {
            return "account_views/register";
        }
        accountService.save(account);
        return "redirect:/";
    }

    @GetMapping("/login")
    public String login(Model model) {
        return "account_views/login";
    }

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public String profile(Model model, Principal principal) {
        String authUser = "email";
        if (principal != null) {
            authUser = principal.getName();
        }

        Optional<Account> optionalAccount = accountService.findOneByEmail(authUser);
        if (optionalAccount.isPresent()) {
            Account account = optionalAccount.get();
            model.addAttribute("account", account);

            // ✅ FIXED: Provide a default photo if the user hasn't uploaded one yet
            String photoUrl = account.getPhoto() != null ? account.getPhoto() : "/images/person.png";
            model.addAttribute("photo", photoUrl);

            return "account_views/profile";
        } else {
            return "redirect:/?error";
        }
    }

    @PostMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public String post_profile(@Valid @ModelAttribute Account account, BindingResult bindingResult,
            Principal principal, HttpServletRequest request, RedirectAttributes attributes) {

        Optional<Account> loggedInOpt = accountService.findOneByEmail(principal.getName());
        if (loggedInOpt.isEmpty()) {
            return "redirect:/?error";
        }

        Account loggedIn = loggedInOpt.get();
        boolean isAdmin = request.isUserInRole("ROLE_ADMIN");

        // Admin can edit any profile from /admin; standard users can only edit themselves
        Account targetAccount = (isAdmin && account.getId() != null)
                ? accountRepository.findById(account.getId()).orElse(loggedIn)
                : loggedIn;

        // Allow blank password ("leave blank to keep current") without failing @NotEmpty
        boolean passwordBlank = (account.getPassword() == null || account.getPassword().isBlank());
        boolean hasRealErrors = bindingResult.getFieldErrors().stream()
                .anyMatch(err -> !(passwordBlank && "password".equals(err.getField())));

        if (hasRealErrors) {
            // Preserve the existing avatar URL if validation fails on another field
            account.setPhoto(targetAccount.getPhoto());
            return "account_views/profile";
        }

        boolean emailChanged = !targetAccount.getEmail().equalsIgnoreCase(account.getEmail());

        targetAccount.setFirstname(account.getFirstname());
        targetAccount.setLastname(account.getLastname());
        targetAccount.setEmail(account.getEmail());
        targetAccount.setAge(account.getAge());
        targetAccount.setDate_of_birth(account.getDate_of_birth());
        targetAccount.setGender(account.getGender());

        if (!passwordBlank) {
            targetAccount.setPassword(passwordEncoder.encode(account.getPassword()));
        }

        // Save via accountRepository (NOT accountService.save) to avoid double-encoding
        // the password or overwriting ROLE_ADMIN with ROLE_USER
        accountRepository.save(targetAccount);

        boolean editingSelf = targetAccount.getId().equals(loggedIn.getId());
        if (editingSelf && (!passwordBlank || emailChanged)) {
            SecurityContextHolder.clearContext();
            attributes.addFlashAttribute("message", "Credentials updated! Please log in again.");
            return "redirect:/login";
        }

        attributes.addFlashAttribute("message", "Profile updated successfully!");
        return editingSelf ? "redirect:/profile" : "redirect:/admin/edit-profile/" + targetAccount.getId();
    }

    // ... inside your controller class ...

    @PostMapping("/update_photo")
    @PreAuthorize("isAuthenticated()")
    public String updatePhoto(
            @RequestParam("file") MultipartFile file,
            Principal principal,
            RedirectAttributes attributes,
            HttpServletRequest request) {

        String referer = request.getHeader("Referer");
        String redirectUrl = (referer != null && !referer.isBlank()) ? "redirect:" + referer : "redirect:/profile";

        if (file.isEmpty()) {
            attributes.addFlashAttribute("error", "Please select a file to upload.");
            return redirectUrl;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            attributes.addFlashAttribute("error", "Only image files (PNG, JPEG, WEBP) are allowed.");
            return redirectUrl;
        }

        try {
            Account account = accountService.findOneByEmail(principal.getName()).orElse(null);

            if (account != null) {
                String photoUrl;

                if (storageService.isPresent()) {
                    // Production: Upload to Supabase S3 storage
                    photoUrl = storageService.get().uploadAvatar(file, account.getId());
                } else {
                    // Development: Store locally
                    String uploadDirectory = "src/main/resources/static/images/profiles/";
                    Files.createDirectories(Paths.get(uploadDirectory));

                    String cleanName = Paths.get(file.getOriginalFilename()).getFileName().toString();
                    String fileName = account.getId() + "_" + cleanName;
                    Path path = Paths.get(uploadDirectory, fileName);

                    Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
                    photoUrl = fileName;
                }

                account.setPhoto(photoUrl);
                accountRepository.save(account);

                attributes.addFlashAttribute("message", "Profile photo updated successfully!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            attributes.addFlashAttribute("error", "Failed to upload photo.");
        }

        return redirectUrl;
    }


    @GetMapping("/test")
    public String test(Model model) {
        return "account_views/test";
    }

    @GetMapping("/forgot-password")
    public String forgot_password(Model model) {
        return "account_views/forgot_password";
    }

    @PostMapping("/reset-password")
    public String reset_password(@RequestParam("email") String _email, RedirectAttributes attributes, Model model) {
        Optional<Account> optional_account = accountService.findOneByEmail(_email);
        if (optional_account.isPresent()) {
            Account account = accountService.findById(optional_account.get().getId()).get();
            String reset_token = UUID.randomUUID().toString();
            account.setPasswordResetToken(reset_token);
            account.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(password_token_timeout));
            accountService.save(account);
            String reset_message = "Your Password Reset link: "
                    + site_domain + "change-password?token=" + reset_token;
            EmailDetails emailDetails = new EmailDetails(
                    account.getEmail(),
                    reset_message,
                    "Reg: Reset password HareshEasy Demo");
            if (emailService.sendSimpleEmail(emailDetails) == false) {
                attributes.addFlashAttribute("error", "Error while sending email, contact Admin");
                return "redirect:/forgot-password";
            }
            attributes.addFlashAttribute("message", "Password reset email sent");
            return "redirect:/login";
        } else {
            attributes.addFlashAttribute("error", "No user found with the email supplies");
            return "redirect:/forgot-password";

        }
    }

    @GetMapping("/change-password")
    public String change_password(Model model, @RequestParam("token") String token, RedirectAttributes attributes) {
        Optional<Account> optional_account = accountService.findByToken(token);
        if (optional_account.isPresent()) {
            Account account = accountService.findById(optional_account.get().getId()).get();
            LocalDateTime now = LocalDateTime.now();
            if (now.isAfter(optional_account.get().getPasswordResetTokenExpiry())) {
                attributes.addFlashAttribute("error", "Token Expired");
                return "redirect:/forgot-password";
            }
            model.addAttribute("account", account);
            return "account_views/change_password";
        }

        attributes.addFlashAttribute("error", "Invalid token");
        return "redirect:/forgot-password";
    }

    @PostMapping("/change-password")
    public String post_change_password(@ModelAttribute Account account, RedirectAttributes attributes) {

        // 1. Fetch the existing account from the database using the hidden ID we passed
        Account existingAccount = accountRepository.findById(account.getId()).orElse(null);

        if (existingAccount != null) {
            // 2. THIS IS THE MAGIC LINE: Encode the new password
            existingAccount.setPassword(passwordEncoder.encode(account.getPassword()));

            // 3. Clear out the reset token so the link can't be used again!
            existingAccount.setPasswordResetToken(null);
            existingAccount.setPasswordResetTokenExpiry(null);

            // 4. Save the updated account
            accountRepository.save(existingAccount);

            attributes.addFlashAttribute("message", "Password successfully updated! Please log in.");
        }

        return "redirect:/login";
    }

}