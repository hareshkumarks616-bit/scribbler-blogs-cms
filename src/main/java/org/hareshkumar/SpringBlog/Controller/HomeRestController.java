package org.hareshkumar.SpringBlog.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.hareshkumar.SpringBlog.dto.PostResponseDto;
import org.hareshkumar.SpringBlog.services.PostService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts")
@Tag(name = "Posts API", description = "Public read-only REST endpoints for Scribbler posts")
public class HomeRestController {

    private final PostService postService;

    public HomeRestController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    @Operation(summary = "List paginated blog posts")
    public Page<PostResponseDto> getPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        return postService
                .findAll(PageRequest.of(page, size, Sort.by(sortBy).descending()))
                .map(PostResponseDto::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single post by ID")
    public ResponseEntity<PostResponseDto> getPostById(@PathVariable Long id) {
        return postService.getById(id)
                .map(PostResponseDto::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
