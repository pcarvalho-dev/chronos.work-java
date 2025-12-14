package com.chronoswork.services;

import com.chronoswork.models.AuditConfiguration;
import com.chronoswork.models.User;
import com.chronoswork.models.UserMovementHistory;
import com.chronoswork.repositories.AuditConfigurationRepository;
import com.chronoswork.repositories.UserMovementHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AuditService {
    
    private static final List<String> EXCLUDED_FIELDS = Arrays.asList(
            "password", "refreshToken", "resetPasswordToken", 
            "resetPasswordExpires", "updatedAt"
    );
    
    private static final List<String> DEFAULT_TRACKED_FIELDS = Arrays.asList(
            "salary", "position", "department", "isActive", "isApproved",
            "role", "hireDate", "employmentType", "workSchedule"
    );
    
    private final AuditConfigurationRepository auditConfigRepository;
    private final UserMovementHistoryRepository historyRepository;
    
    public AuditService(
            AuditConfigurationRepository auditConfigRepository,
            UserMovementHistoryRepository historyRepository) {
        this.auditConfigRepository = auditConfigRepository;
        this.historyRepository = historyRepository;
    }
    
    public AuditConfiguration getAuditConfiguration(Long companyId) {
        return auditConfigRepository.findByCompanyId(companyId).orElse(null);
    }
    
    @Transactional
    public AuditConfiguration getOrCreateAuditConfiguration(Long companyId) {
        return auditConfigRepository.findByCompanyId(companyId)
                .orElseGet(() -> {
                    AuditConfiguration config = new AuditConfiguration();
                    config.setCompanyId(companyId);
                    config.setTrackedFields(new ArrayList<>(DEFAULT_TRACKED_FIELDS));
                    config.setRequireJustification(false);
                    config.setIsEnabled(true);
                    return auditConfigRepository.save(config);
                });
    }
    
    public boolean shouldTrackField(String fieldName, List<String> trackedFields) {
        if (EXCLUDED_FIELDS.contains(fieldName)) {
            return false;
        }
        return trackedFields.contains(fieldName);
    }
    
    @Transactional
    public void trackUserChanges(
            Long userId,
            User oldData,
            Map<String, Object> newData,
            Long changedById,
            String ipAddress,
            String userAgent,
            String justification) {
        
        if (oldData.getCompanyId() == null) {
            return;
        }
        
        AuditConfiguration config = getOrCreateAuditConfiguration(oldData.getCompanyId());
        
        if (!config.getIsEnabled()) {
            return;
        }
        
        List<UserMovementHistory> changes = new ArrayList<>();
        
        for (Map.Entry<String, Object> entry : newData.entrySet()) {
            String fieldName = entry.getKey();
            Object newValue = entry.getValue();
            
            if (!shouldTrackField(fieldName, config.getTrackedFields())) {
                continue;
            }
            
            Object oldValue = getFieldValue(oldData, fieldName);
            
            if (Objects.equals(oldValue, newValue)) {
                continue;
            }
            
            UserMovementHistory history = new UserMovementHistory();
            history.setUserId(userId);
            history.setFieldName(fieldName);
            history.setOldValue(oldValue != null ? serializeValue(oldValue) : null);
            history.setNewValue(newValue != null ? serializeValue(newValue) : null);
            history.setDiff(generateDiff(fieldName, oldValue, newValue));
            history.setChangedById(changedById);
            history.setJustification(justification);
            history.setIpAddress(ipAddress);
            history.setUserAgent(userAgent);
            history.setCompanyId(oldData.getCompanyId());
            
            changes.add(history);
        }
        
        if (!changes.isEmpty()) {
            historyRepository.saveAll(changes);
        }
    }
    
    private Object getFieldValue(User user, String fieldName) {
        try {
            java.lang.reflect.Field field = User.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(user);
        } catch (Exception e) {
            return null;
        }
    }
    
    private String serializeValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate || value instanceof LocalDateTime) {
            return value.toString();
        }
        return value.toString();
    }
    
    private String formatValue(Object value) {
        if (value == null) {
            return "Não definido";
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).toString();
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).toString();
        }
        if (value instanceof Boolean) {
            return (Boolean) value ? "Sim" : "Não";
        }
        return value.toString();
    }
    
    private String generateDiff(String fieldName, Object oldValue, Object newValue) {
        String oldFormatted = formatValue(oldValue);
        String newFormatted = formatValue(newValue);
        return String.format("%s: %s → %s", getFieldDisplayName(fieldName), oldFormatted, newFormatted);
    }
    
    public String getFieldDisplayName(String fieldName) {
        Map<String, String> fieldNames = new HashMap<>();
        fieldNames.put("name", "Nome");
        fieldNames.put("email", "E-mail");
        fieldNames.put("cpf", "CPF");
        fieldNames.put("rg", "RG");
        fieldNames.put("birthDate", "Data de Nascimento");
        fieldNames.put("gender", "Gênero");
        fieldNames.put("maritalStatus", "Estado Civil");
        fieldNames.put("phone", "Telefone");
        fieldNames.put("mobilePhone", "Celular");
        fieldNames.put("address", "Endereço");
        fieldNames.put("addressNumber", "Número");
        fieldNames.put("addressComplement", "Complemento");
        fieldNames.put("neighborhood", "Bairro");
        fieldNames.put("city", "Cidade");
        fieldNames.put("state", "Estado");
        fieldNames.put("zipCode", "CEP");
        fieldNames.put("country", "País");
        fieldNames.put("employeeId", "Matrícula");
        fieldNames.put("department", "Departamento");
        fieldNames.put("position", "Cargo");
        fieldNames.put("hireDate", "Data de Admissão");
        fieldNames.put("salary", "Salário");
        fieldNames.put("workSchedule", "Horário de Trabalho");
        fieldNames.put("employmentType", "Tipo de Vínculo");
        fieldNames.put("directSupervisor", "Supervisor Direto");
        fieldNames.put("bankName", "Banco");
        fieldNames.put("bankAccount", "Conta Bancária");
        fieldNames.put("bankAgency", "Agência");
        fieldNames.put("bankAccountType", "Tipo de Conta");
        fieldNames.put("pix", "Chave PIX");
        fieldNames.put("emergencyContactName", "Contato de Emergência - Nome");
        fieldNames.put("emergencyContactPhone", "Contato de Emergência - Telefone");
        fieldNames.put("emergencyContactRelationship", "Contato de Emergência - Relação");
        fieldNames.put("education", "Escolaridade");
        fieldNames.put("notes", "Observações");
        fieldNames.put("isActive", "Ativo");
        fieldNames.put("isApproved", "Aprovado");
        fieldNames.put("role", "Função");
        fieldNames.put("profilePhoto", "Foto de Perfil");
        
        return fieldNames.getOrDefault(fieldName, fieldName);
    }
}
