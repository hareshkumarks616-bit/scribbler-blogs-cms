package org.hareshkumar.SpringBlog.Controller;

import java.security.Principal;
import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.models.Post;
import org.hareshkumar.SpringBlog.services.AccountService;
import org.hareshkumar.SpringBlog.services.PostService;

@Controller
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    private final AccountService accountService;

 
    @GetMapping("/post/{id}")
    public String getPost(@PathVariable Long id, Model model, Principal principal) {

        Optional<Post> optionalPost = postService.getById(id);

        if (optionalPost.isPresent()) {

            Post post = optionalPost.get();
            model.addAttribute("post", post);

            String authUser = null;

            if (principal != null) {
                authUser = principal.getName();
            }

            if (authUser != null && post.getAccount() != null && authUser.equals(post.getAccount().getEmail())) {
                model.addAttribute("isOwner", true);
            } else {
                model.addAttribute("isOwner", false);
            }

            return "post_views/post";
        }

        return "404";
    }

    @GetMapping("/add_post")
    @PreAuthorize("isAuthenticated()")
    public String addPost(Model model, Principal principal) {

        String authUser = null;

        if (principal != null) {
            authUser = principal.getName();
        }

        Optional<Account> optionalAccount = accountService.findOneByEmail(authUser);

        if (optionalAccount.isPresent()) {
            Post post = new Post();
            post.setAccount(optionalAccount.get());
            model.addAttribute("post", post);
            return "post_views/add_post";
        }

        return "redirect:/";
    }

    @PostMapping("/post/add")
    @PreAuthorize("isAuthenticated()")
    public String savePost(@Valid @ModelAttribute Post post, BindingResult bindingResult, Principal principal) {

        if (bindingResult.hasErrors()) {
            return "post_views/add_post";
        }
        if (principal == null) {
            return "redirect:/login";
        }

        String email = principal.getName();
        Optional<Account> optionalAccount = accountService.findOneByEmail(email);

        if (optionalAccount.isPresent()) {
            // post.setBody(post.getBody().replace("\n", "<br/>"));
            post.setAccount(optionalAccount.get());
            postService.save(post);
            return "redirect:/post/" + post.getId();
        }

        return "redirect:/?error";
    }

    // ✅ GET edit page (unchanged)
    @GetMapping("/edit_post/{id}/edit")
    @PreAuthorize("isAuthenticated()")
    public String getPostForEdit(@PathVariable Long id, Model model, Principal principal, HttpServletRequest request) {

        Optional<Post> optionalPost = postService.getById(id);

        if (optionalPost.isPresent()) {

            Post post = optionalPost.get();

            if (!post.getAccount().getEmail().equals(principal.getName())
                    && !request.isUserInRole("ROLE_ADMIN")) {
                return "redirect:/?error=not_allowed";
            }

            model.addAttribute("post", post);
            return "post_views/post_edit";
        }

        return "404";
    }

    // ✅ ✅ NEW: POST mapping for update (FIXED)
    @PostMapping("/edit_post/{id}/edit")
    @PreAuthorize("isAuthenticated()")
    public String updatePost(@PathVariable Long id,
            @Valid @ModelAttribute Post updatedPost,
            BindingResult bindingResult,
            Principal principal,
            HttpServletRequest request) {

        // Fixed: Returns to the edit page on failure, not the add page
        if (bindingResult.hasErrors()) {
            return "post_views/post_edit";
        }

        Optional<Post> optionalPost = postService.getById(id);

        if (optionalPost.isPresent()) {

            Post existingPost = optionalPost.get();

            // Check Ownership or Admin role
            if (!existingPost.getAccount().getEmail().equals(principal.getName())
                    && !request.isUserInRole("ROLE_ADMIN")) {
                return "redirect:/?error=not_allowed";
            }

            // ✅ update only fields
            existingPost.setTitle(updatedPost.getTitle());
            existingPost.setBody(updatedPost.getBody());

            postService.save(existingPost);

            return "redirect:/post/" + id;
        }

        return "404";
    }

    @PostMapping("/edit_post/{id}/delete")
    @PreAuthorize("isAuthenticated()")
    public String deletePost(@PathVariable Long id, Principal principal, HttpServletRequest request) {

        Optional<Post> optionalPost = postService.getById(id);

        if (optionalPost.isPresent()) {

            Post post = optionalPost.get();

            // ✅ SECURITY FIX
            if (!post.getAccount().getEmail().equals(principal.getName())
                    && !request.isUserInRole("ROLE_ADMIN")) {
                return "redirect:/?error=not_allowed";
            }

            postService.deleteById(id);

            return "redirect:/";
        }

        return "redirect:/?error";
    }

}