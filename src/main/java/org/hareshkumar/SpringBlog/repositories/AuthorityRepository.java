package org.hareshkumar.SpringBlog.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.hareshkumar.SpringBlog.models.Authority;

public interface AuthorityRepository extends JpaRepository<Authority, Long> {
    
}
