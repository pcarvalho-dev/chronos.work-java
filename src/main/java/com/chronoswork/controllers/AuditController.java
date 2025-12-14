package com.chronoswork.controllers;

import com.chronoswork.models.AuditConfiguration;
import com.chronoswork.models.User;
import com.chronoswork.models.UserMovementHistory;
import com.chronoswork.repositories.UserMovementHistoryRepository;
import com.chronoswork.services.AuditService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/audit")
public class AuditController {
    
    private final UserMovementHistoryRepository historyRepository;
    private final AuditService auditService;
    
    public AuditController(
            UserMovementHistoryRepository historyRepository,
            AuditService auditService) {
        this.historyRepository = historyRepository;
        this.auditService = auditService;
    }
    
    @GetMapping("/history")
    public ResponseEntity<?> getHistory(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String fieldName,
            @RequestParam(required = false) Long changedById,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        
        User currentUser = (User) authentication.getPrincipal();
        
        if (currentUser.getCompanyId() == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Usuário não possui empresa associada");
            return ResponseEntity.badRequest().body(error);
        }
        
        List<UserMovementHistory> histories = historyRepository.findByFilters(
                currentUser.getCompanyId(), userId, fieldName, dateFrom, dateTo);
        
        // Pagination
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, histories.size());
        List<UserMovementHistory> paginatedHistories = histories.subList(start, end);
        
        List<Map<String, Object>> formattedResults = paginatedHistories.stream().map(history -> {
            Map<String, Object> result = new HashMap<>();
            result.put("id", history.getId());
            result.put("userId", history.getUserId());
            result.put("fieldName", history.getFieldName());
            result.put("fieldDisplayName", auditService.getFieldDisplayName(history.getFieldName()));
            result.put("oldValue", history.getOldValue());
            result.put("newValue", history.getNewValue());
            result.put("diff", history.getDiff());
            result.put("changedById", history.getChangedById());
            result.put("justification", history.getJustification());
            result.put("ipAddress", history.getIpAddress());
            result.put("createdAt", history.getCreatedAt());
            return result;
        }).collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", formattedResults);
        Map<String, Object> pagination = new HashMap<>();
        pagination.put("page", page);
        pagination.put("limit", limit);
        pagination.put("total", histories.size());
        pagination.put("pages", (int) Math.ceil((double) histories.size() / limit));
        response.put("pagination", pagination);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/configuration")
    public ResponseEntity<?> getConfiguration(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        
        if (currentUser.getCompanyId() == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Usuário não possui empresa associada");
            return ResponseEntity.badRequest().body(error);
        }
        
        AuditConfiguration config = auditService.getOrCreateAuditConfiguration(currentUser.getCompanyId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("trackedFields", config.getTrackedFields());
        response.put("requireJustification", config.getRequireJustification());
        response.put("isEnabled", config.getIsEnabled());
        response.put("updatedAt", config.getUpdatedAt());
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/configuration")
    @Transactional
    public ResponseEntity<?> updateConfiguration(
            @RequestBody Map<String, Object> requestData,
            Authentication authentication) {
        
        User currentUser = (User) authentication.getPrincipal();
        
        if (currentUser.getCompanyId() == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Usuário não possui empresa associada");
            return ResponseEntity.badRequest().body(error);
        }
        
        AuditConfiguration config = auditService.getOrCreateAuditConfiguration(currentUser.getCompanyId());
        
        if (requestData.containsKey("trackedFields")) {
            @SuppressWarnings("unchecked")
            List<String> trackedFields = (List<String>) requestData.get("trackedFields");
            config.setTrackedFields(trackedFields);
        }
        
        if (requestData.containsKey("requireJustification")) {
            config.setRequireJustification((Boolean) requestData.get("requireJustification"));
        }
        
        if (requestData.containsKey("isEnabled")) {
            config.setIsEnabled((Boolean) requestData.get("isEnabled"));
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Configuração de auditoria atualizada com sucesso");
        Map<String, Object> data = new HashMap<>();
        data.put("trackedFields", config.getTrackedFields());
        data.put("requireJustification", config.getRequireJustification());
        data.put("isEnabled", config.getIsEnabled());
        data.put("updatedAt", config.getUpdatedAt());
        response.put("data", data);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/available-fields")
    public ResponseEntity<?> getAvailableFields() {
        List<String> allFields = Arrays.asList(
                "name", "email", "cpf", "rg", "birthDate", "gender", "maritalStatus",
                "phone", "mobilePhone", "address", "addressNumber", "addressComplement",
                "neighborhood", "city", "state", "zipCode", "country", "employeeId",
                "department", "position", "hireDate", "salary", "workSchedule",
                "employmentType", "directSupervisor", "bankName", "bankAccount",
                "bankAgency", "bankAccountType", "pix", "emergencyContactName",
                "emergencyContactPhone", "emergencyContactRelationship", "education",
                "notes", "isActive", "isApproved", "role", "profilePhoto"
        );
        
        List<Map<String, String>> fields = allFields.stream().map(field -> {
            Map<String, String> fieldMap = new HashMap<>();
            fieldMap.put("value", field);
            fieldMap.put("label", auditService.getFieldDisplayName(field));
            return fieldMap;
        }).collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", fields);
        return ResponseEntity.ok(response);
    }
}
