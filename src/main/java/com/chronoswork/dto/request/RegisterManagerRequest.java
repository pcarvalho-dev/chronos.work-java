package com.chronoswork.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RegisterManagerRequest {
    @Valid
    @NotNull(message = "Dados da empresa são obrigatórios")
    private CompanyRequest company;
    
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
    
    @Data
    public static class CompanyRequest {
        @NotBlank(message = "Nome da empresa é obrigatório")
        private String name;
        
        @NotBlank(message = "CNPJ é obrigatório")
        private String cnpj;
        
        private String corporateName;
        private String email;
        private String phone;
        private String website;
        private String address;
        private String addressNumber;
        private String addressComplement;
        private String neighborhood;
        private String city;
        private String state;
        private String zipCode;
        private String country;
        private String description;
        private String logo;
    }
}
