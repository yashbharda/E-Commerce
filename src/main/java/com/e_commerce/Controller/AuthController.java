package com.e_commerce.Controller;

import com.e_commerce.Config.jwt.JwtService;
import com.e_commerce.DTO.LoginDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.Service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController
{
    private final AuthService authService;
    private final UserDetailsService userDetailsService;
    private final JwtService helper;
//    private final JavaMailSender mailSender;

    public AuthController(AuthService authService, UserDetailsService userDetailsService, JwtService helper) {
        this.authService = authService;
        this.userDetailsService = userDetailsService;
        this.helper = helper;
    }

    @PostMapping("/login")
    public ResponseEntity<DataResponse> login(@Valid @RequestBody LoginDTO loginDTO)
    {
        return new ResponseEntity<>(authService.login(loginDTO), HttpStatus.OK);
    }

    @PutMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@RequestHeader("Authorization") String authHeader) {
        return new ResponseEntity(authService.logout(authHeader),HttpStatus.OK);
    }
}
