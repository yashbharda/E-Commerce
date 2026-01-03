package com.e_commerce.Controller;

import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.DTO.UserDTO;
import com.e_commerce.Entity.User;
import com.e_commerce.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class UserController
{
    private final  UserService  service;

    @Autowired
    private ModelMapper mapper;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/users/register")
    public ResponseEntity<MessageResponse> addUser(@RequestBody UserDTO user){
        return new ResponseEntity<>(service.saveUser(user),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/get")
    public ResponseEntity<ListResponse> getAllUser(){
        return new ResponseEntity<>(service.getAllUser(),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_USER')")
    @PutMapping("/update/{id}")
    public ResponseEntity<MessageResponse> updateById(@RequestBody User user,
                                                      @AuthenticationPrincipal User authenticationUser){
        return new ResponseEntity<>(service.updateUserById(user,authenticationUser),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_USER')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<MessageResponse> deleteUserById(@AuthenticationPrincipal User authenticationUser){
        return new ResponseEntity<>(service.deleteById(authenticationUser),HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_USER')")
    @GetMapping("/get/{id}")
    public ResponseEntity<DataResponse> getUserById(@AuthenticationPrincipal User authenticationUser){
        return new ResponseEntity<>(service.getUserById(authenticationUser),HttpStatus.OK);
    }

//    @PostMapping("/logout")
//    public ResponseEntity<?> logout(HttpSession session) {
//        session.invalidate(); //  This logs out the user
//        return ResponseEntity.ok("Logout successful");
//    }


}
