package org.hareshkumar.SpringBlog.dto;

import java.time.LocalDateTime;
import org.hareshkumar.SpringBlog.models.Post;

public record PostResponseDto(
        Long id,
        String title,
        String body,
        String authorName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static PostResponseDto from(Post post) {
        String author = (post.getAccount() != null)
                ? post.getAccount().getFirstname() + " " + post.getAccount().getLastname()
                : "Anonymous";
        return new PostResponseDto(
                post.getId(),
                post.getTitle(),
                post.getBody(),
                author.trim(),
                post.getCreatedAt(),
                post.getUpdatedAt());
    }
}