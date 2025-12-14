package com.chronoswork.controllers;

import com.chronoswork.dto.request.*;
import com.chronoswork.enums.UserRole;
import com.chronoswork.exceptions.BadRequestException;
import com.chronoswork.exceptions.ResourceNotFoundException;
import com.chronoswork.models.Company;
import com.chronoswork.models.Invitation;
import com.chronoswork.models.User;
import com.chronoswork.repositories.CompanyRepository;
import com.chronoswork.repositories.InvitationRepository;
import com.chronoswork.repositories.UserRepository;
import com.chronoswork.services.AuditService;
import com.chronoswork.services.EmailService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/manager")
public class ManagerController {
    
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final InvitationRepository invitationRepository;
    private final EmailService emailService;
    private final AuditService auditService;
    
    public ManagerController(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            InvitationRepository invitationRepository,
            EmailService emailService,
            AuditService auditService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.invitationRepository = invitationRepository;
        this.emailService = emailService;
        this.auditService = auditService;
    }
    
    @GetMapping("/company")
    public ResponseEntity<?> getCompany(Authentication authentication) {
        User manager = (User) authentication.getPrincipal();
        Company company = companyRepository.findById(manager.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada"));
        
        Map<String, Object> response = new HashMap<>();
        response.put("company", company);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/company")
    @Transactional
    public ResponseEntity<?> updateCompany(@RequestBody Map<String, Object> updateData, Authentication authentication) {
        User manager = (User) authentication.getPrincipal();
        Company company = companyRepository.findById(manager.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada"));
        
        if (updateData.containsKey("cnpj") && !updateData.get("cnpj").equals(company.getCnpj())) {
            if (companyRepository.existsByCnpj((String) updateData.get("cnpj"))) {
                throw new BadRequestException("CNPJ já está em uso");
            }
        }
        
        // Update fields
        if (updateData.containsKey("name")) company.setName((String) updateData.get("name"));
        if (updateData.containsKey("corporateName")) company.setCorporateName((String) updateData.get("corporateName"));
        // ... update other fields similarly
        
        company = companyRepository.save(company);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Empresa atualizada com sucesso");
        response.put("company", company);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/invitations")
    @Transactional
    public ResponseEntity<?> createInvitation(@Valid @RequestBody CreateInvitationRequest request, Authentication authentication) {
        User manager = (User) authentication.getPrincipal();
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Usuário com este email já existe");
        }
        
        if (invitationRepository.findByEmailAndIsActiveAndIsUsed(request.getEmail(), true, false).isPresent()) {
            throw new BadRequestException("Convite já existe para este email");
        }
        
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        
        Invitation invitation = new Invitation();
        invitation.setCode(code);
        invitation.setEmail(request.getEmail());
        invitation.setName(request.getName());
        invitation.setPosition(request.getPosition());
        invitation.setDepartment(request.getDepartment());
        invitation.setCompanyId(manager.getCompanyId());
        invitation.setCreatedById(manager.getId());
        invitation.setExpiresAt(request.getExpiresAt() != null ? request.getExpiresAt() : LocalDateTime.now().plusDays(7));
        
        invitation = invitationRepository.save(invitation);
        
        emailService.sendInvitationEmail(request.getEmail(), request.getName() != null ? request.getName() : "Funcionário", code, manager.getName());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Convite criado com sucesso");
        response.put("invitation", invitation);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/invitations")
    public ResponseEntity<?> getInvitations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String status,
            Authentication authentication) {
        
        User manager = (User) authentication.getPrincipal();
        List<Invitation> invitations = invitationRepository.findByCompanyId(manager.getCompanyId());
        
        // Filter by status
        if (status != null) {
            if ("used".equals(status)) {
                invitations = invitations.stream().filter(i -> i.getIsUsed()).collect(Collectors.toList());
            } else if ("active".equals(status)) {
                invitations = invitations.stream().filter(i -> !i.getIsUsed() && i.getIsActive()).collect(Collectors.toList());
            }
        }
        
        // Pagination
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, invitations.size());
        List<Invitation> paginatedInvitations = invitations.subList(start, end);
        
        Map<String, Object> response = new HashMap<>();
        response.put("invitations", paginatedInvitations);
        Map<String, Object> pagination = new HashMap<>();
        pagination.put("page", page);
        pagination.put("limit", limit);
        pagination.put("total", invitations.size());
        pagination.put("pages", (int) Math.ceil((double) invitations.size() / limit));
        response.put("pagination", pagination);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/invitations/{id}")
    @Transactional
    public ResponseEntity<?> cancelInvitation(@PathVariable Long id, Authentication authentication) {
        User manager = (User) authentication.getPrincipal();
        Invitation invitation = invitationRepository.findById(id)
                .filter(i -> i.getCompanyId().equals(manager.getCompanyId()))
                .orElseThrow(() -> new ResourceNotFoundException("Convite não encontrado"));
        
        if (invitation.getIsUsed()) {
            throw new BadRequestException("Convite já foi utilizado");
        }
        
        invitation.setIsActive(false);
        invitationRepository.save(invitation);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Convite cancelado com sucesso");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/employees")
    public ResponseEntity<?> getEmployees(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            Authentication authentication) {
        
        User manager = (User) authentication.getPrincipal();
        List<User> employees = userRepository.findByCompanyIdAndRole(manager.getCompanyId(), UserRole.EMPLOYEE);
        
        // Filter by status
        if (status != null) {
            if ("approved".equals(status)) {
                employees = employees.stream().filter(e -> e.getIsApproved()).collect(Collectors.toList());
            } else if ("pending".equals(status)) {
                employees = employees.stream().filter(e -> !e.getIsApproved()).collect(Collectors.toList());
            }
        }
        
        // Search
        if (search != null) {
            String searchLower = search.toLowerCase();
            employees = employees.stream()
                    .filter(e -> e.getName().toLowerCase().contains(searchLower) || 
                                e.getEmail().toLowerCase().contains(searchLower))
                    .collect(Collectors.toList());
        }
        
        // Pagination
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, employees.size());
        List<User> paginatedEmployees = employees.subList(start, end);
        
        Map<String, Object> response = new HashMap<>();
        response.put("employees", paginatedEmployees.stream()
                .map(e -> {
                    Map<String, Object> emp = new HashMap<>();
                    emp.put("id", e.getId());
                    emp.put("name", e.getName());
                    emp.put("email", e.getEmail());
                    emp.put("isApproved", e.getIsApproved());
                    emp.put("isActive", e.getIsActive());
                    return emp;
                })
                .collect(Collectors.toList()));
        Map<String, Object> pagination = new HashMap<>();
        pagination.put("page", page);
        pagination.put("limit", limit);
        pagination.put("total", employees.size());
        pagination.put("pages", (int) Math.ceil((double) employees.size() / limit));
        response.put("pagination", pagination);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/employees/pending")
    public ResponseEntity<?> getPendingApprovals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        
        User manager = (User) authentication.getPrincipal();
        List<User> pendingEmployees = userRepository.findByCompanyIdAndRoleAndIsApproved(
                manager.getCompanyId(), UserRole.EMPLOYEE, false);
        
        // Pagination
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, pendingEmployees.size());
        List<User> paginatedEmployees = pendingEmployees.subList(start, end);
        
        Map<String, Object> response = new HashMap<>();
        response.put("employees", paginatedEmployees);
        Map<String, Object> pagination = new HashMap<>();
        pagination.put("page", page);
        pagination.put("limit", limit);
        pagination.put("total", pendingEmployees.size());
        pagination.put("pages", (int) Math.ceil((double) pendingEmployees.size() / limit));
        response.put("pagination", pagination);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/employees/approve")
    @Transactional
    public ResponseEntity<?> approveEmployee(@Valid @RequestBody ApproveEmployeeRequest request, Authentication authentication) {
        User manager = (User) authentication.getPrincipal();
        User employee = userRepository.findById(request.getUserId())
                .filter(e -> e.getCompanyId().equals(manager.getCompanyId()) && e.getRole() == UserRole.EMPLOYEE)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado"));
        
        User oldEmployee = new User();
        oldEmployee.setIsApproved(employee.getIsApproved());
        oldEmployee.setIsActive(employee.getIsActive());
        
        employee.setIsApproved(request.getApproved());
        employee.setIsActive(request.getApproved());
        if (request.getNotes() != null) {
            employee.setNotes(request.getNotes());
        }
        
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("isApproved", request.getApproved());
        updateData.put("isActive", request.getApproved());
        
        if (employee.getCompanyId() != null) {
            auditService.trackUserChanges(
                    employee.getId(),
                    employee,
                    updateData,
                    manager.getId(),
                    null,
                    null,
                    request.getApproved() ? "Aprovação de cadastro" : "Rejeição de cadastro"
            );
        }
        
        employee = userRepository.save(employee);
        
        if (request.getApproved()) {
            emailService.sendApprovalEmail(employee.getEmail(), employee.getName());
        } else {
            emailService.sendRejectionEmail(employee.getEmail(), employee.getName(), request.getNotes());
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", request.getApproved() ? "Funcionário aprovado com sucesso" : "Funcionário rejeitado");
        Map<String, Object> emp = new HashMap<>();
        emp.put("id", employee.getId());
        emp.put("name", employee.getName());
        emp.put("email", employee.getEmail());
        emp.put("isApproved", employee.getIsApproved());
        emp.put("isActive", employee.getIsActive());
        response.put("employee", emp);
        
        return ResponseEntity.ok(response);
    }
}
