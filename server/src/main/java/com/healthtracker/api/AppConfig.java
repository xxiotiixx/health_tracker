package com.healthtracker.api;

import com.healthtracker.auth.AuthService;
import com.healthtracker.auth.JdbcUserRepository;
import com.healthtracker.auth.TokenService;
import com.healthtracker.db.Database;
import com.healthtracker.profile.JdbcProfileRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public Database database() {
        return Database.fromEnvironment();
    }

    @Bean
    public JdbcUserRepository userRepository(Database database) {
        return new JdbcUserRepository(database);
    }

    @Bean
    public JdbcProfileRepository profileRepository(Database database) {
        return new JdbcProfileRepository(database);
    }

    @Bean
    public TokenService tokenService() {
        return TokenService.fromEnvironment();
    }

    @Bean
    public AuthService authService(JdbcUserRepository users, TokenService tokens) {
        return new AuthService(users, tokens);
    }
}