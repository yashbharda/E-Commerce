package com.e_commerce.DTO;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginDTO {
    @Email(message = "Email Format is Not Valid")
    @NotBlank(message = "Email is Required")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Password is Required")
    private String password;
}
