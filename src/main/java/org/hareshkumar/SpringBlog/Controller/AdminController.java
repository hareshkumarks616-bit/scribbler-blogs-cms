package org.hareshkumar.SpringBlog.Controller;

import java.util.List; // ✅ Added List import

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.services.AccountService; // ✅ Added AccountService import
import lombok.RequiredArgsConstructor; // ✅ Added Lombok import

@Controller
@RequiredArgsConstructor // ✅ Tells Spring to automatically inject the final fields
public class AdminController {

    private final AccountService accountService; // ✅ Declared the service so it can be used

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String getAdminDashboard(Model model) {
        
        // Fetch all registered users from the database
        List<Account> accounts = accountService.findAll(); 
        
        // Pass the users to the Thymeleaf template
        model.addAttribute("accounts", accounts);
        
        return "admin_views/admin";
    }

    @GetMapping("/admin/edit-profile/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String editUserProfileByAdmin(@PathVariable Long id, Model model) {
        // Find the user by ID
        Account account = accountService.findById(id).orElse(null);
        
        if (account != null) {
            model.addAttribute("account", account);
            return "account_views/profile"; // Reuses your existing profile page!
        }
        return "redirect:/admin";
    }
}