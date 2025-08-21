package org.hcl.petstore.serviceTest;

import org.hcl.petstore.mapper.UserInfoUserDetailsMapper;
import org.hcl.petstore.model.UserInfo;
import org.hcl.petstore.repository.UserInfoRepository;
import org.hcl.petstore.service.UserInfoUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserInfoUserDetailsServiceTest {

    @Mock
    private UserInfoRepository userInfoRepository;

    @InjectMocks
    private UserInfoUserDetailsService userInfoUserDetailsService;

    private UserInfo testUserInfo;
    private String existingUsername = "testuser";
    private String nonExistentUsername = "nonexistentuser";

    @BeforeEach
    void setUp() {
        testUserInfo = new UserInfo();
        testUserInfo.setUserName(existingUsername);
        testUserInfo.setPassword("encodedPassword");
        testUserInfo.setRoles("ROLE_USER");
    }

    @Test
    void loadUserByUsername_ShouldReturnUserDetails_WhenUserExists() {
        when(userInfoRepository.findByUserName(existingUsername)).thenReturn(Optional.of(testUserInfo));
        UserDetails userDetails = userInfoUserDetailsService.loadUserByUsername(existingUsername);
        assertNotNull(userDetails);
        assertEquals(existingUsername, userDetails.getUsername());
        assertEquals(testUserInfo.getPassword(), userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));

        verify(userInfoRepository, times(1)).findByUserName(existingUsername);
    }

    @Test
    void loadUserByUsername_ShouldThrowUsernameNotFoundException_WhenUserDoesNotExist() {
        when(userInfoRepository.findByUserName(nonExistentUsername)).thenReturn(Optional.empty());

        UsernameNotFoundException thrown = assertThrows(UsernameNotFoundException.class, () -> {
            userInfoUserDetailsService.loadUserByUsername(nonExistentUsername);
        });

        assertEquals("User " + nonExistentUsername + "not Found", thrown.getMessage());

        verify(userInfoRepository, times(1)).findByUserName(nonExistentUsername);
    }

    @Test
    void loadUserByUsername_ShouldHandleNullUsernameGracefully() {
        when(userInfoRepository.findByUserName(null)).thenReturn(Optional.empty());

        UsernameNotFoundException thrown = assertThrows(UsernameNotFoundException.class, () -> {
            userInfoUserDetailsService.loadUserByUsername(null);
        });

        assertEquals("User nullnot Found", thrown.getMessage());
        verify(userInfoRepository, times(1)).findByUserName(null);
    }
}