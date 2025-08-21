package org.hcl.petstore.serviceTest;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.hcl.petstore.service.JWTService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JWTServiceTest {

    @InjectMocks
    private JWTService jwtService;
    private UserDetails testUserDetails;
    private String testUsername = "testuser";


    @BeforeEach
    void setUp() throws NoSuchAlgorithmException {
        jwtService = new JWTService();
        testUserDetails = new User(testUsername, "password", Collections.emptyList());
        jwtService.secretKey="oNpliDqW9byzO5HXnvGJufzx/JqImYAPpZS5OyuJOgw=";
    }

    @Test
    void constructor_ShouldInitializeSecretKey() {
        assertNotNull(jwtService);

        // java.lang.reflect.Field secretKeyField = JWTService.class.getDeclaredField("secretKey");
//            secretKeyField.setAccessible(true);
        String secretKeyValue = jwtService.getSecretKey();
        assertNotNull(secretKeyValue);
        assertFalse(secretKeyValue.isEmpty());
    }

    @Test
    void generateToken_ShouldReturnValidToken() {
        String token = jwtService.generateToken(testUsername);

        // Assert that the token is not null or empty
        assertNotNull(token);
        assertFalse(token.isEmpty());

        // Verify that the username can be extracted
        String extractedUsername = jwtService.extractUserName(token);
        assertEquals(testUsername, extractedUsername);

        // Verify issuedAt and expiration are present and valid
        Date issuedAt = jwtService.extractClaim(token, io.jsonwebtoken.Claims::getIssuedAt);
        Date expiration = jwtService.extractClaim(token, io.jsonwebtoken.Claims::getExpiration);
        assertNotNull(issuedAt);
        assertNotNull(expiration);
        assertTrue(expiration.after(issuedAt));
    }

    @Test
    void extractUserName_ShouldReturnCorrectUsername() {
        String token = jwtService.generateToken(testUsername);
        String extractedUsername = jwtService.extractUserName(token);
        assertEquals(testUsername, extractedUsername);
    }

    @Test
    void extractExpiration_ShouldReturnCorrectExpirationDate() {
        String token = jwtService.generateToken(testUsername);
        Date issuedAt = jwtService.extractClaim(token, io.jsonwebtoken.Claims::getIssuedAt);
        Date expiration = jwtService.extractExpiration(token);
        assertNotNull(issuedAt, "IssuedAt date should not be null.");
        assertNotNull(expiration, "Expiration date should not be null.");
        long durationMillis = expiration.getTime() - issuedAt.getTime();
        long expectedDurationMillis = 60L * 60 * 120 * 1000;
        long toleranceMillis = 5000;
        String failureMessage = String.format(
                "Expiration duration (%d ms) should be around %d ms (120 hours) with a tolerance of %d ms. IssuedAt: %s, Expiration: %s",
                durationMillis, expectedDurationMillis, toleranceMillis, issuedAt, expiration
        );

        assertTrue(durationMillis >= expectedDurationMillis - toleranceMillis &&
                        durationMillis <= expectedDurationMillis + toleranceMillis,
                failureMessage);
        assertTrue(expiration.after(new Date()), "Token expiration should be in the future relative to current test time.");
    }


    @Test
    void validateToken_ShouldReturnTrueForValidToken() {
        String token = jwtService.generateToken(testUsername);
        assertTrue(jwtService.validateToken(token, testUserDetails));
    }

//    @Test
//    void validateToken_ShouldThrowExpiredJwtExceptionForExpiredToken() throws InterruptedException, NoSuchAlgorithmException {
//        JWTService shortExpiryService = new JWTService() {
//            @Override
//            public String generateToken(String username) {
//                return Jwts.builder()
//                        .claims()
//                        .subject(username)
//                        .issuedAt(new Date(System.currentTimeMillis()))
//                        .expiration(new Date(System.currentTimeMillis() + 100))
//                        .and()
//                        .signWith(getKey())
//                        .compact();
//            }
//        };
//
//        String expiredToken = shortExpiryService.generateToken(testUsername);
//        Thread.sleep(200);
//        assertThrows(ExpiredJwtException.class, () -> {
//            shortExpiryService.validateToken(expiredToken, testUserDetails);
//        });
//    }


    @Test
    void validateToken_ShouldReturnFalseForInvalidUsername() {
        String token = jwtService.generateToken(testUsername);
        UserDetails wrongUserDetails = new User("wronguser", "password", Collections.emptyList());
        assertFalse(jwtService.validateToken(token, wrongUserDetails));
    }

    @Test
    void validateToken_ShouldReturnFalseForMalformedToken() {
        String malformedToken = "invalid.token.string";
        assertThrows(MalformedJwtException.class, () -> {
            jwtService.validateToken(malformedToken, testUserDetails);
        });
    }

//    @Test
//    void validateToken_ShouldReturnFalseForTokenWithWrongSignature() throws NoSuchAlgorithmException {
//        JWTService anotherJwtService = new JWTService();
//        String tokenWithWrongSignature = anotherJwtService.generateToken(testUsername);
//
//        assertThrows(SignatureException.class, () -> {
//            jwtService.validateToken(tokenWithWrongSignature, testUserDetails);
//        });
//    }
}