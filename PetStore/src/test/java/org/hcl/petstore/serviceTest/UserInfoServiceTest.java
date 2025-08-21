package org.hcl.petstore.serviceTest;

import org.hcl.petstore.dto.UserInfoDto;
import org.hcl.petstore.mapper.UserInfoMapper;
import org.hcl.petstore.model.UserInfo;
import org.hcl.petstore.repository.UserInfoRepository;
import org.hcl.petstore.service.JWTService;
import org.hcl.petstore.service.UserInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserInfoServiceTest {

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTService jwtService;

    @InjectMocks
    private UserInfoService userInfoService;

    private UserInfoDto testUserInfoDto;
    private UserInfo testUserInfoEntity;
    private final String rawPassword = "password123";
    private String encodedPassword = "encodedPassword123";
    private String testUsername = "testuser";
    private String testToken = "mocked_jwt_token";

    @BeforeEach
    void setUp() {
        testUserInfoDto = new UserInfoDto(testUsername, rawPassword, "ROLE_USER");

        testUserInfoEntity = new UserInfo();
        testUserInfoEntity.setUserName(testUsername);
        testUserInfoEntity.setPassword(rawPassword); // Will be encoded by service
        testUserInfoEntity.setRoles("ROLE_USER");
    }

    @Test
    void createuser_ShouldEncodePasswordAndSaveUser() {
        try (MockedStatic<UserInfoMapper> mockedMapper = mockStatic(UserInfoMapper.class)) {
            mockedMapper.when(() -> UserInfoMapper.toEntity(any(UserInfoDto.class))).thenReturn(testUserInfoEntity);
            mockedMapper.when(() -> UserInfoMapper.toDto(any(UserInfo.class))).thenReturn(testUserInfoDto);

            when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

            when(userInfoRepository.save(any(UserInfo.class))).thenReturn(testUserInfoEntity);

            UserInfoDto result = userInfoService.createuser(testUserInfoDto);

            assertNotNull(result);
            assertEquals(testUsername, result.userName());
            assertEquals(encodedPassword, testUserInfoEntity.getPassword());

            verify(passwordEncoder, times(1)).encode(rawPassword);
            verify(userInfoRepository, times(1)).save(testUserInfoEntity);
            mockedMapper.verify(() -> UserInfoMapper.toEntity(testUserInfoDto), times(1));
            mockedMapper.verify(() -> UserInfoMapper.toDto(testUserInfoEntity), times(1));
        }
    }

    @Test
    void getUserInfo_ShouldReturnToken_WhenAuthenticationSuccessful() {
        Authentication authenticatedToken = mock(Authentication.class);
        when(authenticatedToken.isAuthenticated()).thenReturn(true);
        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authenticatedToken);
        when(jwtService.generateToken(testUsername)).thenReturn(testToken);

        String result = userInfoService.getUserInfo(testUserInfoDto);
        assertNotNull(result);
        assertEquals(testToken, result);

        verify(authenticationManager, times(1)).authenticate(
                new UsernamePasswordAuthenticationToken(testUsername, rawPassword));
        verify(jwtService, times(1)).generateToken(testUsername);
    }

    @Test
    void getUserInfo_ShouldReturnFailure_WhenAuthenticationFails() {
        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid Credentials"));
        String result = userInfoService.getUserInfo(testUserInfoDto);
        assertNotNull(result);
        assertEquals("Failed to create a Jwt token.", result);
        verify(authenticationManager, times(1)).authenticate(
                new UsernamePasswordAuthenticationToken(testUsername, rawPassword));
        verify(jwtService, never()).generateToken(anyString()); // JWT service should not be called
    }

    @Test
    void getUserInfo_ShouldReturnFailure_WhenAuthenticationReturnsUnauthenticated() {
        Authentication unauthenticatedToken = mock(Authentication.class);
        when(unauthenticatedToken.isAuthenticated()).thenReturn(false); // Simulate unauthenticated state
        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(unauthenticatedToken);
        String result = userInfoService.getUserInfo(testUserInfoDto);

        assertNotNull(result);
        assertEquals("Failed to create a Jwt token.", result);
        verify(authenticationManager, times(1)).authenticate(
                new UsernamePasswordAuthenticationToken(testUsername, rawPassword));
        verify(jwtService, never()).generateToken(anyString()); // JWT service should not be called
    }
}