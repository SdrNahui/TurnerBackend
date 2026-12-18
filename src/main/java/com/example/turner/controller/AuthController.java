package com.example.turner.controller;

import com.example.turner.dto.ChangePasswordRequest;
import com.example.turner.dto.ChangeUsernameRequest;
import com.example.turner.dto.LoginRequest;
import com.example.turner.dto.LoginResponse;
import com.example.turner.exception.IncorrectCurrentPasswordException;
import com.example.turner.exception.InvalidCredentialsException;
import com.example.turner.exception.UsernameAlreadyTakenException;
import com.example.turner.model.User;
import com.example.turner.repository.UserRepository;
import com.example.turner.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/turner/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, JwtService jwtService,
                          PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(InvalidCredentialsException::new);
        if(!passwordMatches(user, request.password())) {
            throw new InvalidCredentialsException();
        }
        return ResponseEntity.ok(buildLoginResponse(user));
    }

    @PutMapping("/change-username")
    public ResponseEntity<LoginResponse> changeUsername(@Valid @RequestBody ChangeUsernameRequest request,
                                                 Principal principal) {
        User user = findAuthenticatedUser(principal);
        verifyCurrentPassword(user, request.currentPassword());
        String newUsername = request.newUsername().trim();
        if(!newUsername.equals(user.getUsername())){
            if(userRepository.existsByUsername(newUsername)) {
                throw new UsernameAlreadyTakenException(newUsername);
            }
            user.setUsername(newUsername);
            userRepository.save(user);
        }
        return ResponseEntity.ok(buildLoginResponse(user));
    }

    @PutMapping("/change-password")
    public ResponseEntity<LoginResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                 Principal principal) {
        User user = findAuthenticatedUser(principal);
        verifyCurrentPassword(user, request.currentPassword());
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        return ResponseEntity.ok(buildLoginResponse(user));
    }

    private User findAuthenticatedUser(Principal principal) {
        return userRepository.findByUsername(principal.getName()).orElseThrow(InvalidCredentialsException::new);
    }

    private void verifyCurrentPassword(User user, String rawPassword) {
        if(!passwordMatches(user, rawPassword)) {
            throw new IncorrectCurrentPasswordException();
        }
    }

    private boolean passwordMatches(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name());
    }
}
