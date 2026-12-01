package de.likeherotozero.config;

import de.likeherotozero.model.User;
import de.likeherotozero.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserInitializer {

    @Bean
    public CommandLineRunner initializeUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            String password = System.getenv("SCIENTIST_PASSWORD");

            if (password != null && !password.isBlank()
                    && userRepository.findByUsername("scientist").isEmpty()) {

                User user = new User();
                user.setUsername("scientist");
                user.setPasswordHash(passwordEncoder.encode(password));

                userRepository.save(user);
            }
        };
    }
}