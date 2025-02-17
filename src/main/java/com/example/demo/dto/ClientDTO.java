package com.example.demo.dto;


import com.example.demo.model.Role;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClientDTO {
    private Long id;
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 20,message = "Name must be between 3 and 20 characters")
    private String name;
    @NotBlank(message = "Surname is required")
    @Size(min = 3, max = 20,message = "Surname must be between 3 and 20 characters")
    private String surname;
    @Email(message = "Invalid email format")
    private String email;
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,20}$", message = "Password must be between 8 and 20 characters and contain 1 uppercase letter, 1 lowercase letter, 1 digit, and 1 special character")
    private String password;
    @NotBlank(message = "Phone number is required")
    private String phone;
    private Role role;

    public ClientDTO(Long id) {
        this.id = id;
    }
}
