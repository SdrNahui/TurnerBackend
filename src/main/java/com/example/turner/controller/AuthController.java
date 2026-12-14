package com.example.turner.controller;

import com.example.turner.dto.ChangePasswordRequest;
import com.example.turner.dto.LoginRequest;
import com.example.turner.dto.LoginResponse;
import com.example.turner.exception.InvalidCredentialsException;
import com.example.turner.model.User;
import com.example.turner.repository.UserRepository;
import com.example.turner.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;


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
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        User user = userRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(InvalidCredentialsException::new);
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return ResponseEntity.ok(new LoginResponse(token, user.getRole().name()));
    }
    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request,
                                                 @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String username = jwtService.extractUsername(token);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("Contraseña actual incorrecta");
        }

        user.setUsername(request.getNewUsername() != null && !request.getNewUsername().isBlank()
                ? request.getNewUsername().trim() : user.getUsername());
        user.setPassword(request.getNewPassword() != null && !request.getNewPassword().isBlank()
                ? passwordEncoder.encode(request.getNewPassword()) : user.getPassword());
        userRepository.save(user);
        return ResponseEntity.ok("Actualizado");
    }
}
