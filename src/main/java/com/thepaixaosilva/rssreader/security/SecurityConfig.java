package com.thepaixaosilva.rssreader.security;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.thepaixaosilva.rssreader.repositories.UserRepository;
import com.thepaixaosilva.rssreader.services.UserService;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ObjectProvider<UserRepository> userRepositoryProvider;
    private final ObjectProvider<JwtService> jwtServiceProvider;
    private final ObjectProvider<UserService> userServiceProvider;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(ObjectProvider<UserRepository> userRepositoryProvider,
            ObjectProvider<JwtService> jwtServiceProvider,
            ObjectProvider<UserService> userServiceProvider,
            PasswordEncoder passwordEncoder) {
        this.userRepositoryProvider = userRepositoryProvider;
        this.jwtServiceProvider = jwtServiceProvider;
        this.userServiceProvider = userServiceProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            UserRepository userRepository = userRepositoryProvider.getIfAvailable();
            if (userRepository == null) {
                throw new UsernameNotFoundException("UserRepository not available");
            }
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username));
        };
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtService jwtService = jwtServiceProvider.getIfAvailable();
        UserService userService = userServiceProvider.getIfAvailable();

        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> response
                                .sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/web/login", "/web/register", "/web/logout").permitAll()
                        .requestMatchers("/web/**").permitAll()
                        .requestMatchers("/", "/error").permitAll()
                        .anyRequest().authenticated());

        if (jwtService != null && userService != null) {
            http.addFilterBefore(
                    new JwtAuthFilter(jwtService, userService),
                    UsernamePasswordAuthenticationFilter.class);
        }

        http.authenticationProvider(authenticationProvider());

        return http.build();
    }
}
