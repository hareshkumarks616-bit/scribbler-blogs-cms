package org.hareshkumar.SpringBlog.Controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.hareshkumar.SpringBlog.services.PostService;

@RestController
@RequestMapping("/api/v1")
public class HomeRestController {

    @SuppressWarnings("unused")
    private final PostService postService;
        Logger logger = LoggerFactory.getLogger(HomeRestController.class);

    HomeRestController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String home() {
        logger.debug("This is a Test error log");
        return "sample response";
    }

}