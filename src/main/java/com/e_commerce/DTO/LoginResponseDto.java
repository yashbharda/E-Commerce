package com.e_commerce.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDto
{
    private Long userId;
    private String name;
    private String email;
    private String mobile;
    private String address;
    private String role;
    private String authToken;
}
