package com.dms.common.config;

import com.dms.domain.user.entity.User;
import com.dms.domain.user.entity.UserStatus;
import com.dms.domain.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapDataConfig {

    @Bean
    public CommandLineRunner bootstrapUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            bootstrapUser(userRepository, passwordEncoder, "admin", "admin1234", "관리자", "admin@example.com");
            bootstrapUser(userRepository, passwordEncoder, "admin1", "admin1234", "관리자1", "admin1@example.com");
            bootstrapUser(userRepository, passwordEncoder, "developer", "dev1234", "개발자", "developer@example.com");
            bootstrapUser(userRepository, passwordEncoder, "guest", "guest1234", "게스트", "guest@example.com");
        };
    }

    private void bootstrapUser(UserRepository userRepository, PasswordEncoder passwordEncoder, String username,
                               String rawPassword, String displayName, String email) {
        userRepository.findByUsername(username).orElseGet(() ->
                userRepository.save(new User(
                        username,
                        passwordEncoder.encode(rawPassword),
                        displayName,
                        email,
                        UserStatus.ACTIVE
                )));
    }
}
