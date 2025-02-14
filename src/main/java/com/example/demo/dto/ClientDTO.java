package com.example.demo.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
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
    @NotBlank(message = "Phone number is required")
    private String phone;

    public ClientDTO(Long id) {
        this.id = id;
    }
}
