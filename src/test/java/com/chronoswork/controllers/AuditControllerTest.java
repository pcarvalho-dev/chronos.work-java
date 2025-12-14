package com.chronoswork.controllers;

import com.chronoswork.models.AuditConfiguration;
import com.chronoswork.models.User;
import com.chronoswork.models.UserMovementHistory;
import com.chronoswork.repositories.UserMovementHistoryRepository;
import com.chronoswork.services.AuditService;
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
class AuditControllerTest {

    @Mock
    private UserMovementHistoryRepository historyRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuditController auditController;

    private User testUser;
    private AuditConfiguration testConfig;
    private UserMovementHistory testHistory;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setCompanyId(1L);

        testConfig = new AuditConfiguration();
        testConfig.setId(1L);
        testConfig.setCompanyId(1L);
        testConfig.setTrackedFields(Arrays.asList("salary", "position", "department"));
        testConfig.setRequireJustification(false);
        testConfig.setIsEnabled(true);

        testHistory = new UserMovementHistory();
        testHistory.setId(1L);
        testHistory.setUserId(1L);
        testHistory.setFieldName("salary");
        testHistory.setOldValue("1000");
        testHistory.setNewValue("2000");
        testHistory.setChangedById(1L);
        testHistory.setCompanyId(1L);
        testHistory.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testGetHistory_Success() {
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(historyRepository.findByFilters(eq(1L), any(), any(), any(), any()))
                .thenReturn(Arrays.asList(testHistory));
        when(auditService.getFieldDisplayName(anyString())).thenReturn("Salário");

        ResponseEntity<?> response = auditController.getHistory(
                null, null, null, null, null, 1, 10, authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testGetHistory_NoCompany() {
        testUser.setCompanyId(null);
        when(authentication.getPrincipal()).thenReturn(testUser);

        ResponseEntity<?> response = auditController.getHistory(
                null, null, null, null, null, 1, 10, authentication);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void testGetConfiguration_Success() {
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(auditService.getOrCreateAuditConfiguration(1L)).thenReturn(testConfig);

        ResponseEntity<?> response = auditController.getConfiguration(authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testUpdateConfiguration_Success() {
        Map<String, Object> requestData = new HashMap<>();
        requestData.put("trackedFields", Arrays.asList("salary", "position"));
        requestData.put("requireJustification", true);
        requestData.put("isEnabled", true);

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(auditService.getOrCreateAuditConfiguration(1L)).thenReturn(testConfig);

        ResponseEntity<?> response = auditController.updateConfiguration(requestData, authentication);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testGetAvailableFields_Success() {
        when(auditService.getFieldDisplayName(anyString())).thenReturn("Field Name");

        ResponseEntity<?> response = auditController.getAvailableFields();

        assertEquals(200, response.getStatusCode().value());
    }
}
