package com.example.turner.config;

import com.example.turner.model.Role;
import com.example.turner.model.User;
import com.example.turner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class InitialAdminSeeder implements ApplicationRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String initialAdminUsername;
    private final String initialAdminPassword;

    public InitialAdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                              @Value("${INITIAL_ADMIN_USERNAME:}") String initialAdminUsername,
                              @Value("${INITIAL_ADMIN_PASSWORD:}") String initialAdminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialAdminUsername = initialAdminUsername.trim();
        this.initialAdminPassword = initialAdminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if(isAdminCreationNotRequested(initialAdminUsername)) {
            return;
        }
        if(adminAlreadyExists(initialAdminUsername)) {
            return;
        }
        validatePassword(initialAdminPassword);
        createAdmin(initialAdminUsername, initialAdminPassword);
    }

    private boolean isAdminCreationNotRequested(String username) {
        return username == null || username.isBlank();
    }

    private boolean adminAlreadyExists(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    private void validatePassword(String userPassword) {
        if(userPassword == null || userPassword.isBlank()) {
            throw new IllegalStateException("Falta la variable INITIAL_ADMIN_PASSWORD.");
        }
    }

    private void createAdmin(String username, String userPassword) {
        User admin = new User();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(userPassword));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
    }
}
