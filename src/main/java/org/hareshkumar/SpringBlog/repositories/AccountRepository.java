package org.hareshkumar.SpringBlog.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.hareshkumar.SpringBlog.models.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {

    // Add this to fix the current error
    Optional<Account> findByEmail(String email);

    // Add this so your "change password" page can find the token later!
    Optional<Account> findByPasswordResetToken(String token);

    Optional<Account> findOneByEmailIgnoreCase(String email);
}