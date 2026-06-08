package com.session21_mini_project;

import com.session21_mini_project.config.JwtTokenProvider;
import com.session21_mini_project.dto.LoginRequest;
import com.session21_mini_project.dto.LoginResponse;
import com.session21_mini_project.dto.TokenRefreshResponse;
import com.session21_mini_project.exception.BadRequestException;
import com.session21_mini_project.exception.UnauthorizedException;
import com.session21_mini_project.model.Role;
import com.session21_mini_project.model.User;
import com.session21_mini_project.repository.DataStore;
import com.session21_mini_project.repository.UserRepository;
import com.session21_mini_project.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @org.mockito.Spy
    private DataStore dataStore = new DataStore();

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        dataStore.init();
    }

    @Test
    public void testLogin_Success() {
        LoginRequest request = new LoginRequest();
        request.setUsername("patient1");
        request.setPassword("pat123");

        User user = User.builder()
                .id(4L)
                .username("patient1")
                .password("encoded_pat123")
                .role(Role.PATIENT)
                .active(true)
                .build();

        when(userRepository.findByUsername("patient1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pat123", "encoded_pat123")).thenReturn(true);
        when(tokenProvider.generateAccessToken("patient1", "PATIENT")).thenReturn("mockAccessToken");
        when(tokenProvider.generateRefreshToken("patient1")).thenReturn("mockRefreshToken");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mockAccessToken", response.getAccessToken());
        assertEquals("mockRefreshToken", response.getRefreshToken());
        assertEquals("patient1", response.getUsername());
    }

    @Test
    public void testLogin_Fail_WrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("patient1");
        request.setPassword("wrong");

        User user = User.builder()
                .id(4L)
                .username("patient1")
                .password("encoded_pat123")
                .role(Role.PATIENT)
                .active(true)
                .build();

        when(userRepository.findByUsername("patient1")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded_pat123")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    public void testRefreshToken_Success() {
        String refreshToken = "validRefreshToken";
        when(tokenProvider.validateToken(refreshToken)).thenReturn(true);
        when(tokenProvider.getUsernameFromToken(refreshToken)).thenReturn("patient1");
        
        User user = User.builder()
                .id(4L)
                .username("patient1")
                .role(Role.PATIENT)
                .active(true)
                .minTokenValidTimestamp(0L)
                .build();
                
        when(userRepository.findByUsername("patient1")).thenReturn(Optional.of(user));
        when(tokenProvider.getIssuedAtFromToken(refreshToken)).thenReturn(new Date());
        when(tokenProvider.generateAccessToken("patient1", "PATIENT")).thenReturn("newAccessToken");

        TokenRefreshResponse response = authService.refreshToken(refreshToken);

        assertNotNull(response);
        assertEquals("newAccessToken", response.getAccessToken());
        assertEquals(refreshToken, response.getRefreshToken());
    }

    @Test
    public void testRefreshToken_Fail_InvalidToken() {
        when(tokenProvider.validateToken(anyString())).thenReturn(false);
        assertThrows(UnauthorizedException.class, () -> authService.refreshToken("invalidToken"));
    }
}
