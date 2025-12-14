package com.chronoswork.controllers;

import com.chronoswork.dto.request.*;
import com.chronoswork.dto.response.AuthResponse;
import com.chronoswork.dto.response.UserResponse;
import com.chronoswork.enums.UserRole;
import com.chronoswork.exceptions.BadRequestException;
import com.chronoswork.exceptions.UnauthorizedException;
import com.chronoswork.models.Company;
import com.chronoswork.models.Invitation;
import com.chronoswork.models.User;
import com.chronoswork.repositories.CompanyRepository;
import com.chronoswork.repositories.InvitationRepository;
import com.chronoswork.repositories.UserRepository;
import com.chronoswork.security.UserDetailsServiceImpl;
import com.chronoswork.services.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final InvitationRepository invitationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final CloudinaryService cloudinaryService;
    private final AuditService auditService;
    private final UserDetailsServiceImpl userDetailsService;
    
    public AuthController(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            InvitationRepository invitationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService,
            CloudinaryService cloudinaryService,
            AuditService auditService,
            UserDetailsServiceImpl userDetailsService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.invitationRepository = invitationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.cloudinaryService = cloudinaryService;
        this.auditService = auditService;
        this.userDetailsService = userDetailsService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Credenciais inválidas"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Credenciais inválidas");
        }
        
        if (!user.getIsActive()) {
            throw new UnauthorizedException("Conta desativada");
        }
        
        if (user.getRole() == UserRole.EMPLOYEE && !user.getIsApproved()) {
            throw new UnauthorizedException("Conta aguardando aprovação do gestor");
        }
        
        JwtService.TokenPair tokens = jwtService.generateTokens(user.getId(), user.getEmail());
        user.setRefreshToken(tokens.getRefreshToken());
        userRepository.save(user);
        
        return ResponseEntity.ok(new AuthResponse(
                "Logged in successfully",
                UserResponse.fromUser(user),
                tokens.getAccessToken(),
                tokens.getRefreshToken()
        ));
    }
    
    @PostMapping("/register-manager")
    @Transactional
    public ResponseEntity<?> registerManager(@Valid @RequestBody RegisterManagerRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email já está em uso");
        }
        
        if (companyRepository.existsByCnpj(request.getCompany().getCnpj())) {
            throw new BadRequestException("CNPJ já está em uso");
        }
        
        Company company = new Company();
        company.setName(request.getCompany().getName());
        company.setCnpj(request.getCompany().getCnpj());
        company.setCorporateName(request.getCompany().getCorporateName());
        company.setEmail(request.getCompany().getEmail());
        company.setPhone(request.getCompany().getPhone());
        company.setWebsite(request.getCompany().getWebsite());
        company.setAddress(request.getCompany().getAddress());
        company.setAddressNumber(request.getCompany().getAddressNumber());
        company.setAddressComplement(request.getCompany().getAddressComplement());
        company.setNeighborhood(request.getCompany().getNeighborhood());
        company.setCity(request.getCompany().getCity());
        company.setState(request.getCompany().getState());
        company.setZipCode(request.getCompany().getZipCode());
        company.setCountry(request.getCompany().getCountry());
        company.setDescription(request.getCompany().getDescription());
        company.setLogo(request.getCompany().getLogo());
        company = companyRepository.save(company);
        
        User manager = new User();
        manager.setName(request.getName());
        manager.setEmail(request.getEmail());
        manager.setPassword(passwordEncoder.encode(request.getPassword()));
        manager.setCpf(request.getCpf());
        manager.setRg(request.getRg());
        manager.setBirthDate(request.getBirthDate());
        manager.setGender(request.getGender());
        manager.setMaritalStatus(request.getMaritalStatus());
        manager.setPhone(request.getPhone());
        manager.setMobilePhone(request.getMobilePhone());
        manager.setRole(UserRole.MANAGER);
        manager.setCompanyId(company.getId());
        manager.setIsActive(true);
        manager.setIsApproved(true);
        manager = userRepository.save(manager);
        
        JwtService.TokenPair tokens = jwtService.generateTokens(manager.getId(), manager.getEmail());
        manager.setRefreshToken(tokens.getRefreshToken());
        userRepository.save(manager);
        
        emailService.sendWelcomeEmail(manager.getEmail(), manager.getName());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Gestor e empresa criados com sucesso");
        response.put("user", UserResponse.fromUser(manager));
        response.put("company", company);
        response.put("accessToken", tokens.getAccessToken());
        response.put("refreshToken", tokens.getRefreshToken());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/register-employee")
    @Transactional
    public ResponseEntity<?> registerEmployee(@Valid @RequestBody RegisterEmployeeRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Usuário com este email já existe");
        }
        
        Invitation invitation = invitationRepository.findByCode(request.getInvitationCode())
                .orElseThrow(() -> new BadRequestException("Código de convite inválido ou expirado"));
        
        if (!invitation.getIsActive() || invitation.getIsUsed()) {
            throw new BadRequestException("Código de convite inválido ou expirado");
        }
        
        if (invitation.getExpiresAt() != null && invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Código de convite expirado");
        }
        
        if (!invitation.getEmail().equals(request.getEmail())) {
            throw new BadRequestException("Email não corresponde ao convite");
        }
        
        User employee = new User();
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employee.setCpf(request.getCpf());
        employee.setRg(request.getRg());
        employee.setBirthDate(request.getBirthDate());
        employee.setGender(request.getGender());
        employee.setMaritalStatus(request.getMaritalStatus());
        employee.setPhone(request.getPhone());
        employee.setMobilePhone(request.getMobilePhone());
        employee.setAddress(request.getAddress());
        employee.setAddressNumber(request.getAddressNumber());
        employee.setAddressComplement(request.getAddressComplement());
        employee.setNeighborhood(request.getNeighborhood());
        employee.setCity(request.getCity());
        employee.setState(request.getState());
        employee.setZipCode(request.getZipCode());
        employee.setCountry(request.getCountry());
        employee.setEmployeeId(request.getEmployeeId());
        employee.setDepartment(request.getDepartment());
        employee.setPosition(request.getPosition());
        employee.setHireDate(request.getHireDate());
        employee.setWorkSchedule(request.getWorkSchedule());
        employee.setEmploymentType(request.getEmploymentType());
        employee.setDirectSupervisor(request.getDirectSupervisor());
        employee.setBankName(request.getBankName());
        employee.setBankAccount(request.getBankAccount());
        employee.setBankAgency(request.getBankAgency());
        employee.setBankAccountType(request.getBankAccountType());
        employee.setPix(request.getPix());
        employee.setEmergencyContactName(request.getEmergencyContactName());
        employee.setEmergencyContactPhone(request.getEmergencyContactPhone());
        employee.setEmergencyContactRelationship(request.getEmergencyContactRelationship());
        employee.setEducation(request.getEducation());
        employee.setNotes(request.getNotes());
        employee.setRole(UserRole.EMPLOYEE);
        employee.setCompanyId(invitation.getCompanyId());
        employee.setInvitationId(invitation.getId());
        employee.setInvitationCode(request.getInvitationCode());
        employee.setIsActive(false);
        employee.setIsApproved(false);
        employee = userRepository.save(employee);
        
        invitation.setIsUsed(true);
        invitation.setUsedAt(LocalDateTime.now());
        invitation.setUsedById(employee.getId());
        invitationRepository.save(invitation);
        
        emailService.sendRegistrationConfirmationEmail(employee.getEmail(), employee.getName());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Cadastro realizado com sucesso. Aguarde aprovação do gestor.");
        response.put("user", UserResponse.fromUser(employee));
        response.put("requiresApproval", true);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            io.jsonwebtoken.Claims claims = jwtService.verifyRefreshToken(request.getRefreshToken());
            Long userId = jwtService.getUserIdFromToken(claims);
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UnauthorizedException("Invalid or expired refresh token"));
            
            if (!user.getRefreshToken().equals(request.getRefreshToken())) {
                throw new UnauthorizedException("Invalid or expired refresh token");
            }
            
            if (!user.getIsActive()) {
                throw new UnauthorizedException("Conta desativada");
            }
            
            if (user.getRole() == UserRole.EMPLOYEE && !user.getIsApproved()) {
                throw new UnauthorizedException("Conta aguardando aprovação do gestor");
            }
            
            JwtService.TokenPair tokens = jwtService.generateTokens(user.getId(), user.getEmail());
            user.setRefreshToken(tokens.getRefreshToken());
            userRepository.save(user);
            
            Map<String, String> response = new HashMap<>();
            response.put("accessToken", tokens.getAccessToken());
            response.put("refreshToken", tokens.getRefreshToken());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        user.setRefreshToken(null);
        userRepository.save(user);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Map<String, Object> response = new HashMap<>();
        response.put("user", UserResponse.fromUser(user));
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/profile")
    @Transactional
    public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileRequest request, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        User currentUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new BadRequestException("Usuário não encontrado"));
        
        if (request.getEmail() != null && !request.getEmail().equals(currentUser.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email já está em uso");
            }
            currentUser.setEmail(request.getEmail());
        }
        
        // Update other fields
        if (request.getName() != null) currentUser.setName(request.getName());
        if (request.getCpf() != null) currentUser.setCpf(request.getCpf());
        // ... update other fields similarly
        
        Map<String, Object> updateData = new HashMap<>();
        if (request.getName() != null) updateData.put("name", request.getName());
        // ... add other changed fields
        
        if (!updateData.isEmpty() && currentUser.getCompanyId() != null) {
            auditService.trackUserChanges(
                    currentUser.getId(),
                    currentUser,
                    updateData,
                    currentUser.getId(),
                    null, // IP address would come from request
                    null, // User agent would come from request
                    request.getJustification()
            );
        }
        
        userRepository.save(currentUser);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Perfil atualizado com sucesso");
        response.put("user", UserResponse.fromUser(currentUser));
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/profile-photo")
    public ResponseEntity<?> getProfilePhoto(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Map<String, Object> response = new HashMap<>();
        if (user.getProfilePhoto() == null) {
            response.put("message", "Foto de perfil não encontrada");
            response.put("profilePhoto", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        response.put("profilePhoto", user.getProfilePhoto());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/upload-photo")
    public ResponseEntity<?> uploadPhoto(@RequestParam("file") MultipartFile file, Authentication authentication) {
        try {
            User user = (User) authentication.getPrincipal();
            String photoUrl = cloudinaryService.uploadProfilePhoto(file);
            user.setProfilePhoto(photoUrl);
            userRepository.save(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Foto de perfil atualizada com sucesso");
            response.put("profilePhoto", photoUrl);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new BadRequestException("Erro ao fazer upload da foto");
        }
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        
        if (user != null) {
            String resetToken = UUID.randomUUID().toString();
            user.setResetPasswordToken(resetToken);
            user.setResetPasswordExpires(LocalDateTime.now().plusHours(1));
            userRepository.save(user);
            
            emailService.sendPasswordResetEmail(user.getEmail(), user.getName(), resetToken);
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Se o email existir, um link de recuperação será enviado");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        User user = userRepository.findByResetPasswordToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Token inválido ou expirado"));
        
        if (user.getResetPasswordExpires() == null || user.getResetPasswordExpires().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Token inválido ou expirado");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpires(null);
        userRepository.save(user);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Senha redefinida com sucesso");
        return ResponseEntity.ok(response);
    }
}
