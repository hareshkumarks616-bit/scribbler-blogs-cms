package org.hareshkumar.SpringBlog.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.models.Authority;
import org.hareshkumar.SpringBlog.repositories.AccountRepository;
import org.hareshkumar.SpringBlog.util.constants.Roles;

@Service
public class AccountService implements UserDetailsService {

    @Value("${app.photo.default}")
    private String defaultPhoto;

    private final AccountRepository accountRepository;

    private final PasswordEncoder passwordEncoder;

    AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Account save(Account account) {
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        account.setRole(Roles.USER.getRole());

        if (account.getPhoto() == null) {
            account.setPhoto(defaultPhoto);
        }

        return accountRepository.save(account);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        Optional<Account> optionalAccount = accountRepository.findOneByEmailIgnoreCase(email);

        if (optionalAccount.isEmpty()) {
            throw new UsernameNotFoundException("Account Not Found");
        }

        Account account = optionalAccount.get();

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(account.getRole()));

        for (Authority _auth : account.getAuthorities()) {
            authorities.add(new SimpleGrantedAuthority(_auth.getName()));

        }

        return new User(
                account.getEmail(),
                account.getPassword(),
                authorities);
    }

    public Optional<Account> findOneByEmail(String email) {
        return accountRepository.findOneByEmailIgnoreCase(email);
    }

    public Optional<Account> findById(long id) {
        return accountRepository.findById(id);
    }

    public Optional<Account> findByToken(String token) {
        return accountRepository.findByPasswordResetToken(token);
    }
    // Add this method for the Admin Dashboard
    public List<Account> findAll() {
        return accountRepository.findAll();
    }


}