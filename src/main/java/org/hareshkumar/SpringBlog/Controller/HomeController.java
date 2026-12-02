package org.hareshkumar.SpringBlog.Controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.hareshkumar.SpringBlog.models.Post;
import org.hareshkumar.SpringBlog.services.PostService;

@Controller
public class HomeController {

    private final PostService postService;

    HomeController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "2") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            Model model) {

        // Spring Data pages are 0-indexed, so we subtract 1 from the page number
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(sortBy).descending());

        // Fetch the paginated results from your service
        Page<Post> posts = postService.findAll(pageable);

        // Pass the Page object to Thymeleaf
        model.addAttribute("posts", posts);
        return "home_views/home";
    }

    @GetMapping("/home")
    public String redirectHome() {
        return "redirect:/";
    }

    @GetMapping("/editor")
    public String editor(Model model) {
        return "account_views/editor";
    }

    @GetMapping("/about_us")
    public String aboutUs() {
        return "account_views/about_us";
    }
}