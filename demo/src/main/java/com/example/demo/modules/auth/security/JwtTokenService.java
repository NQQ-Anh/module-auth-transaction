package com.example.demo.modules.auth.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.example.demo.common.exception.UnauthorizedException;
import com.example.demo.modules.auth.entity.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

    private static final String HMAC_ALGO = "HmacSHA256";
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();

    private final ObjectMapper objectMapper;
    private final byte[] secretBytes;
    private final long expirationMinutes;

    public JwtTokenService(
        ObjectMapper objectMapper,
        @Value("${app.jwt.secret}") String secret,
        @Value("${app.jwt.expiration-minutes:720}") long expirationMinutes
    ) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("app.jwt.secret must not be empty.");
        }
        this.objectMapper = objectMapper;
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMinutes = expirationMinutes;
    }

    public String generateToken(User user, String maCn) {
        try {
            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", String.valueOf(user.getId()));
            payload.put("userId", user.getId());
            payload.put("role", user.getRole());
            payload.put("maCn", maCn);
            payload.put("exp", Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES).getEpochSecond());

            String headerPart = BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadPart = BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
            String content = headerPart + "." + payloadPart;
            String signature = BASE64_URL_ENCODER.encodeToString(hmac(content));
            return content + "." + signature;
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot generate JWT.", ex);
        }
    }

    public AuthPrincipal parseToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new UnauthorizedException("Invalid JWT format.");
            }

            String content = parts[0] + "." + parts[1];
            byte[] actualSignature = BASE64_URL_DECODER.decode(parts[2]);
            byte[] expectedSignature = hmac(content);
            if (!MessageDigest.isEqual(actualSignature, expectedSignature)) {
                throw new UnauthorizedException("Invalid JWT signature.");
            }

            byte[] payloadBytes = BASE64_URL_DECODER.decode(parts[1]);
            Map<String, Object> payload = objectMapper.readValue(payloadBytes, new TypeReference<>() {
            });

            long exp = toLong(payload.get("exp"));
            if (Instant.now().getEpochSecond() >= exp) {
                throw new UnauthorizedException("JWT is expired.");
            }

            Long userId = toLong(payload.get("userId"));
            String role = String.valueOf(payload.get("role"));
            String maCn = payload.get("maCn") == null ? null : String.valueOf(payload.get("maCn"));
            if (userId == null || role == null || role.isBlank()) {
                throw new UnauthorizedException("JWT payload is invalid.");
            }

            return new AuthPrincipal(userId, role, maCn);
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new UnauthorizedException("Invalid JWT token.");
        }
    }

    private byte[] hmac(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGO);
        mac.init(new SecretKeySpec(secretBytes, HMAC_ALGO));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer integerValue) {
            return integerValue.longValue();
        }
        if (value instanceof Long longValue) {
            return longValue;
        }
        if (value instanceof Double doubleValue) {
            return doubleValue.longValue();
        }
        if (value instanceof String stringValue && !stringValue.isBlank()) {
            return Long.parseLong(stringValue);
        }
        return null;
    }
}
