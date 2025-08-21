package org.hcl.petstore.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.hcl.petstore.service.JWTService;
import org.hcl.petstore.service.UserInfoUserDetailsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JWTFilterTest {

      @InjectMocks
      private JWTFilter jwtFilter;

      @Mock
      private JWTService jwtService;

      @Mock
       private ApplicationContext applicationContext;

       @Mock
       private UserInfoUserDetailsService userDetailsService;

       @Mock
       private HttpServletRequest request;

       @Mock
       private HttpServletResponse response;

       @Mock
       private FilterChain filterChain;

       @Mock
       private UserDetails userDetails;

       AutoCloseable closeable;

       @BeforeEach
       void setUp() {
             closeable = MockitoAnnotations.openMocks(this);
             jwtFilter.context = applicationContext;

             SecurityContextHolder.setContext(SecurityContextHolder.createEmptyContext());
       }

       @AfterEach
       void tearDown() throws Exception {
            SecurityContextHolder.clearContext();
            closeable.close();
       }

       @Test
       void testValidTokenAuthentication() throws ServletException, IOException {
             String token = "valid.token.here";
             String username = "testUser";

             when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
             when(jwtService.extractUserName(token)).thenReturn(username);
             when(applicationContext.getBean(UserInfoUserDetailsService.class)).thenReturn(userDetailsService);
             when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
             when(jwtService.validateToken(token, userDetails)).thenReturn(true);
             when(userDetails.getAuthorities()).thenReturn(null); // or mock roles if needed

             jwtFilter.doFilterInternal(request, response, filterChain);

             assertNotNull(SecurityContextHolder.getContext().getAuthentication());
             verify(filterChain).doFilter(request, response);
       }

       @Test
       void testInvalidTokenSkipsAuthentication() throws ServletException, IOException {
              String token = "invalid.token";
              String username = "testUser";

              when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
              when(jwtService.extractUserName(token)).thenReturn(username);
              when(applicationContext.getBean(UserInfoUserDetailsService.class)).thenReturn(userDetailsService);
              when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
              when(jwtService.validateToken(token, userDetails)).thenReturn(false);

              jwtFilter.doFilterInternal(request, response, filterChain);

              assertNull(SecurityContextHolder.getContext().getAuthentication());
              verify(filterChain).doFilter(request, response);
       }

       @Test
       void testNoAuthorizationHeader() throws ServletException, IOException {
           when(request.getHeader("Authorization")).thenReturn(null);

           jwtFilter.doFilterInternal(request, response, filterChain);

           assertNull(SecurityContextHolder.getContext().getAuthentication());
           verify(filterChain).doFilter(request, response);
       }
}
