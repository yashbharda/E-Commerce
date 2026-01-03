package com.e_commerce.Service;

import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.ListResponse;
import com.e_commerce.DTO.Response.MessageResponse;
import com.e_commerce.DTO.UserDTO;
import com.e_commerce.Entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.Optional;

public interface UserService {

    MessageResponse saveUser(UserDTO user);

    ListResponse getAllUser();

    MessageResponse updateUserById(User authenticationUser, User user);

    MessageResponse deleteById(User authenticationUser);

    DataResponse getUserById(User authenticationUser);

    //Optional<User> login(String email, String password);

}
