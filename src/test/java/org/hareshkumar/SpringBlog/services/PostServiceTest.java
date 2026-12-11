package org.hareshkumar.SpringBlog.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.hareshkumar.SpringBlog.models.Post;
import org.hareshkumar.SpringBlog.repositories.PostRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    @Test
    void save_NewPost_SetsCreatedAtAndUpdatedAt() {
        Post newPost = new Post();
        newPost.setTitle("Spring Boot Testing");
        newPost.setBody("Unit testing with Mockito.");

        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post saved = postService.save(newPost);

        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        verify(postRepository, times(1)).save(newPost);
    }

    @Test
    void save_ExistingPost_PreservesCreatedAtAndRefreshesUpdatedAt() {
        LocalDateTime originalCreatedAt = LocalDateTime.of(2026, 1, 1, 10, 0);
        Post existingPost = new Post();
        existingPost.setId(10L);
        existingPost.setTitle("Updated Title");
        existingPost.setBody("Updated content");
        existingPost.setCreatedAt(originalCreatedAt);

        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post saved = postService.save(existingPost);

        assertEquals(originalCreatedAt, saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertTrue(saved.getUpdatedAt().isAfter(originalCreatedAt));
        verify(postRepository, times(1)).save(existingPost);
    }

    @Test
    void getById_WhenPostExists_ReturnsPost() {
        Post post = new Post();
        post.setId(1L);
        post.setTitle("Hello Scribbler");

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        Optional<Post> result = postService.getById(1L);

        assertTrue(result.isPresent());
        assertEquals("Hello Scribbler", result.get().getTitle());
        verify(postRepository).findById(1L);
    }

    @Test
    void getById_WhenPostDoesNotExist_ReturnsEmpty() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Post> result = postService.getById(99L);

        assertTrue(result.isEmpty());
        verify(postRepository).findById(99L);
    }

    @Test
    void findAll_WithPageable_ReturnsPaginatedPosts() {
        Post p1 = new Post();
        p1.setTitle("Post 1");
        Post p2 = new Post();
        p2.setTitle("Post 2");

        Pageable pageable = PageRequest.of(0, 2);
        Page<Post> expectedPage = new PageImpl<>(List.of(p1, p2), pageable, 2);

        when(postRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<Post> result = postService.findAll(pageable);

        assertEquals(2, result.getContent().size());
        assertEquals("Post 1", result.getContent().get(0).getTitle());
        verify(postRepository).findAll(pageable);
    }

    @Test
    void deleteById_DelegatesToRepository() {
        postService.deleteById(5L);

        verify(postRepository, times(1)).deleteById(5L);
    }
}