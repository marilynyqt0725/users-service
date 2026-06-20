package com.relatosdepapel.users.auth;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.relatosdepapel.users.dto.UserProfileDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private static final String ALGORITHM = "HmacSHA256";
    private final String secret;
    private final long jwtExpirationSeconds;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtUtil(@Value("${auth.jwt.secret:relatos-gateway-secret-2026}") String secret,
                   @Value("${auth.jwt.expiration-seconds:3600}") long jwtExpirationSeconds) {
        this.secret = secret;
        this.jwtExpirationSeconds = jwtExpirationSeconds;
    }

    public String generateToken(UserProfileDto user) {
        long now = Instant.now().getEpochSecond();
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", user.id());
        payload.put("username", user.username());
        payload.put("email", user.username());
        payload.put("name", user.name());
        payload.put("iat", now);
        payload.put("exp", now + jwtExpirationSeconds);

        try {
            String encodedHeader = base64UrlEncode(objectMapper.writeValueAsBytes(header));
            String encodedPayload = base64UrlEncode(objectMapper.writeValueAsBytes(payload));
            String unsignedToken = encodedHeader + "." + encodedPayload;
            return unsignedToken + "." + sign(unsignedToken);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to generate JWT", e);
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM));
            return base64UrlEncode(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to sign JWT", e);
        }
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
