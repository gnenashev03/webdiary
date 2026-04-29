package ru.ssau.web.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // Вставляем значения @Value вручную через ReflectionTestUtils
        ReflectionTestUtils.setField(jwtUtil, "secretKey",
                "mySecretKeyForJWTGenerationMustBeLongEnough");
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", 3600000L);

        userDetails = User.withUsername("testuser")
                .password("password")
                .authorities(Collections.emptyList())
                .build();
    }

    @Test
    void generateToken_shouldReturnNonNullToken() {
        String token = jwtUtil.generateToken(userDetails);
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void extractUsername_shouldReturnCorrectUsername() {
        String token = jwtUtil.generateToken(userDetails);
        assertEquals("testuser", jwtUtil.extractUsername(token));
    }

    @Test
    void generateTokenWithUserId_shouldEmbedUserId() {
        String token = jwtUtil.generateToken(userDetails, 42L);
        Long extracted = jwtUtil.extractUserId(token);
        assertEquals(42L, extracted);
    }

    @Test
    void validateToken_shouldReturnTrueForValidToken() {
        String token = jwtUtil.generateToken(userDetails);
        assertTrue(jwtUtil.validateToken(token, userDetails));
    }

    @Test
    void validateToken_shouldReturnFalseForWrongUser() {
        String token = jwtUtil.generateToken(userDetails);

        UserDetails anotherUser = User.withUsername("hacker")
                .password("password")
                .authorities(Collections.emptyList())
                .build();

        assertFalse(jwtUtil.validateToken(token, anotherUser));
    }

    @Test
    void validateToken_shouldReturnFalseForExpiredToken() {
        // Выставляем истёкший срок
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", -1000L);
        String expiredToken = jwtUtil.generateToken(userDetails);

        assertFalse(jwtUtil.validateToken(expiredToken, userDetails));
    }

    @Test
    void extractExpiration_shouldReturnFutureDate() {
        String token = jwtUtil.generateToken(userDetails);
        Date expiration = jwtUtil.extractExpiration(token);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void generateRefreshToken_shouldBeValidAndExtractableUsername() {
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);
        assertNotNull(refreshToken);
        assertEquals("testuser", jwtUtil.extractUsername(refreshToken));
    }

    @Test
    void extractUserId_shouldReturnNullWhenNoUserIdInToken() {
        // generateToken без userId
        String token = jwtUtil.generateToken(userDetails);
        assertNull(jwtUtil.extractUserId(token));
    }
}
