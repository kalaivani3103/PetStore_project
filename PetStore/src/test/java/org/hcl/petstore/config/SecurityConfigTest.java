package org.hcl.petstore.config;

import org.hcl.petstore.filter.JWTFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @InjectMocks
    private SecurityConfig securityConfig;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JWTFilter jwtFilter;

    @BeforeEach
    void setUp() {
        // No special setup needed for @InjectMocks and @Mock when using MockitoExtension
    }


    @Test
    void testPasswordEncoderBean() {
        // When
        PasswordEncoder passwordEncoder = securityConfig.passwordEncoder();

        // Then
        assertNotNull(passwordEncoder, "PasswordEncoder bean should not be null");
        assertTrue(passwordEncoder instanceof BCryptPasswordEncoder, "PasswordEncoder should be an instance of BCryptPasswordEncoder");
        String rawPassword = "mysecretpassword";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        assertNotNull(encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void testAuthenticationProviderBean() {
        // When
        AuthenticationProvider authenticationProvider = securityConfig.authenticationProvider();

        // Then
        assertNotNull(authenticationProvider, "AuthenticationProvider bean should not be null");
        assertTrue(authenticationProvider instanceof DaoAuthenticationProvider, "AuthenticationProvider should be an instance of DaoAuthenticationProvider");

        DaoAuthenticationProvider daoAuthenticationProvider = (DaoAuthenticationProvider) authenticationProvider;
    }

    @Test
    void testAuthenticationManagerBean() throws Exception {
        // Given
        AuthenticationConfiguration authenticationConfiguration = mock(AuthenticationConfiguration.class);
        AuthenticationManager expectedManager = mock(AuthenticationManager.class);
        when(authenticationConfiguration.getAuthenticationManager()).thenReturn(expectedManager);

        // When
        AuthenticationManager actualManager = securityConfig.authenticationManager(authenticationConfiguration);

        // Then
        assertNotNull(actualManager, "AuthenticationManager bean should not be null");
        assertEquals(expectedManager, actualManager, "AuthenticationManager should be retrieved from AuthenticationConfiguration");
    }

    @Test
    void testAuthenticationProviderBean_withNullUserDetailsService() {
        AuthenticationProvider authenticationProvider = securityConfig.authenticationProvider();
        assertNotNull(authenticationProvider);
    }

    // For AuthenticationManager:
    @Test
    void testAuthenticationManagerBean_authenticationConfigurationThrowsException() throws Exception {
        // Given
        AuthenticationConfiguration authenticationConfiguration = mock(AuthenticationConfiguration.class);
        when(authenticationConfiguration.getAuthenticationManager()).thenThrow(new Exception("Failed to get manager"));

        // When/Then
        Exception exception = assertThrows(Exception.class, () ->
                securityConfig.authenticationManager(authenticationConfiguration)
        );
        assertEquals("Failed to get manager", exception.getMessage());
    }

}