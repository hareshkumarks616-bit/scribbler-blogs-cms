package org.hareshkumar.SpringBlog.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.hareshkumar.SpringBlog.models.Post;

public interface PostRepository extends JpaRepository<Post, Long> {
    
}
