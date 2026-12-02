package org.hareshkumar.SpringBlog.services;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.hareshkumar.SpringBlog.models.Authority;
import org.hareshkumar.SpringBlog.repositories.AuthorityRepository;

@Service
public class AuthorityService {

    private final AuthorityRepository authorityRepository;

    AuthorityService(AuthorityRepository authorityRepository) {
        this.authorityRepository = authorityRepository;
    }

    public Authority save(Authority authority) {
        return authorityRepository.save(authority);
    }

    public Optional<Authority> findById(Long id) {
        return authorityRepository.findById(id);
    }
}