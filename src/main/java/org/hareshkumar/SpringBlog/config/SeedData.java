package org.hareshkumar.SpringBlog.config;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.time.LocalDate; 
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.hareshkumar.SpringBlog.models.Account;
import org.hareshkumar.SpringBlog.models.Authority;
import org.hareshkumar.SpringBlog.models.Post;
import org.hareshkumar.SpringBlog.repositories.AccountRepository;
import org.hareshkumar.SpringBlog.services.AuthorityService;
import org.hareshkumar.SpringBlog.services.EmailService;
import org.hareshkumar.SpringBlog.services.PostService;
import org.hareshkumar.SpringBlog.util.constants.Authorities;
import org.hareshkumar.SpringBlog.util.constants.Roles;

@Component
public class SeedData implements CommandLineRunner {

    private final PostService postService;
    private final AccountRepository accountRepository;
    private final AuthorityService authorityService;
    private final PasswordEncoder passwordEncoder; 
    
    @SuppressWarnings("unused")
    private final EmailService emailService;

    SeedData(PostService postService, AccountRepository accountRepository, AuthorityService authorityService, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.postService = postService;
        this.accountRepository = accountRepository;
        this.authorityService = authorityService;
        this.passwordEncoder = passwordEncoder; 
        this.emailService = emailService;
    }

    @Override
    public void run(String... args) throws Exception {
        
        List<Post> posts = postService.findAll();

        if (posts.size() == 0) {

            // Create Authorities
            for (Authorities auth : Authorities.values()) {
                Authority authority = new Authority();
                authority.setId(auth.getId());
                authority.setName(auth.getPrivilege());
                authorityService.save(authority);
            }

            Account account01 = new Account();
            Account account02 = new Account();
            Account account03 = new Account();
            Account account04 = new Account();

            // Create accounts
            account01.setEmail("user@user.com");
            account01.setPassword(passwordEncoder.encode("pass001"));
            account01.setFirstname("user");
            account01.setLastname("user1");
            account01.setAge(36);
            account01.setDate_of_birth(LocalDate.parse("1990-01-01"));
            account01.setGender("Female");
            account01.setRole(Roles.USER.getRole());

            account02.setEmail("hareshkumarks616@gmail.com");
            account02.setPassword(passwordEncoder.encode("pass002"));
            account02.setFirstname("admin");
            account02.setLastname("administrator");
            account02.setAge(26);
            account02.setDate_of_birth(LocalDate.parse("2000-01-01"));
            account02.setGender("Male");
            account02.setRole(Roles.ADMIN.getRole());

            account03.setEmail("editor@editor.com");
            account03.setPassword(passwordEncoder.encode("pass003"));
            account03.setFirstname("editor");
            account03.setLastname("post");
            account03.setAge(34);
            account03.setDate_of_birth(LocalDate.parse("1992-01-01"));
            account03.setGender("Male");
            account03.setRole(Roles.EDITOR.getRole());

            Set<Authority> editorAuthorities = new HashSet<>();
            authorityService.findById(Authorities.ROLE_EDITOR.getId())
                    .ifPresent(editorAuthorities::add);
            account03.setAuthorities(editorAuthorities);

            account04.setEmail("super_editor@editor.com");
            account04.setPassword(passwordEncoder.encode("pass004"));
            account04.setFirstname("super_editor");
            account04.setLastname("blogger");
            account04.setAge(31);
            account04.setDate_of_birth(LocalDate.parse("1995-01-01"));
            account04.setGender("Female");
            account04.setRole(Roles.EDITOR.getRole());

            // Create authority set for Super Editor
            Set<Authority> authorities = new HashSet<>();
            authorityService.findById(Authorities.RESET_ANY_USER_PASSWORD.getId())
                    .ifPresent(authorities::add);
            authorityService.findById(Authorities.ACCESS_ADMIN_PANEL.getId())
                    .ifPresent(authorities::add);
            account04.setAuthorities(authorities);

            Set<Authority> adminAuthorities = new HashSet<>();
            authorityService.findById(Authorities.ROLE_ADMIN.getId())
                    .ifPresent(adminAuthorities::add);
            account02.setAuthorities(adminAuthorities);

            // Save accounts to repository
            accountRepository.save(account01);
            accountRepository.save(account02);
            accountRepository.save(account03);
            accountRepository.save(account04);

            // Create posts
            Post post01 = new Post();
            post01.setTitle("About Git");
            post01.setBody("""
                    <br/>
                    <img src="https://upload.wikimedia.org/wikipedia/commons/thumb/c/c2/GitHub_Invertocat_Logo.svg/330px-GitHub_Invertocat_Logo.svg.png" width="250" height="auto"/>
                    <br/>
                    Git is a distributed version control system.

                    It helps developers manage source code versions and collaborate.

                    Design goals of Git include:
                    - Speed
                    - Data integrity
                    - Distributed workflows

                    Git allows multiple developers to work on branches independently and merge changes later.
                    """);
            post01.setAccount(account01);

            Post post02 = new Post();
            post02.setTitle("Spring Framework");
            post02.setBody("""
                    Spring Framework is a Java application framework.
                    <br/>
                    <img src="https://upload.wikimedia.org/wikipedia/commons/4/44/Spring_Framework_Logo_2018.svg" 
                              width="250" height="auto" alt="Spring Framework Logo"/>
                    <br/>
                    Developer: VMware
                    Initial release: 2002

                    It provides:
                    - Dependency Injection
                    - Web MVC framework
                    - Integration with databases

                    Spring is widely used for building enterprise-level applications.
                    <br/>
                    """);
            post02.setAccount(account02);

            Post post03 = new Post();
            post03.setTitle("Java (software platform)");
            post03.setBody("""
                    Spring Framework is a Java application framework.
                    <br/>
                    <img src="https://upload.wikimedia.org/wikipedia/en/d/d7/Dukesource125.gif" width="150" height="100"/>
                    <br/>
                    Java is a set of computer software and specifications that provides a software platform for developing application software and deploying it in a cross-platform computing environment.
                    Java is used in a wide variety of computing platforms from embedded devices and mobile phones to enterprise servers and supercomputers. 
                    Java applets, which are less common than standalone Java applications, were commonly run in secure, sandboxed environments to provide
                    many features of native applications through being embedded in HTML pages.
                    <br/>
                    """);
            
            // ✅ FIXED TYPO HERE: Now properly sets the account on post03
            post03.setAccount(account03); 

            postService.save(post01);
            postService.save(post02);
            postService.save(post03);
        }
    }
}