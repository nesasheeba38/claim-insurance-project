package com.insurance;

import com.insurance.dto.request.AuthDTOs.*;
import com.insurance.dto.response.AuthResponse;
import com.insurance.entity.User;
import com.insurance.enums.Role;
import com.insurance.exception.BusinessException;
import com.insurance.repository.UserRepository;
import com.insurance.repository.PolicyRepository;
import com.insurance.security.JwtTokenProvider;
import com.insurance.service.impl.AuthService;
import com.insurance.util.SecurityUtils;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtTokenProvider tokenProvider;
    @Mock SecurityUtils securityUtils;
    @Mock PolicyRepository policyRepository;

    @InjectMocks AuthService authService;

    @Test
    void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("test@mail.com");
        req.setPassword("pass123");
        req.setFirstName("John");
        req.setLastName("Doe");

        when(userRepository.existsByEmail("test@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("hashed");
        when(tokenProvider.generateToken(any(String.class))).thenReturn("access-token");
        when(tokenProvider.generateRefreshToken(any(String.class))).thenReturn("refresh-token");
        when(tokenProvider.getExpirationMs()).thenReturn(86400000L);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse response = authService.register(req);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsException() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("existing@mail.com");
        req.setPassword("pass123");
        req.setFirstName("A"); req.setLastName("B");

        when(userRepository.existsByEmail("existing@mail.com")).thenReturn(true);

        assertThrows(BusinessException.class, () -> authService.register(req));
    }

    @Test
    void login_success() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@mail.com");
        req.setPassword("pass123");

        Authentication mockAuth = mock(Authentication.class);
        User user = User.builder()
                .id(1L).email("test@mail.com").firstName("John").lastName("Doe")
                .role(Role.CUSTOMER).enabled(true).build();

        when(authenticationManager.authenticate(any())).thenReturn(mockAuth);
        when(userRepository.findByEmail("test@mail.com")).thenReturn(Optional.of(user));
        when(tokenProvider.generateToken(anyString())).thenReturn("token");
        when(tokenProvider.generateRefreshToken(anyString())).thenReturn("refresh");
        when(tokenProvider.getExpirationMs()).thenReturn(86400000L);
        when(userRepository.save(any())).thenReturn(user);

        AuthResponse response = authService.login(req);

        assertNotNull(response);
        assertEquals("token", response.getAccessToken());
    }
}
