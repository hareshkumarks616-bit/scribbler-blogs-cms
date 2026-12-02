package org.studyeasy.SpringBlog.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.studyeasy.SpringBlog.models.Authority;

public interface AuthorityRepository extends JpaRepository<Authority, Long> {
    
}
