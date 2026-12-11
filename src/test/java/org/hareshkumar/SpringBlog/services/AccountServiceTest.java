package org.hareshkumar.SpringBlog.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.models.Authority;
import org.hareshkumar.SpringBlog.repositories.AccountRepository;
import org.hareshkumar.SpringBlog.util.constants.Roles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(accountService, "defaultPhoto", "images/person.png");
    }

    @Test
    void save_NewAccountWithoutPhoto_EncodesPasswordAssignsRoleAndDefaultPhoto() {
        Account account = new Account();
        account.setEmail("user@scribbler.com");
        account.setPassword("plainPassword123");

        when(passwordEncoder.encode("plainPassword123")).thenReturn("$2a$10$encodedHash");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account saved = accountService.save(account);

        assertEquals("$2a$10$encodedHash", saved.getPassword());
        assertEquals(Roles.USER.getRole(), saved.getRole());
        assertEquals("images/person.png", saved.getPhoto());
        verify(passwordEncoder).encode("plainPassword123");
        verify(accountRepository).save(account);
    }

    @Test
    void save_AccountWithExistingPhoto_PreservesCustomPhoto() {
        Account account = new Account();
        account.setEmail("user@scribbler.com");
        account.setPassword("secret");
        account.setPhoto("https://example.supabase.co/storage/v1/object/public/scribbler-avatars/profiles/1_avatar.png");

        when(passwordEncoder.encode("secret")).thenReturn("$2a$10$encoded");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account saved = accountService.save(account);

        assertEquals(
                "https://example.supabase.co/storage/v1/object/public/scribbler-avatars/profiles/1_avatar.png",
                saved.getPhoto()
        );
        verify(accountRepository).save(account);
    }

    @Test
    void loadUserByUsername_WhenAccountExists_ReturnsUserDetailsWithRoleAndAuthorities() {
        Authority customAuth = mock(Authority.class);
        when(customAuth.getName()).thenReturn("ACCESS_ADMIN_PANEL");

        Account account = new Account();
        account.setEmail("admin@scribbler.com");
        account.setPassword("$2a$10$hashedPassword");
        account.setRole("ROLE_ADMIN");
        account.setAuthorities(Set.of(customAuth));

        when(accountRepository.findOneByEmailIgnoreCase("admin@scribbler.com"))
                .thenReturn(Optional.of(account));

        UserDetails userDetails = accountService.loadUserByUsername("admin@scribbler.com");

        assertEquals("admin@scribbler.com", userDetails.getUsername());
        assertEquals("$2a$10$hashedPassword", userDetails.getPassword());

        Set<String> granted = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        assertEquals(Set.of("ROLE_ADMIN", "ACCESS_ADMIN_PANEL"), granted);
    }

    @Test
    void loadUserByUsername_WhenAccountNotFound_ThrowsUsernameNotFoundException() {
        when(accountRepository.findOneByEmailIgnoreCase("missing@scribbler.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> accountService.loadUserByUsername("missing@scribbler.com")
        );
    }

    @Test
    void findByToken_WhenTokenMatches_ReturnsAccount() {
        Account account = new Account();
        account.setEmail("reset@scribbler.com");
        account.setPasswordResetToken("abc-123-token");

        when(accountRepository.findByPasswordResetToken("abc-123-token"))
                .thenReturn(Optional.of(account));

        Optional<Account> result = accountService.findByToken("abc-123-token");

        assertTrue(result.isPresent());
        assertEquals("reset@scribbler.com", result.get().getEmail());
        verify(accountRepository).findByPasswordResetToken("abc-123-token");
    }

    @Test
    void findOneByEmail_DelegatesToCaseInsensitiveLookup() {
        Account account = new Account();
        account.setEmail("user@scribbler.com");

        when(accountRepository.findOneByEmailIgnoreCase("USER@scribbler.com"))
                .thenReturn(Optional.of(account));

        Optional<Account> result = accountService.findOneByEmail("USER@scribbler.com");

        assertTrue(result.isPresent());
        verify(accountRepository).findOneByEmailIgnoreCase("USER@scribbler.com");
    }
}