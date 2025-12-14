package com.chronoswork.controllers;

import com.chronoswork.dto.request.*;
import com.chronoswork.enums.UserRole;
import com.chronoswork.models.Company;
import com.chronoswork.models.Invitation;
import com.chronoswork.models.User;
import com.chronoswork.repositories.CompanyRepository;
import com.chronoswork.repositories.InvitationRepository;
import com.chronoswork.repositories.UserRepository;
import com.chronoswork.services.AuditService;
import com.chronoswork.services.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private InvitationRepository invitationRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private AuditService auditService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ManagerController managerController;

    private User testManager;
    private Company testCompany;
    private Invitation testInvitation;

    @BeforeEach
    void setUp() {
        testCompany = new Company();
        testCompany.setId(1L);
        testCompany.setName("Test Company");
        testCompany.setCnpj("12345678000190");

        testManager = new User();
        testManager.setId(1L);
        testManager.setName("Manager Name");
        testManager.setEmail("manager@example.com");
        testManager.setRole(UserRole.MANAGER);
        testManager.setCompanyId(1L);

        testInvitation = new Invitation();
        testInvitation.setId(1L);
        testInvitation.setCode("INV12345");
        testInvitation.setEmail("employee@example.com");
        testInvitation.setCompanyId(1L);
        testInvitation.setCreatedById(1L);
        testInvitation.setIsActive(true);
        testInvitation.setIsUsed(false);
    }

    @Test
    void testGetCompany_Success() {
        when(authentication.getPrincipal()).thenReturn(testManager);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(testCompany));

        ResponseEntity<?> response = managerController.getCompany(authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testUpdateCompany_Success() {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("name", "Updated Company Name");

        when(authentication.getPrincipal()).thenReturn(testManager);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(testCompany));
        when(companyRepository.save(any(Company.class))).thenReturn(testCompany);

        ResponseEntity<?> response = managerController.updateCompany(updateData, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(companyRepository, times(1)).save(any(Company.class));
    }

    @Test
    void testCreateInvitation_Success() {
        CreateInvitationRequest request = new CreateInvitationRequest();
        request.setEmail("newemployee@example.com");
        request.setName("New Employee");
        request.setPosition("Developer");
        request.setDepartment("IT");

        when(authentication.getPrincipal()).thenReturn(testManager);
        when(userRepository.existsByEmail("newemployee@example.com")).thenReturn(false);
        when(invitationRepository.findByEmailAndIsActiveAndIsUsed("newemployee@example.com", true, false))
                .thenReturn(Optional.empty());
        when(invitationRepository.save(any(Invitation.class))).thenReturn(testInvitation);

        ResponseEntity<?> response = managerController.createInvitation(request, authentication);

        assertEquals(201, response.getStatusCode().value());
        verify(invitationRepository, times(1)).save(any(Invitation.class));
        verify(emailService, times(1)).sendInvitationEmail(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testGetInvitations_Success() {
        when(authentication.getPrincipal()).thenReturn(testManager);
        when(invitationRepository.findByCompanyId(1L)).thenReturn(Arrays.asList(testInvitation));

        ResponseEntity<?> response = managerController.getInvitations(1, 10, null, authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testCancelInvitation_Success() {
        when(authentication.getPrincipal()).thenReturn(testManager);
        when(invitationRepository.findById(1L)).thenReturn(Optional.of(testInvitation));
        when(invitationRepository.save(any(Invitation.class))).thenReturn(testInvitation);

        ResponseEntity<?> response = managerController.cancelInvitation(1L, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(invitationRepository, times(1)).save(any(Invitation.class));
    }

    @Test
    void testGetEmployees_Success() {
        User employee = new User();
        employee.setId(2L);
        employee.setName("Employee Name");
        employee.setEmail("employee@example.com");
        employee.setRole(UserRole.EMPLOYEE);
        employee.setCompanyId(1L);
        employee.setIsApproved(true);

        when(authentication.getPrincipal()).thenReturn(testManager);
        when(userRepository.findByCompanyIdAndRole(1L, UserRole.EMPLOYEE))
                .thenReturn(Arrays.asList(employee));

        ResponseEntity<?> response = managerController.getEmployees(1, 10, null, null, authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testGetPendingApprovals_Success() {
        User pendingEmployee = new User();
        pendingEmployee.setId(2L);
        pendingEmployee.setName("Pending Employee");
        pendingEmployee.setEmail("pending@example.com");
        pendingEmployee.setRole(UserRole.EMPLOYEE);
        pendingEmployee.setCompanyId(1L);
        pendingEmployee.setIsApproved(false);

        when(authentication.getPrincipal()).thenReturn(testManager);
        when(userRepository.findByCompanyIdAndRoleAndIsApproved(1L, UserRole.EMPLOYEE, false))
                .thenReturn(Arrays.asList(pendingEmployee));

        ResponseEntity<?> response = managerController.getPendingApprovals(1, 10, authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testApproveEmployee_Success() {
        User employee = new User();
        employee.setId(2L);
        employee.setName("Employee Name");
        employee.setEmail("employee@example.com");
        employee.setRole(UserRole.EMPLOYEE);
        employee.setCompanyId(1L);
        employee.setIsApproved(false);
        employee.setIsActive(false);

        ApproveEmployeeRequest request = new ApproveEmployeeRequest();
        request.setUserId(2L);
        request.setApproved(true);
        request.setNotes("Approved");

        when(authentication.getPrincipal()).thenReturn(testManager);
        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(userRepository.save(any(User.class))).thenReturn(employee);

        ResponseEntity<?> response = managerController.approveEmployee(request, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(userRepository, times(1)).save(any(User.class));
        verify(emailService, times(1)).sendApprovalEmail(anyString(), anyString());
    }

    @Test
    void testApproveEmployee_Reject() {
        User employee = new User();
        employee.setId(2L);
        employee.setName("Employee Name");
        employee.setEmail("employee@example.com");
        employee.setRole(UserRole.EMPLOYEE);
        employee.setCompanyId(1L);
        employee.setIsApproved(false);

        ApproveEmployeeRequest request = new ApproveEmployeeRequest();
        request.setUserId(2L);
        request.setApproved(false);
        request.setNotes("Rejected");

        when(authentication.getPrincipal()).thenReturn(testManager);
        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(userRepository.save(any(User.class))).thenReturn(employee);

        ResponseEntity<?> response = managerController.approveEmployee(request, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(emailService, times(1)).sendRejectionEmail(anyString(), anyString(), anyString());
    }
}
