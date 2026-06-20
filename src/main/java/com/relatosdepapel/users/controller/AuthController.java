package com.relatosdepapel.users.controller;

import com.relatosdepapel.users.auth.TokenStore;
import com.relatosdepapel.users.dto.AuthResponse;
import com.relatosdepapel.users.dto.LoginRequest;
import com.relatosdepapel.users.dto.TokenRequest;
import com.relatosdepapel.users.dto.TokenValidationResponse;
import com.relatosdepapel.users.dto.UserProfileDto;
import com.relatosdepapel.users.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final TokenStore tokenStore;

    public AuthController(UserRepository userRepository, TokenStore tokenStore) {
        this.userRepository = userRepository;
        this.tokenStore = tokenStore;
    }

    @PostMapping({"/login", "/token"})
    public ResponseEntity<AuthResponse> createToken(@Valid @RequestBody LoginRequest request) {
        return userRepository.findByUsernameIgnoreCase(request.username())
                .filter(user -> user.getPassword().equals(request.password()))
                .map(UserProfileDto::from)
                .map(tokenStore::createToken)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(401).build());
    }

    @PostMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validateToken(@Valid @RequestBody TokenRequest request) {
        TokenValidationResponse validation = tokenStore.validate(request.token());
        if (!validation.valid()) {
            return ResponseEntity.status(401).body(validation);
        }
        return ResponseEntity.ok(validation);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody TokenRequest request) {
        return tokenStore.refresh(request.token())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(401).build());
    }
}
