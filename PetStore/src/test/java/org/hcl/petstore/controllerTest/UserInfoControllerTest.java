package org.hcl.petstore.controllerTest;

import org.hcl.petstore.controller.UserInfoController;
import org.hcl.petstore.dto.UserInfoDto;
import org.hcl.petstore.service.UserInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserInfoControllerTest {

    @InjectMocks
    private UserInfoController userInfoController;

    @Mock
    private UserInfoService userInfoService;

    private UserInfoDto userInfoDto;
    private UserInfoDto createdUserInfoDto;

    @BeforeEach
    void setUp() {
        userInfoDto = new UserInfoDto("testUser", "password123", "ROLE_USER");
        createdUserInfoDto = new UserInfoDto("testUser", null, "ROLE_USER");
    }

    @Test
    void testCreateUserInfo_Success() {
        when(userInfoService.createuser(any(UserInfoDto.class))).thenReturn(createdUserInfoDto);

        ResponseEntity<String> response = userInfoController.createUserInfo(userInfoDto);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("User " + createdUserInfoDto.userName() + " is created successfully", response.getBody());
    }

    @Test
    void testCreateUserInfo_ServiceReturnsNull() {
        when(userInfoService.createuser(any(UserInfoDto.class))).thenReturn(null);

        ResponseEntity<String> response = userInfoController.createUserInfo(userInfoDto);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("User creation failed: service returned null", response.getBody());
    }

    @Test
    void testCreateUserInfo_ServiceThrowsException() {
        when(userInfoService.createuser(any(UserInfoDto.class))).thenThrow(new RuntimeException("User creation failed"));

        RuntimeException thrown = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
            userInfoController.createUserInfo(userInfoDto);
        });

        assertEquals("User creation failed", thrown.getMessage());
    }

    @Test
    void testGetUserInfo_LoginSuccess() {
        String token = "mockJwtToken";
        when(userInfoService.getUserInfo(any(UserInfoDto.class))).thenReturn(token);

        ResponseEntity<String> response = userInfoController.getUserInfo(userInfoDto);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(token, response.getBody());
    }

    @Test
    void testGetUserInfo_LoginFailure() {
        String errorMessage = "Invalid credentials";
        when(userInfoService.getUserInfo(any(UserInfoDto.class))).thenReturn(errorMessage);

        ResponseEntity<String> response = userInfoController.getUserInfo(userInfoDto);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(errorMessage, response.getBody());
    }

    @Test
    void testGetUserInfo_ServiceThrowsException() {
        when(userInfoService.getUserInfo(any(UserInfoDto.class))).thenThrow(new RuntimeException("Authentication service error"));

        RuntimeException thrown = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
            userInfoController.getUserInfo(userInfoDto);
        });

        assertEquals("Authentication service error", thrown.getMessage());
    }

    @Test
    void testCreateUserInfo_EmptyUserName() {
        UserInfoDto emptyUserInfoDto = new UserInfoDto("", "password123", "ROLE_USER");
        when(userInfoService.createuser(any(UserInfoDto.class))).thenReturn(new UserInfoDto("", null, "ROLE_USER"));

        ResponseEntity<String> response = userInfoController.createUserInfo(emptyUserInfoDto);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("User  is created successfully", response.getBody());
    }

    @Test
    void testGetUserInfo_EmptyUserName() {
        UserInfoDto emptyUserInfoDto = new UserInfoDto("", "password123", "ROLE_USER");
        when(userInfoService.getUserInfo(any(UserInfoDto.class))).thenReturn("Invalid username");

        ResponseEntity<String> response = userInfoController.getUserInfo(emptyUserInfoDto);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Invalid username", response.getBody());
    }
}