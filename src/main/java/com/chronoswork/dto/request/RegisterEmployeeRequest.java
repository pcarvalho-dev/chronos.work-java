package com.chronoswork.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RegisterEmployeeRequest {
    @NotBlank(message = "Código de convite é obrigatório")
    private String invitationCode;
    
    @NotBlank(message = "Nome é obrigatório")
    private String name;
    
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email inválido")
    private String email;
    
    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres")
    private String password;
    
    private String cpf;
    private String rg;
    private LocalDate birthDate;
    private String gender;
    private String maritalStatus;
    private String phone;
    private String mobilePhone;
    private String address;
    private String addressNumber;
    private String addressComplement;
    private String neighborhood;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String employeeId;
    private String department;
    private String position;
    private LocalDate hireDate;
    private String workSchedule;
    private String employmentType;
    private String directSupervisor;
    private String bankName;
    private String bankAccount;
    private String bankAgency;
    private String bankAccountType;
    private String pix;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelationship;
    private String education;
    private String notes;
}
