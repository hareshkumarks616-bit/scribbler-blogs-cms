package org.studyeasy.SpringBlog.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.studyeasy.SpringBlog.models.Post;

public interface PostRepository extends JpaRepository<Post, Long> {
    
}
