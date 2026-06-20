package com.relatosdepapel.users.controller;

import com.relatosdepapel.users.auth.TokenStore;
import com.relatosdepapel.users.dto.UserProfileDto;
import com.relatosdepapel.users.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final TokenStore tokenStore;

    public UserController(UserRepository userRepository, TokenStore tokenStore) {
        this.userRepository = userRepository;
        this.tokenStore = tokenStore;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileDto> getById(@PathVariable String id) {
        return userRepository.findById(id)
                .map(UserProfileDto::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "accessToken", required = false) String accessToken) {
        String token = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7);
        }
        if ((token == null || token.isBlank()) && accessToken != null && !accessToken.isBlank()) {
            token = accessToken;
        }
        return tokenStore.getUser(token)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(401).build());
    }
}
