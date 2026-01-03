package com.e_commerce.util;

import com.e_commerce.DTO.Response.MessageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class ApiFallback
{
    @RequestMapping("/**")
    public ResponseEntity<MessageResponse> fallback() {
        return new ResponseEntity<>(
                new MessageResponse(false, HttpStatus.OK, "Requested API path not found"),
                HttpStatus.BAD_REQUEST
        );
    }
}
