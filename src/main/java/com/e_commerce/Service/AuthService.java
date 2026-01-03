package com.e_commerce.Service;

import com.e_commerce.DTO.LoginDTO;
import com.e_commerce.DTO.Response.DataResponse;
import com.e_commerce.DTO.Response.MessageResponse;

public interface AuthService {
    //login user and admin and seller
    DataResponse login(LoginDTO loginDTO);

    //    //logout user and admin and seller
    MessageResponse logout(String authHeader);
}

