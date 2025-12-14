package com.chronoswork.controllers;

import com.chronoswork.dto.request.*;
import com.chronoswork.dto.response.UserResponse;
import com.chronoswork.enums.UserRole;
import com.chronoswork.models.Company;
import com.chronoswork.models.Invitation;
import com.chronoswork.models.User;
import com.chronoswork.repositories.CompanyRepository;
import com.chronoswork.repositories.InvitationRepository;
import com.chronoswork.repositories.UserRepository;
import com.chronoswork.security.UserDetailsServiceImpl;
import com.chronoswork.services.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private InvitationRepository invitationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private EmailService emailService;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private AuditService auditService;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private User testUser;
    private Company testCompany;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();

        testCompany = new Company();
        testCompany.setId(1L);
        testCompany.setName("Test Company");
        testCompany.setCnpj("12345678000190");

        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setRole(UserRole.EMPLOYEE);
        testUser.setIsActive(true);
        testUser.setIsApproved(true);
        testUser.setCompanyId(1L);
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtService.generateTokens(anyLong(), anyString())).thenReturn(
                new JwtService.TokenPair("accessToken", "refreshToken")
        );

        ResponseEntity<?> response = authController.login(request);

        assertEquals(200, response.getStatusCode().value());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testLogin_InvalidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("wrongPassword");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(Exception.class, () -> authController.login(request));
    }

    @Test
    void testLogin_UserNotFound() {
        LoginRequest request = new LoginRequest();
        request.setEmail("notfound@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> authController.login(request));
    }

    @Test
    void testRegisterManager_Success() {
        RegisterManagerRequest request = new RegisterManagerRequest();
        request.setName("Manager Name");
        request.setEmail("manager@example.com");
        request.setPassword("password123");

        RegisterManagerRequest.CompanyRequest companyRequest = new RegisterManagerRequest.CompanyRequest();
        companyRequest.setName("New Company");
        companyRequest.setCnpj("98765432000100");
        request.setCompany(companyRequest);

        when(userRepository.existsByEmail("manager@example.com")).thenReturn(false);
        when(companyRepository.existsByCnpj("98765432000100")).thenReturn(false);
        when(companyRepository.save(any(Company.class))).thenReturn(testCompany);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateTokens(anyLong(), anyString())).thenReturn(
                new JwtService.TokenPair("accessToken", "refreshToken")
        );

        ResponseEntity<?> response = authController.registerManager(request);

        assertEquals(201, response.getStatusCode().value());
        verify(companyRepository, times(1)).save(any(Company.class));
        verify(userRepository, times(2)).save(any(User.class));
        verify(emailService, times(1)).sendWelcomeEmail(anyString(), anyString());
    }

    @Test
    void testRegisterEmployee_Success() {
        RegisterEmployeeRequest request = new RegisterEmployeeRequest();
        request.setInvitationCode("INV12345");
        request.setName("Employee Name");
        request.setEmail("employee@example.com");
        request.setPassword("password123");

        Invitation invitation = new Invitation();
        invitation.setId(1L);
        invitation.setCode("INV12345");
        invitation.setEmail("employee@example.com");
        invitation.setCompanyId(1L);
        invitation.setIsActive(true);
        invitation.setIsUsed(false);
        invitation.setExpiresAt(LocalDateTime.now().plusDays(7));

        when(userRepository.existsByEmail("employee@example.com")).thenReturn(false);
        when(invitationRepository.findByCode("INV12345")).thenReturn(Optional.of(invitation));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(invitationRepository.save(any(Invitation.class))).thenReturn(invitation);

        ResponseEntity<?> response = authController.registerEmployee(request);

        assertEquals(201, response.getStatusCode().value());
        verify(userRepository, times(1)).save(any(User.class));
        verify(invitationRepository, times(1)).save(any(Invitation.class));
        verify(emailService, times(1)).sendRegistrationConfirmationEmail(anyString(), anyString());
    }

    @Test
    void testRefreshToken_Success() {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("validRefreshToken");

        io.jsonwebtoken.Claims claims = mock(io.jsonwebtoken.Claims.class);

        when(jwtService.verifyRefreshToken("validRefreshToken")).thenReturn(claims);
        when(jwtService.getUserIdFromToken(claims)).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(jwtService.generateTokens(anyLong(), anyString())).thenReturn(
                new JwtService.TokenPair("newAccessToken", "newRefreshToken")
        );

        testUser.setRefreshToken("validRefreshToken");

        ResponseEntity<?> response = authController.refreshToken(request);

        assertEquals(200, response.getStatusCode().value());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testLogout_Success() {
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        ResponseEntity<?> response = authController.logout(authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testGetProfile_Success() {
        when(authentication.getPrincipal()).thenReturn(testUser);

        ResponseEntity<?> response = authController.getProfile(authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testUploadPhoto_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, "test image".getBytes()
        );

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(cloudinaryService.uploadProfilePhoto(any())).thenReturn("https://cloudinary.com/photo.jpg");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        ResponseEntity<?> response = authController.uploadPhoto(file, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(cloudinaryService, times(1)).uploadProfilePhoto(any());
    }

    @Test
    void testForgotPassword_Success() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        ResponseEntity<?> response = authController.forgotPassword(request);

        assertEquals(200, response.getStatusCode().value());
        verify(emailService, times(1)).sendPasswordResetEmail(anyString(), anyString(), anyString());
    }

    @Test
    void testResetPassword_Success() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("validToken");
        request.setNewPassword("newPassword123");

        testUser.setResetPasswordToken("validToken");
        testUser.setResetPasswordExpires(LocalDateTime.now().plusHours(1));

        when(userRepository.findByResetPasswordToken("validToken")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("newPassword123")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        ResponseEntity<?> response = authController.resetPassword(request);

        assertEquals(200, response.getStatusCode().value());
        verify(userRepository, times(1)).save(any(User.class));
    }
}
