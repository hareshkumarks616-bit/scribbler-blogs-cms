package org.hareshkumar.SpringBlog.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.hareshkumar.SpringBlog.util.constants.Authorities;

@Configuration
@EnableMethodSecurity
public class WebSecurityConfig {

        private static final String[] WHITELIST = {
                        "/",
                        "/login",
                        "/register",
                        "/forgot-password",
                        "/reset_password",  
                        "/change-password",
                        "/about_us",
                        "/error",
                        "/posts/**",
                        "/db-console/**", 
                        "/css/**",
                        "/fonts/**",
                        "/images/**",
                        "/js/**"
        };

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

                http
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                                                .requestMatchers(WHITELIST).permitAll()
                                                .requestMatchers("/profile/**").authenticated()
                                                .requestMatchers("/editor/**")
                                                .hasAnyAuthority("ROLE_ADMIN", "ROLE_EDITOR")
                                                .requestMatchers("/admin/**")
                                                .hasAnyAuthority("ROLE_ADMIN",
                                                                Authorities.ACCESS_ADMIN_PANEL.getPrivilege())
                                                .anyRequest().authenticated())

                                .formLogin(login -> login
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .usernameParameter("email")
                                                .passwordParameter("password")
                                                .defaultSuccessUrl("/", true)
                                                .failureUrl("/login?error")
                                                .permitAll())

                                .rememberMe(me -> me
                                                .rememberMeParameter("remember-me"))
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/"))
                                .httpBasic(httpBasic -> {
                                }) // optional
                                .csrf(csrf -> csrf.disable())
                                .headers(headers -> headers
                                                .frameOptions(frame -> frame.disable()));

                return http.build();
        }
}