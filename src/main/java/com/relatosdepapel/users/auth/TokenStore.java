package com.relatosdepapel.users.auth;

import com.relatosdepapel.users.dto.AuthResponse;
import com.relatosdepapel.users.dto.TokenValidationResponse;
import com.relatosdepapel.users.dto.UserProfileDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class TokenStore {

    private final ConcurrentMap<String, StoredToken> tokens = new ConcurrentHashMap<>();
    private final JwtUtil jwtUtil;
    private final long tokenExpirationSeconds;

    public TokenStore(JwtUtil jwtUtil,
                      @Value("${auth.opaque-token.expiration-seconds:3600}") long tokenExpirationSeconds) {
        this.jwtUtil = jwtUtil;
        this.tokenExpirationSeconds = tokenExpirationSeconds;
    }

    public AuthResponse createToken(UserProfileDto user) {
        String opaqueToken = UUID.randomUUID().toString();
        long expiresAt = Instant.now().plusSeconds(tokenExpirationSeconds).toEpochMilli();
        String jwt = jwtUtil.generateToken(user);
        tokens.put(opaqueToken, new StoredToken(user, jwt, expiresAt));
        return new AuthResponse(opaqueToken, "Bearer", tokenExpirationSeconds, user);
    }

    public TokenValidationResponse validate(String opaqueToken) {
        return getStoredToken(opaqueToken)
                .map(stored -> new TokenValidationResponse(true, stored.jwt(), stored.expiresAt(), stored.user()))
                .orElse(TokenValidationResponse.invalid());
    }

    public Optional<UserProfileDto> getUser(String opaqueToken) {
        return getStoredToken(opaqueToken).map(StoredToken::user);
    }

    public Optional<AuthResponse> refresh(String opaqueToken) {
        Optional<StoredToken> current = getStoredToken(opaqueToken);
        if (current.isEmpty()) {
            return Optional.empty();
        }
        tokens.remove(opaqueToken);
        return Optional.of(createToken(current.get().user()));
    }

    private Optional<StoredToken> getStoredToken(String opaqueToken) {
        if (opaqueToken == null || opaqueToken.isBlank()) {
            return Optional.empty();
        }
        StoredToken stored = tokens.get(opaqueToken);
        if (stored == null) {
            return Optional.empty();
        }
        if (stored.expiresAt() < Instant.now().toEpochMilli()) {
            tokens.remove(opaqueToken);
            return Optional.empty();
        }
        return Optional.of(stored);
    }

    private record StoredToken(UserProfileDto user, String jwt, long expiresAt) {
    }
}
